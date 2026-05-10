import React, { useEffect, useState } from 'react';
import { Banknote, DollarSign, CheckCircle } from 'lucide-react';
import { getAllSettlements, createSettlement, updateSettlement, deleteSettlement } from '../api/settlements';
import { SettlementResponse, SettlementRequest, SettlementStatus } from '../types';

const STATUSES: SettlementStatus[] = ['INITIATED', 'COMPLETED'];

const emptyForm: SettlementRequest = {
  claimId: 0, approvedAmount: 0, settlementDate: '', status: 'INITIATED',
};

const statusBadge = (s: string) => {
  const map: Record<string, string> = { INITIATED: 'badge-open', COMPLETED: 'badge-completed' };
  return <span className={`csx-badge ${map[s] || 'badge-inactive'}`}>{s}</span>;
};

const SettlementsPage: React.FC = () => {
  const [items, setItems] = useState<SettlementResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState<SettlementRequest>(emptyForm);
  const [editId, setEditId] = useState<number | null>(null);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');

  const fetchData = async () => {
    setLoading(true);
    try { setItems(await getAllSettlements()); }
    catch { setError('Failed to load settlements.'); }
    setLoading(false);
  };

  useEffect(() => { fetchData(); }, []);

  const openCreate = () => { setForm(emptyForm); setEditId(null); setError(''); setShowModal(true); };
  const openEdit = (s: SettlementResponse) => {
    setForm({ claimId: s.claimId, approvedAmount: s.approvedAmount, settlementDate: s.settlementDate, status: s.status as SettlementStatus });
    setEditId(s.settlementId);
    setError('');
    setShowModal(true);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      if (editId !== null) { await updateSettlement(editId, form); setSuccessMsg('Settlement updated.'); }
      else { await createSettlement(form); setSuccessMsg('Settlement created.'); }
      setShowModal(false);
      fetchData();
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err: any) { setError(err?.response?.data?.message || 'Operation failed.'); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this settlement?')) return;
    try { await deleteSettlement(id); setSuccessMsg('Deleted.'); fetchData(); setTimeout(() => setSuccessMsg(''), 3000); }
    catch { setError('Delete failed.'); }
  };

  const totalAmount = items.reduce((sum, s) => sum + (s.approvedAmount || 0), 0);
  const completed = items.filter((s) => s.status === 'COMPLETED').length;

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-header-title">Settlements</h1>
          <p className="page-header-sub">{items.length} settlement{items.length !== 1 ? 's' : ''}</p>
        </div>
        <button className="btn-csx btn-csx-primary" onClick={openCreate}>+ New Settlement</button>
      </div>

      {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}>{error}</div>}
      {successMsg && <div className="csx-alert csx-alert-success" style={{ marginBottom: 16 }}>{successMsg}</div>}

      {/* KPI strip */}
      <div className="kpi-grid" style={{ gridTemplateColumns: 'repeat(3, 1fr)', marginBottom: 20 }}>
        <div className="kpi-card" style={{ color: 'var(--success)' }}>
          <div className="kpi-icon-wrap" style={{ background: '#d1fae5', color: 'var(--success)' }}><Banknote size={22} strokeWidth={2} /></div>
          <div className="kpi-value">{items.length}</div>
          <div className="kpi-label">Total Settlements</div>
        </div>
        <div className="kpi-card" style={{ color: 'var(--accent)' }}>
          <div className="kpi-icon-wrap" style={{ background: '#dbeafe', color: 'var(--accent)' }}><DollarSign size={22} strokeWidth={2} /></div>
          <div className="kpi-value">${totalAmount.toLocaleString()}</div>
          <div className="kpi-label">Total Amount Paid</div>
        </div>
        <div className="kpi-card" style={{ color: 'var(--success)' }}>
          <div className="kpi-icon-wrap" style={{ background: '#d1fae5', color: 'var(--success)' }}><CheckCircle size={22} strokeWidth={2} /></div>
          <div className="kpi-value">{completed}</div>
          <div className="kpi-label">Completed</div>
        </div>
      </div>

      <div className="csx-card">
        <div className="csx-card-header">
          <span className="csx-card-header-title">Settlement Records</span>
          <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{items.length} record{items.length !== 1 ? 's' : ''}</span>
        </div>
        <div className="csx-table-wrap">
          {loading ? (
            <div style={{ padding: '48px 0', textAlign: 'center' }}><div className="spinner-border text-primary" /></div>
          ) : items.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-icon" style={{ fontSize: '2rem' }}>—</div>
              <div className="empty-state-title">No settlements yet</div>
              <div className="empty-state-sub">Settlement records will appear here.</div>
            </div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>ID</th><th>Claim ID</th><th>Amount</th>
                  <th>Settlement Date</th><th>Status</th><th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {items.map((s) => (
                  <tr key={s.settlementId}>
                    <td><span style={{ fontWeight: 700, color: 'var(--accent)' }}>#{s.settlementId}</span></td>
                    <td style={{ color: 'var(--text-secondary)' }}>#{s.claimId}</td>
                    <td><strong style={{ color: 'var(--success)' }}>${(s.approvedAmount || 0).toLocaleString()}</strong></td>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{s.settlementDate}</td>
                    <td>{statusBadge(s.status)}</td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <button className="btn-csx btn-csx-outline btn-csx-sm" onClick={() => openEdit(s)}>Edit</button>
                        <button className="btn-csx btn-csx-danger btn-csx-sm" onClick={() => handleDelete(s.settlementId)}>Delete</button>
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
                <h5 className="modal-title">{editId !== null ? 'Edit Settlement' : 'Create Settlement'}</h5>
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
                      <label>Settlement Amount ($) <span className="text-danger">*</span></label>
                      <input type="number" step="0.01" className="form-control" value={form.approvedAmount || ''} onChange={(e) => setForm({ ...form, approvedAmount: Number(e.target.value) })} required />
                    </div>
                  </div>
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label>Settlement Date <span className="text-danger">*</span></label>
                      <input type="date" className="form-control" value={form.settlementDate} onChange={(e) => setForm({ ...form, settlementDate: e.target.value })} required />
                    </div>
                    <div className="form-group col-md-6">
                      <label>Status</label>
                      <select className="form-control" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value as SettlementStatus })}>
                        {STATUSES.map((s) => <option key={s}>{s}</option>)}
                      </select>
                    </div>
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

export default SettlementsPage;
