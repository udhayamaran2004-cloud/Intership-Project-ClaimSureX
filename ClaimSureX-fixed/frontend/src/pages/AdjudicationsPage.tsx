import React, { useEffect, useState } from 'react';
import { getAllAdjudications, createAdjudication, updateAdjudication, deleteAdjudication } from '../api/adjudications';
import { AdjudicationResponse, AdjudicationRequest, Decision } from '../types';

const DECISIONS: Decision[] = ['Approve', 'Reject', 'Partial'];

const emptyForm: AdjudicationRequest = {
  claimId: 0, decision: 'Approve', decisionDate: '', approverId: 0, reason: '',
};

const decisionBadge = (d: string) => {
  const map: Record<string, string> = { Approve: 'badge-approved', Reject: 'badge-denied', Partial: 'badge-partial' };
  return <span className={`csx-badge ${map[d] || 'badge-inactive'}`}>{d}</span>;
};

const AdjudicationsPage: React.FC = () => {
  const [items, setItems] = useState<AdjudicationResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState<AdjudicationRequest>(emptyForm);
  const [editId, setEditId] = useState<number | null>(null);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');

  const fetchData = async () => {
    setLoading(true);
    try { setItems(await getAllAdjudications()); }
    catch { setError('Failed to load adjudications.'); }
    setLoading(false);
  };

  useEffect(() => { fetchData(); }, []);

  const openCreate = () => { setForm(emptyForm); setEditId(null); setError(''); setShowModal(true); };
  const openEdit = (a: AdjudicationResponse) => {
    setForm({
      claimId: a.claimId,
      decision: a.decision,
      decisionDate: a.decisionDate,
      approverId: a.approverId,
      reason: a.reason,
    });
    setEditId(a.adjudicationId);
    setError('');
    setShowModal(true);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      if (editId !== null) { await updateAdjudication(editId, form); setSuccessMsg('Updated.'); }
      else { await createAdjudication(form); setSuccessMsg('Adjudication created.'); }
      setShowModal(false);
      fetchData();
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err: any) { setError(err?.response?.data?.message || 'Operation failed.'); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this adjudication?')) return;
    try { await deleteAdjudication(id); setSuccessMsg('Deleted.'); fetchData(); setTimeout(() => setSuccessMsg(''), 3000); }
    catch { setError('Delete failed.'); }
  };

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-header-title">Adjudications</h1>
          <p className="page-header-sub">{items.length} adjudication{items.length !== 1 ? 's' : ''}</p>
        </div>
        <button className="btn-csx btn-csx-primary" onClick={openCreate}>+ New Adjudication</button>
      </div>

      {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}>{error}</div>}
      {successMsg && <div className="csx-alert csx-alert-success" style={{ marginBottom: 16 }}>{successMsg}</div>}

      <div className="csx-card">
        <div className="csx-card-header">
          <span className="csx-card-header-title">Adjudication Records</span>
          <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{items.length} record{items.length !== 1 ? 's' : ''}</span>
        </div>
        <div className="csx-table-wrap">
          {loading ? (
            <div style={{ padding: '48px 0', textAlign: 'center' }}><div className="spinner-border text-primary" /></div>
          ) : items.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-icon" style={{ fontSize: '2rem' }}>—</div>
              <div className="empty-state-title">No adjudications yet</div>
              <div className="empty-state-sub">Adjudication records will appear here.</div>
            </div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>ID</th><th>Claim ID</th><th>Approver ID</th><th>Decision</th>
                  <th>Decision Date</th><th>Reason</th><th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {items.map((a) => (
                  <tr key={a.adjudicationId}>
                    <td><span style={{ fontWeight: 700, color: 'var(--accent)' }}>#{a.adjudicationId}</span></td>
                    <td style={{ color: 'var(--text-secondary)' }}>#{a.claimId}</td>
                    <td style={{ color: 'var(--text-secondary)' }}>{a.approverId}</td>
                    <td>{decisionBadge(a.decision)}</td>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{a.decisionDate || '—'}</td>
                    <td>
                      <span title={a.reason} style={{ maxWidth: 200, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', display: 'block', color: 'var(--text-secondary)', fontSize: '0.82rem' }}>
                        {a.reason}
                      </span>
                    </td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <button className="btn-csx btn-csx-outline btn-csx-sm" onClick={() => openEdit(a)}>Edit</button>
                        <button className="btn-csx btn-csx-danger btn-csx-sm" onClick={() => handleDelete(a.adjudicationId)}>Delete</button>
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
                <h5 className="modal-title">{editId !== null ? 'Edit Adjudication' : 'Create Adjudication'}</h5>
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
                      <label>Approver ID <span className="text-danger">*</span></label>
                      <input type="number" className="form-control" value={form.approverId || ''} onChange={(e) => setForm({ ...form, approverId: Number(e.target.value) })} required />
                    </div>
                  </div>
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label>Decision</label>
                      <select className="form-control" value={form.decision} onChange={(e) => setForm({ ...form, decision: e.target.value as Decision })}>
                        {DECISIONS.map((d) => <option key={d}>{d}</option>)}
                      </select>
                    </div>
                    <div className="form-group col-md-6">
                      <label>Decision Date <span className="text-danger">*</span></label>
                      <input type="date" className="form-control" value={form.decisionDate} max={new Date().toISOString().split('T')[0]} onChange={(e) => setForm({ ...form, decisionDate: e.target.value })} required />
                    </div>
                  </div>
                  <div className="form-group">
                    <label>Reason <span className="text-danger">*</span></label>
                    <textarea className="form-control" rows={3} value={form.reason} onChange={(e) => setForm({ ...form, reason: e.target.value })} required />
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

export default AdjudicationsPage;
