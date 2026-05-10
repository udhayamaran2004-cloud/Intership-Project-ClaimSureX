import React, { useEffect, useState } from 'react';
import { useHistory } from 'react-router-dom';
import { Search, ClipboardList, Inbox, AlertCircle, CheckCircle } from 'lucide-react';
import { getAllClaims, getClaimsByUser, fileClaim, updateClaimStatus, deleteClaim } from '../api/claims';
import { ClaimResponse, ClaimRequest } from '../types';
import { useAuth } from '../context/AuthContext';

const LOSS_TYPES = ['Accident', 'Theft', 'Fire', 'Flood', 'Medical', 'Property Damage', 'Other'];
const STATUSES = ['FILED', 'UNDER_REVIEW', 'APPROVED', 'DENIED', 'CLOSED'];

const emptyForm: ClaimRequest = {
  policyId: 0,
  reportedByUserId: 0,
  lossDate: '',
  lossType: 'Accident',
  lossDescription: '',
};

const statusBadge = (s: string) => {
  const map: Record<string, string> = {
    FILED: 'badge-filed', UNDER_REVIEW: 'badge-under_review', APPROVED: 'badge-approved',
    DENIED: 'badge-denied', CLOSED: 'badge-inactive',
  };
  return <span className={`csx-badge ${map[s] || 'badge-inactive'}`}>{s}</span>;
};

const ClaimsPage: React.FC = () => {
  const history = useHistory();
  const { role, userId } = useAuth();
  const isCustomer = role === 'CUSTOMER';
  const [claims, setClaims] = useState<ClaimResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState<ClaimRequest>(emptyForm);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [showStatusModal, setShowStatusModal] = useState(false);
  const [selectedClaimId, setSelectedClaimId] = useState<number | null>(null);
  const [newStatus, setNewStatus] = useState('');

  const fetchClaims = async () => {
    setLoading(true);
    try {
      const data = isCustomer && userId
        ? await getClaimsByUser(userId)
        : await getAllClaims();
      setClaims(Array.isArray(data) ? data : []);
    } catch {
      setError('Failed to load claims.');
    }
    setLoading(false);
  };

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => { fetchClaims(); }, [isCustomer, userId]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      await fileClaim(form);
      setSuccessMsg('Claim filed successfully.');
      setShowModal(false);
      setForm(emptyForm);
      fetchClaims();
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err: any) {
      setError(err?.response?.data?.message || 'Failed to file claim.');
    }
  };

  const handleStatusUpdate = async () => {
    if (!selectedClaimId || !newStatus) return;
    try {
      await updateClaimStatus(selectedClaimId, newStatus);
      setSuccessMsg('Status updated.');
      setShowStatusModal(false);
      fetchClaims();
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch {
      setError('Status update failed.');
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this claim?')) return;
    try {
      await deleteClaim(id);
      setSuccessMsg('Claim deleted.');
      fetchClaims();
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch {
      setError('Delete failed.');
    }
  };

  const filtered = claims.filter((c) => {
    const matchSearch =
      String(c.claimId).includes(searchTerm) ||
      c.lossType.toLowerCase().includes(searchTerm.toLowerCase()) ||
      String(c.policyId).includes(searchTerm);
    const matchStatus = statusFilter ? c.status === statusFilter : true;
    return matchSearch && matchStatus;
  });

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-header-title">Claims (FNOL)</h1>
          <p className="page-header-sub">{claims.length} total claim{claims.length !== 1 ? 's' : ''}</p>
        </div>
        <button className="btn-csx btn-csx-primary" onClick={() => { setShowModal(true); setError(''); }}>
          + File New Claim
        </button>
      </div>

      {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}><AlertCircle size={16} /> {error}</div>}
      {successMsg && <div className="csx-alert csx-alert-success" style={{ marginBottom: 16 }}><CheckCircle size={16} /> {successMsg}</div>}

      <div className="csx-toolbar">
        <div className="csx-search">
          <span className="csx-search-icon"><Search size={15} /></span>
          <input
            placeholder="Search by Claim ID, Policy ID, or Loss Type..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>
        <select
          className="form-control"
          style={{ width: 180, borderRadius: 8, border: '1.5px solid var(--border)', fontSize: '0.875rem', padding: '9px 12px' }}
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
        >
          <option value="">All Statuses</option>
          {STATUSES.map((s) => <option key={s}>{s}</option>)}
        </select>
      </div>

      <div className="csx-card">
        <div className="csx-card-header">
          <span className="csx-card-header-title"><span className="csx-card-header-icon"><ClipboardList size={15} /></span> Claims List</span>
          <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{filtered.length} result{filtered.length !== 1 ? 's' : ''}</span>
        </div>
        <div className="csx-table-wrap">
          {loading ? (
            <div style={{ padding: '48px 0', textAlign: 'center' }}>
              <div className="spinner-border text-primary" />
            </div>
          ) : filtered.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-icon"><Inbox size={28} /></div>
              <div className="empty-state-title">{searchTerm || statusFilter ? 'No claims match your filter' : 'No claims yet'}</div>
              <div className="empty-state-sub">Filed claims will appear here.</div>
            </div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>Claim ID</th>
                  <th>Policy ID</th>
                  <th>Reported By</th>
                  <th>Loss Type</th>
                  <th>Loss Date</th>
                  <th>Description</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((c) => (
                  <tr key={c.claimId}>
                    <td><span style={{ fontWeight: 700, color: 'var(--accent)' }}>#{c.claimId}</span></td>
                    <td style={{ color: 'var(--text-secondary)' }}>{c.policyId}</td>
                    <td style={{ color: 'var(--text-secondary)' }}>{c.reportedByUserId}</td>
                    <td>{c.lossType}</td>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{c.lossDate}</td>
                    <td>
                      <span title={c.lossDescription} style={{ maxWidth: 150, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', display: 'block', color: 'var(--text-secondary)', fontSize: '0.82rem' }}>
                        {c.lossDescription}
                      </span>
                    </td>
                    <td>{statusBadge(c.status)}</td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <button className="btn-csx btn-csx-outline btn-csx-sm" onClick={() => history.push(`/claims/${c.claimId}`)}>View</button>
                        <button className="btn-csx btn-csx-ghost btn-csx-sm" onClick={() => { setSelectedClaimId(c.claimId); setNewStatus(c.status); setShowStatusModal(true); }}>Status</button>
                        <button className="btn-csx btn-csx-danger btn-csx-sm" onClick={() => handleDelete(c.claimId)}>Delete</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>

      {/* File Claim Modal */}
      {showModal && (
        <div className="modal d-block" style={{ backgroundColor: 'rgba(0,0,0,0.5)' }} onClick={() => setShowModal(false)}>
          <div className="modal-dialog modal-lg" onClick={(e) => e.stopPropagation()}>
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">File New Claim (FNOL)</h5>
                <button className="close" onClick={() => setShowModal(false)}><span>&times;</span></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
                  {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}><AlertCircle size={15} /> {error}</div>}
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label>Policy ID <span className="text-danger">*</span></label>
                      <input type="number" className="form-control" value={form.policyId || ''} onChange={(e) => setForm({ ...form, policyId: Number(e.target.value) })} required />
                    </div>
                    <div className="form-group col-md-6">
                      <label>Reported By (User ID) <span className="text-danger">*</span></label>
                      <input type="number" className="form-control" value={form.reportedByUserId || ''} onChange={(e) => setForm({ ...form, reportedByUserId: Number(e.target.value) })} required />
                    </div>
                  </div>
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label>Loss Date <span className="text-danger">*</span></label>
                      <input type="date" className="form-control" value={form.lossDate} onChange={(e) => setForm({ ...form, lossDate: e.target.value })} required />
                    </div>
                    <div className="form-group col-md-6">
                      <label>Loss Type <span className="text-danger">*</span></label>
                      <select className="form-control" value={form.lossType} onChange={(e) => setForm({ ...form, lossType: e.target.value })}>
                        {LOSS_TYPES.map((t) => <option key={t}>{t}</option>)}
                      </select>
                    </div>
                  </div>
                  <div className="form-group">
                    <label>Loss Description <span className="text-danger">*</span></label>
                    <textarea className="form-control" rows={3} maxLength={500} placeholder="Describe what happened..." value={form.lossDescription} onChange={(e) => setForm({ ...form, lossDescription: e.target.value })} required />
                    <small className="text-muted">{form.lossDescription.length}/500</small>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                  <button type="submit" className="btn-csx btn-csx-primary">File Claim</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}

      {/* Update Status Modal */}
      {showStatusModal && (
        <div className="modal d-block" style={{ backgroundColor: 'rgba(0,0,0,0.5)' }} onClick={() => setShowStatusModal(false)}>
          <div className="modal-dialog" onClick={(e) => e.stopPropagation()}>
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">Update Claim Status</h5>
                <button className="close" onClick={() => setShowStatusModal(false)}><span>&times;</span></button>
              </div>
              <div className="modal-body">
                <label>New Status</label>
                <select className="form-control" value={newStatus} onChange={(e) => setNewStatus(e.target.value)}>
                  {STATUSES.map((s) => <option key={s}>{s}</option>)}
                </select>
              </div>
              <div className="modal-footer">
                <button className="btn btn-secondary" onClick={() => setShowStatusModal(false)}>Cancel</button>
                <button className="btn-csx btn-csx-primary" onClick={handleStatusUpdate}>Update</button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default ClaimsPage;
