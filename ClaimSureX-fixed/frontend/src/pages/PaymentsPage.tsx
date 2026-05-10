import React, { useEffect, useState } from 'react';
import { getAllPayments, createPayment, deletePayment } from '../api/payments';
import { PaymentRequest, PaymentResponse, PaymentMethod, PaymentStatus } from '../types';

const METHODS: PaymentMethod[] = ['BANK_TRANSFER', 'CHEQUE'];
const STATUSES: PaymentStatus[] = ['PENDING', 'COMPLETED', 'FAILED'];
const statusColor: Record<string, string> = {
  PENDING: 'warning', COMPLETED: 'success', FAILED: 'danger',
};

const PaymentsPage: React.FC = () => {
  const [items, setItems] = useState<PaymentResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState<PaymentRequest>({
    settlementId: 0, amount: 0, paymentMethod: 'BANK_TRANSFER', paymentDate: '', status: 'PENDING',
  });
  const [saving, setSaving] = useState(false);
  const [formErr, setFormErr] = useState('');

  const load = async () => {
    setLoading(true);
    try { setItems(await getAllPayments()); }
    catch { setError('Failed to load payments.'); }
    finally { setLoading(false); }
  };
  useEffect(() => { load(); }, []);

  const handle = (k: keyof PaymentRequest, v: any) => setForm(f => ({ ...f, [k]: v }));

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.settlementId || !form.amount || !form.paymentDate) {
      setFormErr('Fill in all required fields.'); return;
    }
    setSaving(true); setFormErr('');
    try {
      await createPayment(form);
      setShowModal(false);
      setForm({ settlementId: 0, amount: 0, paymentMethod: 'BANK_TRANSFER', paymentDate: '', status: 'PENDING' });
      load();
    } catch (err: any) {
      setFormErr(err?.response?.data?.message || 'Save failed.');
    } finally { setSaving(false); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this payment record?')) return;
    try { await deletePayment(id); load(); }
    catch { alert('Delete failed.'); }
  };

  return (
    <div style={{ animation: 'fadeInUp .4s ease' }}>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 style={{ fontWeight: 700, color: 'var(--text-primary)', margin: 0 }}>Payments</h2>
        <button className="btn btn-csx" onClick={() => { setFormErr(''); setShowModal(true); }}>
          + New Payment
        </button>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="csx-card">
        <div className="csx-card-header"><span>Payment Records</span></div>
        <div className="csx-card-body p-0">
          {loading ? (
            <div className="text-center py-4"><div className="spinner-border text-primary" /></div>
          ) : items.length === 0 ? (
            <div className="text-center text-muted py-4">No payment records found.</div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>Payment ID</th><th>Settlement ID</th><th>Amount</th>
                  <th>Method</th><th>Date</th><th>Status</th><th>Action</th>
                </tr>
              </thead>
              <tbody>
                {items.map(p => (
                  <tr key={p.paymentId}>
                    <td>#{p.paymentId}</td>
                    <td>#{p.settlementId}</td>
                    <td style={{ fontWeight: 600 }}>${Number(p.amount).toLocaleString()}</td>
                    <td>{p.paymentMethod}</td>
                    <td>{new Date(p.paymentDate).toLocaleDateString()}</td>
                    <td>
                      <span className={`csx-badge csx-badge-${statusColor[p.status] || 'secondary'}`}>{p.status}</span>
                    </td>
                    <td>
                      <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(p.paymentId)}>Delete</button>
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
                <h5 className="modal-title">New Payment</h5>
                <button className="close" onClick={() => setShowModal(false)}><span>×</span></button>
              </div>
              <form onSubmit={handleSave}>
                <div className="modal-body">
                  {formErr && <div className="alert alert-danger">{formErr}</div>}
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Settlement ID *</label>
                    <input type="number" className="form-control" value={form.settlementId || ''}
                      onChange={e => handle('settlementId', Number(e.target.value))} />
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Amount ($) *</label>
                    <input type="number" className="form-control" value={form.amount || ''}
                      onChange={e => handle('amount', Number(e.target.value))} min={0.01} step={0.01} />
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Payment Method</label>
                    <select className="form-control" value={form.paymentMethod} onChange={e => handle('paymentMethod', e.target.value as PaymentMethod)}>
                      {METHODS.map(m => <option key={m}>{m}</option>)}
                    </select>
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Payment Date *</label>
                    <input type="date" className="form-control" value={form.paymentDate}
                      onChange={e => handle('paymentDate', e.target.value)} />
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Status</label>
                    <select className="form-control" value={form.status} onChange={e => handle('status', e.target.value as PaymentStatus)}>
                      {STATUSES.map(s => <option key={s}>{s}</option>)}
                    </select>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-outline-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                  <button type="submit" className="btn btn-csx" disabled={saving}>{saving ? 'Saving…' : 'Create Payment'}</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default PaymentsPage;
