import React, { useEffect, useState } from 'react';
import { getAllFraudChecks, createFraudCheck, updateFraudCheck, deleteFraudCheck } from '../api/fraudChecks';
import { FraudCheckResponse, FraudCheckRequest, FraudStatus, FraudSeverity } from '../types';

const STATUSES: FraudStatus[] = ['OPEN', 'UNDER_REVIEW', 'RESOLVED', 'ESCALATED'];
const SEVERITIES: FraudSeverity[] = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];

const emptyForm: FraudCheckRequest = {
  claimId: 0, ruleTriggered: '', severity: 'LOW', flaggedDate: '', status: 'OPEN',
};

const severityBadge = (s: string) => {
  const map: Record<string, string> = { LOW: 'badge-active', MEDIUM: 'badge-pending', HIGH: 'badge-expired', CRITICAL: 'badge-denied' };
  return <span className={`csx-badge ${map[s] || 'badge-inactive'}`}>{s}</span>;
};

const statusBadge = (s: string) => {
  const map: Record<string, string> = { OPEN: 'badge-open', UNDER_REVIEW: 'badge-under_review', RESOLVED: 'badge-completed', ESCALATED: 'badge-flagged' };
  return <span className={`csx-badge ${map[s] || 'badge-inactive'}`}>{s.replace('_', ' ')}</span>;
};

const FraudChecksPage: React.FC = () => {
  const [items, setItems] = useState<FraudCheckResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState<FraudCheckRequest>(emptyForm);
  const [editId, setEditId] = useState<number | null>(null);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');

  const fetchData = async () => {
    setLoading(true);
    try { setItems(await getAllFraudChecks()); }
    catch { setError('Failed to load fraud checks.'); }
    setLoading(false);
  };

  useEffect(() => { fetchData(); }, []);

  const openCreate = () => { setForm(emptyForm); setEditId(null); setError(''); setShowModal(true); };
  const openEdit = (f: FraudCheckResponse) => {
    setForm({
      claimId: f.claimId,
      ruleTriggered: f.ruleTriggered,
      severity: f.severity,
      flaggedDate: f.flaggedDate,
      status: f.status,
    });
    setEditId(f.fraudId);
    setError('');
    setShowModal(true);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      if (editId !== null) { await updateFraudCheck(editId, form); setSuccessMsg('Fraud check updated.'); }
      else { await createFraudCheck(form); setSuccessMsg('Fraud check created.'); }
      setShowModal(false);
      fetchData();
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err: any) { setError(err?.response?.data?.message || 'Operation failed.'); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this fraud check?')) return;
    try { await deleteFraudCheck(id); setSuccessMsg('Deleted.'); fetchData(); setTimeout(() => setSuccessMsg(''), 3000); }
    catch { setError('Delete failed.'); }
  };

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-header-title">Fraud Checks</h1>
          <p className="page-header-sub">{items.length} check{items.length !== 1 ? 's' : ''}</p>
        </div>
        <button className="btn-csx btn-csx-primary" onClick={openCreate}>+ New Fraud Check</button>
      </div>

      {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}>{error}</div>}
      {successMsg && <div className="csx-alert csx-alert-success" style={{ marginBottom: 16 }}>{successMsg}</div>}

      <div className="csx-card">
        <div className="csx-card-header">
          <span className="csx-card-header-title">Fraud Check Records</span>
          <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{items.length} record{items.length !== 1 ? 's' : ''}</span>
        </div>
        <div className="csx-table-wrap">
          {loading ? (
            <div style={{ padding: '48px 0', textAlign: 'center' }}><div className="spinner-border text-primary" /></div>
          ) : items.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-icon" style={{ fontSize: '2rem' }}>—</div>
              <div className="empty-state-title">No fraud checks yet</div>
              <div className="empty-state-sub">Fraud check records will appear here.</div>
            </div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>ID</th><th>Claim ID</th><th>Rule Triggered</th><th>Status</th>
                  <th>Severity</th><th>Flagged Date</th><th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {items.map((f) => (
                  <tr key={f.fraudId}>
                    <td><span style={{ fontWeight: 700, color: 'var(--accent)' }}>{`#${f.fraudId}`}</span></td>
                    <td style={{ color: 'var(--text-secondary)' }}>{`#${f.claimId}`}</td>
                    <td>
                      <span title={f.ruleTriggered} style={{ maxWidth: 200, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', display: 'block', color: 'var(--text-secondary)', fontSize: '0.82rem' }}>
                        {f.ruleTriggered}
                      </span>
                    </td>
                    <td>{statusBadge(f.status)}</td>
                    <td>{severityBadge(f.severity)}</td>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{f.flaggedDate || '—'}</td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <button className="btn-csx btn-csx-outline btn-csx-sm" onClick={() => openEdit(f)}>Edit</button>
                        <button className="btn-csx btn-csx-danger btn-csx-sm" onClick={() => handleDelete(f.fraudId)}>Delete</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>

      {showModal && (
        <div className="modal d-block" style={{ backgroundColor: 'rgba(0,0,0,0.5)' }} onClick={() => setShowModal(false)}>
          <div className="modal-dialog modal-lg" onClick={(e) => e.stopPropagation()}>
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">{editId !== null ? 'Edit Fraud Check' : 'Create Fraud Check'}</h5>
                <button className="close" onClick={() => setShowModal(false)}><span>&times;</span></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
                  {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}>{error}</div>}
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label>Claim ID <span className="text-danger">*</span></label>
                      <input type="number" className="form-control" value={form.claimId || ''} onChange={(e) => setForm({ ...form, claimId: Number(e.target.value) })} required />
                    </div>
                    <div className="form-group col-md-6">
                      <label>Flagged Date <span className="text-danger">*</span></label>
                      <input type="date" className="form-control" value={form.flaggedDate} max={new Date().toISOString().split('T')[0]} onChange={(e) => setForm({ ...form, flaggedDate: e.target.value })} required />
                    </div>
                  </div>
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label>Status</label>
                      <select className="form-control" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value as FraudStatus })}>
                        {STATUSES.map((s) => <option key={s}>{s}</option>)}
                      </select>
                    </div>
                    <div className="form-group col-md-6">
                      <label>Severity</label>
                      <select className="form-control" value={form.severity} onChange={(e) => setForm({ ...form, severity: e.target.value as FraudSeverity })}>
                        {SEVERITIES.map((s) => <option key={s}>{s}</option>)}
                      </select>
                    </div>
                  </div>
                  <div className="form-group">
                    <label>Rule Triggered <span className="text-danger">*</span></label>
                    <input className="form-control" minLength={10} placeholder="e.g. Multiple claims within 30 days (min 10 chars)" value={form.ruleTriggered} onChange={(e) => setForm({ ...form, ruleTriggered: e.target.value })} required />
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                  <button type="submit" className="btn-csx btn-csx-primary">{editId !== null ? 'Update' : 'Create'}</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default FraudChecksPage;
