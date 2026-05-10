import React, { useEffect, useState } from 'react';
import { getAllInvestigations, createInvestigation, deleteInvestigation } from '../api/investigations';
import { InvestigationRequest, InvestigationResponse, InvestigationStatus } from '../types';
import { useAuth } from '../context/AuthContext';

const STATUSES: InvestigationStatus[] = ['OPEN', 'PENDING', 'IN_PROGRESS', 'COMPLETED', 'CLOSED'];
const statusColor: Record<string, string> = {
  OPEN: 'info', PENDING: 'warning', IN_PROGRESS: 'warning', COMPLETED: 'success', CLOSED: 'secondary',
};

const InvestigationsPage: React.FC = () => {
  const { userId } = useAuth();
  const [items, setItems] = useState<InvestigationResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState<InvestigationRequest>({
    claimId: 0, investigatorId: userId || 0, investigationDate: '', findings: '', riskScore: 5, status: 'OPEN',
  });
  const [saving, setSaving] = useState(false);
  const [formErr, setFormErr] = useState('');

  const load = async () => {
    setLoading(true);
    try { setItems(await getAllInvestigations()); }
    catch { setError('Failed to load investigations.'); }
    finally { setLoading(false); }
  };

  useEffect(() => { load(); }, []);

  const handle = (k: keyof InvestigationRequest, v: any) => setForm(f => ({ ...f, [k]: v }));

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.claimId || !form.investigationDate) {
      setFormErr('Fill in all required fields.'); return;
    }
    if (form.findings && form.findings.length < 20) {
      setFormErr('Findings must be at least 20 characters.'); return;
    }
    if (form.riskScore < 1 || form.riskScore > 10) {
      setFormErr('Risk score must be between 1 and 10.'); return;
    }
    setSaving(true); setFormErr('');
    try {
      await createInvestigation(form);
      setShowModal(false);
      setForm({ claimId: 0, investigatorId: userId || 0, investigationDate: '', findings: '', riskScore: 5, status: 'OPEN' });
      load();
    } catch (err: any) {
      setFormErr(err?.response?.data?.message || 'Save failed.');
    } finally { setSaving(false); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete investigation?')) return;
    try { await deleteInvestigation(id); load(); }
    catch { alert('Delete failed.'); }
  };

  return (
    <div style={{ animation: 'fadeInUp .4s ease' }}>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 style={{ fontWeight: 700, color: 'var(--text-primary)', margin: 0 }}>Investigations</h2>
        <button className="btn btn-csx" onClick={() => { setFormErr(''); setShowModal(true); }}>
          + New Investigation
        </button>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="csx-card">
        <div className="csx-card-header"><span>All Investigations</span></div>
        <div className="csx-card-body p-0">
          {loading ? (
            <div className="text-center py-4"><div className="spinner-border text-primary" /></div>
          ) : items.length === 0 ? (
            <div className="text-center text-muted py-4">No investigations found.</div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>ID</th><th>Claim ID</th><th>Investigator</th>
                  <th>Date</th><th>Risk Score</th><th>Status</th><th>Action</th>
                </tr>
              </thead>
              <tbody>
                {items.map(inv => (
                  <tr key={inv.investigationId}>
                    <td>#{inv.investigationId}</td>
                    <td>#{inv.claimId}</td>
                    <td>{inv.investigatorId}</td>
                    <td>{new Date(inv.investigationDate).toLocaleDateString()}</td>
                    <td>
                      <span style={{ fontWeight: 700, color: inv.riskScore >= 7 ? 'var(--danger)' : inv.riskScore >= 4 ? 'var(--warning)' : 'var(--success)' }}>
                        {inv.riskScore}/10
                      </span>
                    </td>
                    <td>
                      <span className={`csx-badge csx-badge-${statusColor[inv.status] || 'secondary'}`}>{inv.status}</span>
                    </td>
                    <td>
                      <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(inv.investigationId)}>Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>

      {showModal && (
        <div className="modal show d-block" style={{ background: 'rgba(0,0,0,.5)' }}>
          <div className="modal-dialog modal-lg">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">New Investigation</h5>
                <button className="close" onClick={() => setShowModal(false)}><span>×</span></button>
              </div>
              <form onSubmit={handleSave}>
                <div className="modal-body">
                  {formErr && <div className="alert alert-danger">{formErr}</div>}
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label style={{ fontWeight: 600, fontSize: 13 }}>Claim ID *</label>
                      <input type="number" className="form-control" value={form.claimId || ''}
                        onChange={e => handle('claimId', Number(e.target.value))} />
                    </div>
                    <div className="form-group col-md-6">
                      <label style={{ fontWeight: 600, fontSize: 13 }}>Investigation Date *</label>
                      <input type="date" className="form-control" value={form.investigationDate}
                        onChange={e => handle('investigationDate', e.target.value)} />
                    </div>
                  </div>
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label style={{ fontWeight: 600, fontSize: 13 }}>Risk Score (1–10)</label>
                      <input type="number" className="form-control" min={1} max={10} value={form.riskScore}
                        onChange={e => handle('riskScore', Number(e.target.value))} />
                    </div>
                    <div className="form-group col-md-6">
                      <label style={{ fontWeight: 600, fontSize: 13 }}>Status</label>
                      <select className="form-control" value={form.status} onChange={e => handle('status', e.target.value as InvestigationStatus)}>
                        {STATUSES.map(s => <option key={s}>{s}</option>)}
                      </select>
                    </div>
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Findings (min. 20 chars)</label>
                    <textarea className="form-control" rows={4} value={form.findings}
                      onChange={e => handle('findings', e.target.value)}
                      placeholder="Describe investigation findings in detail…" />
                    <small className="text-muted">{(form.findings || '').length} chars</small>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-outline-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                  <button type="submit" className="btn btn-csx" disabled={saving}>{saving ? 'Saving…' : 'Create Investigation'}</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default InvestigationsPage;
