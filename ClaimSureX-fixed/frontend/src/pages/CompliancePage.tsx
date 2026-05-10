import React, { useEffect, useState } from 'react';
import { getAllComplianceRecords, createComplianceRecord, deleteComplianceRecord } from '../api/compliance';
import { ComplianceRecordRequest, ComplianceRecordResponse, ComplianceCheckType, ComplianceResult } from '../types';

const CHECK_TYPES: ComplianceCheckType[] = ['KYC', 'AML', 'REGULATORY'];
const RESULTS: ComplianceResult[] = ['PASS', 'FAIL'];
const resultColor: Record<string, string> = { PASS: 'success', FAIL: 'danger' };

const CompliancePage: React.FC = () => {
  const [items, setItems] = useState<ComplianceRecordResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState<ComplianceRecordRequest>({
    claimId: 0, checkType: 'KYC', result: 'PASS', checkedDate: '', notes: '',
  });
  const [saving, setSaving] = useState(false);
  const [formErr, setFormErr] = useState('');

  const load = async () => {
    setLoading(true);
    try { setItems(await getAllComplianceRecords()); }
    catch { setError('Failed to load compliance records.'); }
    finally { setLoading(false); }
  };
  useEffect(() => { load(); }, []);

  const handle = (k: keyof ComplianceRecordRequest, v: any) => setForm(f => ({ ...f, [k]: v }));

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.claimId || !form.checkedDate) {
      setFormErr('Fill in all required fields.'); return;
    }
    setSaving(true); setFormErr('');
    try {
      await createComplianceRecord(form);
      setShowModal(false);
      setForm({ claimId: 0, checkType: 'KYC', result: 'PASS', checkedDate: '', notes: '' });
      load();
    } catch (err: any) {
      setFormErr(err?.response?.data?.message || 'Save failed.');
    } finally { setSaving(false); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this compliance record?')) return;
    try { await deleteComplianceRecord(id); load(); }
    catch { alert('Delete failed.'); }
  };

  return (
    <div style={{ animation: 'fadeInUp .4s ease' }}>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 style={{ fontWeight: 700, color: 'var(--text-primary)', margin: 0 }}>Compliance Records</h2>
        <button className="btn btn-csx" onClick={() => { setFormErr(''); setShowModal(true); }}>
          + New Record
        </button>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="csx-card">
        <div className="csx-card-header"><span>Compliance Checks</span></div>
        <div className="csx-card-body p-0">
          {loading ? (
            <div className="text-center py-4"><div className="spinner-border text-primary" /></div>
          ) : items.length === 0 ? (
            <div className="text-center text-muted py-4">No compliance records found.</div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>ID</th><th>Claim ID</th><th>Check Type</th>
                  <th>Result</th><th>Checked Date</th><th>Notes</th><th>Action</th>
                </tr>
              </thead>
              <tbody>
                {items.map(c => (
                  <tr key={c.complianceId}>
                    <td>#{c.complianceId}</td>
                    <td>#{c.claimId}</td>
                    <td>{c.checkType}</td>
                    <td>
                      <span className={`csx-badge csx-badge-${resultColor[c.result] || 'secondary'}`}>{c.result}</span>
                    </td>
                    <td>{new Date(c.checkedDate).toLocaleDateString()}</td>
                    <td style={{ maxWidth: 200 }}>{c.notes}</td>
                    <td>
                      <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(c.complianceId)}>Delete</button>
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
                <h5 className="modal-title">New Compliance Record</h5>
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
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label style={{ fontWeight: 600, fontSize: 13 }}>Check Type</label>
                      <select className="form-control" value={form.checkType} onChange={e => handle('checkType', e.target.value as ComplianceCheckType)}>
                        {CHECK_TYPES.map(t => <option key={t}>{t}</option>)}
                      </select>
                    </div>
                    <div className="form-group col-md-6">
                      <label style={{ fontWeight: 600, fontSize: 13 }}>Result</label>
                      <select className="form-control" value={form.result} onChange={e => handle('result', e.target.value as ComplianceResult)}>
                        {RESULTS.map(r => <option key={r}>{r}</option>)}
                      </select>
                    </div>
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Checked Date *</label>
                    <input type="date" className="form-control" value={form.checkedDate}
                      onChange={e => handle('checkedDate', e.target.value)} />
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Notes</label>
                    <textarea className="form-control" rows={3} value={form.notes}
                      onChange={e => handle('notes', e.target.value)} />
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-outline-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                  <button type="submit" className="btn btn-csx" disabled={saving}>{saving ? 'Saving…' : 'Save Record'}</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default CompliancePage;
