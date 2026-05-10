import React, { useEffect, useState } from 'react';
import { getAllRecoveries, createRecovery, deleteRecovery } from '../api/recoveries';
import { RecoveryRequest, RecoveryResponse, RecoveryType, RecoveryStatus } from '../types';

const TYPES: RecoveryType[] = ['SUBROGATION', 'SALVAGE'];
const STATUSES: RecoveryStatus[] = ['PENDING', 'COMPLETED', 'FAILED'];
const statusColor: Record<string, string> = {
  PENDING: 'warning', COMPLETED: 'success', FAILED: 'danger',
};

const RecoveriesPage: React.FC = () => {
  const [items, setItems] = useState<RecoveryResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState<RecoveryRequest>({
    claimId: 0, recoveryType: 'SUBROGATION', amountRecovered: 0, recoveryDate: '', status: 'PENDING',
  });
  const [saving, setSaving] = useState(false);
  const [formErr, setFormErr] = useState('');

  const load = async () => {
    setLoading(true);
    try { setItems(await getAllRecoveries()); }
    catch { setError('Failed to load recoveries.'); }
    finally { setLoading(false); }
  };
  useEffect(() => { load(); }, []);

  const handle = (k: keyof RecoveryRequest, v: any) => setForm(f => ({ ...f, [k]: v }));

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.claimId || !form.amountRecovered || !form.recoveryDate) {
      setFormErr('Fill in all required fields.'); return;
    }
    setSaving(true); setFormErr('');
    try {
      await createRecovery(form);
      setShowModal(false);
      setForm({ claimId: 0, recoveryType: 'SUBROGATION', amountRecovered: 0, recoveryDate: '', status: 'PENDING' });
      load();
    } catch (err: any) {
      setFormErr(err?.response?.data?.message || 'Save failed.');
    } finally { setSaving(false); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this recovery?')) return;
    try { await deleteRecovery(id); load(); }
    catch { alert('Delete failed.'); }
  };

  return (
    <div style={{ animation: 'fadeInUp .4s ease' }}>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 style={{ fontWeight: 700, color: 'var(--text-primary)', margin: 0 }}>Recoveries</h2>
        <button className="btn btn-csx" onClick={() => { setFormErr(''); setShowModal(true); }}>
          + New Recovery
        </button>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="csx-card">
        <div className="csx-card-header"><span>Recovery Records</span></div>
        <div className="csx-card-body p-0">
          {loading ? (
            <div className="text-center py-4"><div className="spinner-border text-primary" /></div>
          ) : items.length === 0 ? (
            <div className="text-center text-muted py-4">No recovery records found.</div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>Recovery ID</th><th>Claim ID</th><th>Type</th>
                  <th>Amount Recovered</th><th>Date</th><th>Status</th><th>Action</th>
                </tr>
              </thead>
              <tbody>
                {items.map(r => (
                  <tr key={r.recoveryId}>
                    <td>#{r.recoveryId}</td>
                    <td>#{r.claimId}</td>
                    <td>{r.recoveryType}</td>
                    <td style={{ fontWeight: 600 }}>${Number(r.amountRecovered).toLocaleString()}</td>
                    <td>{new Date(r.recoveryDate).toLocaleDateString()}</td>
                    <td>
                      <span className={`csx-badge csx-badge-${statusColor[r.status] || 'secondary'}`}>{r.status}</span>
                    </td>
                    <td>
                      <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(r.recoveryId)}>Delete</button>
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
          <div className="modal-dialog">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">New Recovery</h5>
                <button className="close" onClick={() => setShowModal(false)}><span>×</span></button>
              </div>
              <form onSubmit={handleSave}>
                <div className="modal-body">
                  {formErr && <div className="alert alert-danger">{formErr}</div>}
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Claim ID *</label>
                    <input type="number" className="form-control" value={form.claimId || ''}
                      onChange={e => handle('claimId', Number(e.target.value))} />
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Recovery Type</label>
                    <select className="form-control" value={form.recoveryType} onChange={e => handle('recoveryType', e.target.value as RecoveryType)}>
                      {TYPES.map(t => <option key={t}>{t}</option>)}
                    </select>
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Amount Recovered ($) *</label>
                    <input type="number" className="form-control" value={form.amountRecovered || ''}
                      onChange={e => handle('amountRecovered', Number(e.target.value))} min={0.01} step={0.01} />
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Recovery Date *</label>
                    <input type="date" className="form-control" value={form.recoveryDate}
                      onChange={e => handle('recoveryDate', e.target.value)} />
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Status</label>
                    <select className="form-control" value={form.status} onChange={e => handle('status', e.target.value as RecoveryStatus)}>
                      {STATUSES.map(s => <option key={s}>{s}</option>)}
                    </select>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-outline-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                  <button type="submit" className="btn btn-csx" disabled={saving}>{saving ? 'Saving…' : 'Create Recovery'}</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default RecoveriesPage;
