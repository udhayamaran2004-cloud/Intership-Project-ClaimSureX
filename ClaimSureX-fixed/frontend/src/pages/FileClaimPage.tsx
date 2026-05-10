import React, { useEffect, useState } from 'react';
import { useHistory } from 'react-router-dom';
import { fileClaim } from '../api/claims';
import { getPoliciesByCustomer, getAllPolicies } from '../api/policies';
import { ClaimRequest, PolicyResponse } from '../types';
import { useAuth } from '../context/AuthContext';

const INCIDENT_TYPES = ['ACCIDENT', 'THEFT', 'FIRE', 'FLOOD', 'VANDALISM', 'OTHER'];

const FileClaimPage: React.FC = () => {
  const { userId, role } = useAuth();
  const history = useHistory();

  const isCustomer = role === 'CUSTOMER';

  const [policies, setPolicies] = useState<PolicyResponse[]>([]);
  const [loadingPolicies, setLoadingPolicies] = useState(true);
  const [policyLoadError, setPolicyLoadError] = useState('');

  const [form, setForm] = useState<ClaimRequest>({
    policyId: 0,
    reportedByUserId: userId || 0,
    lossDate: '',
    lossDescription: '',
    lossType: INCIDENT_TYPES[0],
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Load the right slice of policies for the current role:
  //   CUSTOMER  → only their own (so they can pick from a known-good list)
  //   STAFF     → all policies (they may file on behalf of any customer)
  useEffect(() => {
    let cancelled = false;
    const load = async () => {
      setLoadingPolicies(true);
      setPolicyLoadError('');
      try {
        const data =
          isCustomer && userId
            ? await getPoliciesByCustomer(userId)
            : await getAllPolicies();
        if (!cancelled) {
          // Only ACTIVE policies are valid for new claims
          const filtered = (Array.isArray(data) ? data : []).filter(
            (p) => !p.status || p.status === 'ACTIVE'
          );
          setPolicies(filtered);
          // Auto-select the first policy if the user has only one (common case for customers)
          if (filtered.length > 0) {
            setForm((f) => ({ ...f, policyId: filtered[0].policyId }));
          }
        }
      } catch (err: any) {
        if (!cancelled) {
          setPolicyLoadError(
            isCustomer
              ? 'We could not load your policies. You can still enter a Policy ID manually below.'
              : 'Could not load policy list. You can still enter a Policy ID manually below.'
          );
        }
      } finally {
        if (!cancelled) setLoadingPolicies(false);
      }
    };
    load();
    return () => {
      cancelled = true;
    };
  }, [isCustomer, userId]);

  // Keep reportedByUserId in sync if AuthContext finishes resolving after first render
  useEffect(() => {
    if (userId && form.reportedByUserId === 0) {
      setForm((f) => ({ ...f, reportedByUserId: userId }));
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [userId]);

  const handle = (field: keyof ClaimRequest, value: any) =>
    setForm((f) => ({ ...f, [field]: value }));

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    if (!form.policyId || !form.lossDate || !form.lossDescription) {
      setError('Please fill in all required fields.');
      return;
    }
    if (!form.reportedByUserId) {
      setError('Could not identify your user account. Please log out and back in.');
      return;
    }
    setSubmitting(true);
    try {
      const created = await fileClaim(form);
      setSuccess(
        `Claim #${created.claimId} filed successfully! Redirecting to claim details to upload documents…`
      );
      setTimeout(() => history.push(`/claims/${created.claimId}`), 1800);
    } catch (err: any) {
      const status = err?.response?.status;
      const data = err?.response?.data;
      if (status === 404) {
        setError(`Policy ID ${form.policyId} not found. Please choose a valid policy from the list.`);
      } else if (status === 400) {
        setError(
          data?.message ||
            data?.error ||
            'Invalid claim details. Please check your inputs and try again.'
        );
      } else if (status === 401 || status === 403) {
        setError('You are not authorized to file claims. Please re-login.');
      } else {
        setError(data?.message || data?.error || 'Failed to file claim. Please try again.');
      }
    } finally {
      setSubmitting(false);
    }
  };

  // For showing helpful policy info next to the dropdown
  const selectedPolicy = policies.find((p) => p.policyId === form.policyId);

  return (
    <div style={{ animation: 'fadeInUp .4s ease' }}>
      <div className="d-flex align-items-center mb-4" style={{ gap: 12 }}>
        <button className="btn btn-sm btn-outline-secondary" onClick={() => history.goBack()}>
          ← Back
        </button>
        <h2 className="mb-0" style={{ fontWeight: 700, color: 'var(--text-primary)' }}>
          File New Claim
        </h2>
      </div>

      <div className="csx-card" style={{ maxWidth: 720 }}>
        <div className="csx-card-header">
          <span>FNOL — First Notice of Loss</span>
        </div>
        <div className="csx-card-body">
          {error && <div className="alert alert-danger">{error}</div>}
          {success && <div className="alert alert-success">{success}</div>}
          {policyLoadError && <div className="alert alert-warning">{policyLoadError}</div>}

          {isCustomer && !loadingPolicies && policies.length === 0 && !policyLoadError && (
            <div className="alert alert-info">
              You don't have any active policies on file. Please contact your insurance agent
              before filing a claim.
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div className="form-row">
              <div className="form-group col-md-6">
                <label style={{ fontWeight: 600, fontSize: 13 }}>Policy *</label>
                {loadingPolicies ? (
                  <div className="form-control" style={{ background: '#f8fafc', color: 'var(--text-muted)' }}>
                    Loading policies…
                  </div>
                ) : policies.length > 0 ? (
                  <select
                    className="form-control"
                    value={form.policyId || ''}
                    onChange={(e) => handle('policyId', Number(e.target.value))}
                  >
                    <option value="">— Select a policy —</option>
                    {policies.map((p) => (
                      <option key={p.policyId} value={p.policyId}>
                        #{p.policyId} · {p.policyNumber} · {p.productType}
                      </option>
                    ))}
                  </select>
                ) : (
                  <input
                    type="number"
                    className="form-control"
                    value={form.policyId || ''}
                    onChange={(e) => handle('policyId', Number(e.target.value))}
                    placeholder="Enter policy ID"
                  />
                )}
                {selectedPolicy && (
                  <small style={{ color: 'var(--text-muted)', fontSize: 11 }}>
                    {selectedPolicy.productType} · effective {selectedPolicy.effectiveDate} → {selectedPolicy.expiryDate}
                  </small>
                )}
              </div>
              <div className="form-group col-md-6">
                <label style={{ fontWeight: 600, fontSize: 13 }}>Loss Date *</label>
                <input
                  type="date"
                  className="form-control"
                  value={form.lossDate}
                  onChange={(e) => handle('lossDate', e.target.value)}
                  max={new Date().toISOString().split('T')[0]}
                />
              </div>
            </div>

            <div className="form-row">
              <div className="form-group col-md-6">
                <label style={{ fontWeight: 600, fontSize: 13 }}>Loss Type *</label>
                <select
                  className="form-control"
                  value={form.lossType}
                  onChange={(e) => handle('lossType', e.target.value)}
                >
                  {INCIDENT_TYPES.map((t) => (
                    <option key={t}>{t}</option>
                  ))}
                </select>
              </div>
              {!isCustomer && (
                <div className="form-group col-md-6">
                  <label style={{ fontWeight: 600, fontSize: 13 }}>Reported By (User ID)</label>
                  <input
                    type="number"
                    className="form-control"
                    value={form.reportedByUserId || ''}
                    onChange={(e) => handle('reportedByUserId', Number(e.target.value))}
                    placeholder="Customer's user ID"
                  />
                  <small style={{ color: 'var(--text-muted)', fontSize: 11 }}>
                    Defaults to your own ID; staff can file on behalf of a customer.
                  </small>
                </div>
              )}
            </div>

            <div className="form-group">
              <label style={{ fontWeight: 600, fontSize: 13 }}>Description *</label>
              <textarea
                className="form-control"
                rows={4}
                value={form.lossDescription}
                onChange={(e) => handle('lossDescription', e.target.value)}
                placeholder="Describe the incident in detail…"
              />
            </div>

            <div className="d-flex justify-content-end" style={{ gap: 12 }}>
              <button
                type="button"
                className="btn btn-outline-secondary"
                onClick={() => history.goBack()}
              >
                Cancel
              </button>
              <button
                type="submit"
                className="btn btn-csx"
                disabled={submitting || (isCustomer && policies.length === 0 && !policyLoadError)}
              >
                {submitting ? 'Submitting…' : 'Submit Claim'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default FileClaimPage;
