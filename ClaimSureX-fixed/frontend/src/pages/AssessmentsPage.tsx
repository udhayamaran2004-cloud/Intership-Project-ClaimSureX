import React, { useEffect, useState } from 'react';
import {
  getAllAssessments, createAssessment, updateAssessment, deleteAssessment,
} from '../api/assessments';
import { AssessmentResponse, AssessmentRequest, AssessmentStatus } from '../types';

const STATUSES: AssessmentStatus[] = ['OPEN', 'PENDING', 'IN_PROGRESS', 'COMPLETED', 'CLOSED'];

const emptyForm: AssessmentRequest = {
  claimId: 0, assessorId: 0, assessmentDate: '', estimatedLoss: 0, notes: '', status: 'PENDING',
};

const statusBadge = (s: string) => {
  const map: Record<string, string> = {
    OPEN: 'badge-open', PENDING: 'badge-pending', IN_PROGRESS: 'badge-open',
    COMPLETED: 'badge-completed', CLOSED: 'badge-inactive',
  };
  return <span className={`csx-badge ${map[s] || 'badge-inactive'}`}>{s.replace('_', ' ')}</span>;
};

const AssessmentsPage: React.FC = () => {
  const [items, setItems] = useState<AssessmentResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState<AssessmentRequest>(emptyForm);
  const [editId, setEditId] = useState<number | null>(null);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');

  const fetchData = async () => {
    setLoading(true);
    try { setItems(await getAllAssessments()); }
    catch { setError('Failed to load assessments.'); }
    setLoading(false);
  };

  useEffect(() => { fetchData(); }, []);

  const openCreate = () => { setForm(emptyForm); setEditId(null); setError(''); setShowModal(true); };
  const openEdit = (a: AssessmentResponse) => {
    setForm({
      claimId: a.claimId,
      assessorId: a.assessorId,
      assessmentDate: a.assessmentDate,
      estimatedLoss: a.estimatedLoss,
      notes: a.notes,
      status: a.status,
    });
    setEditId(a.assessmentId);
    setError('');
    setShowModal(true);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      const dataToSend = { ...form };
      if (!dataToSend.notes || dataToSend.notes.trim() === '') {
        delete dataToSend.notes;
      }
      if (editId !== null) { await updateAssessment(editId, dataToSend); setSuccessMsg('Assessment updated.'); }
      else { await createAssessment(dataToSend); setSuccessMsg('Assessment created.'); }
      setShowModal(false);
      fetchData();
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err: any) { setError(err?.response?.data?.message || 'Operation failed.'); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this assessment?')) return;
    try { await deleteAssessment(id); setSuccessMsg('Deleted.'); fetchData(); setTimeout(() => setSuccessMsg(''), 3000); }
    catch { setError('Delete failed.'); }
  };

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-header-title">Assessments</h1>
          <p className="page-header-sub">{items.length} assessment{items.length !== 1 ? 's' : ''}</p>
        </div>
        <button className="btn-csx btn-csx-primary" onClick={openCreate}>+ New Assessment</button>
      </div>

      {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}>{error}</div>}
      {successMsg && <div className="csx-alert csx-alert-success" style={{ marginBottom: 16 }}>{successMsg}</div>}

      <div className="csx-card">
        <div className="csx-card-header">
          <span className="csx-card-header-title">Assessment Records</span>
          <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{items.length} record{items.length !== 1 ? 's' : ''}</span>
        </div>
        <div className="csx-table-wrap">
          {loading ? (
            <div style={{ padding: '48px 0', textAlign: 'center' }}><div className="spinner-border text-primary" /></div>
          ) : items.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-icon" style={{ fontSize: '2rem' }}>—</div>
              <div className="empty-state-title">No assessments yet</div>
              <div className="empty-state-sub">Assessment records will appear here.</div>
            </div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>ID</th><th>Claim ID</th><th>Assessor ID</th>
                  <th>Estimated Loss</th><th>Notes</th><th>Status</th><th>Assessed</th><th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {items.map((a) => (
                  <tr key={a.assessmentId}>
                    <td><span style={{ fontWeight: 700, color: 'var(--accent)' }}>{`#${a.assessmentId}`}</span></td>
                    <td style={{ color: 'var(--text-secondary)' }}>{`#${a.claimId}`}</td>
                    <td style={{ color: 'var(--text-secondary)' }}>{a.assessorId}</td>
                    <td style={{ fontWeight: 600, color: 'var(--success)' }}>${(a.estimatedLoss || 0).toLocaleString()}</td>
                    <td>
                      <span title={a.notes} style={{ maxWidth: 150, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', display: 'block', color: 'var(--text-secondary)', fontSize: '0.82rem' }}>
                        {a.notes}
                      </span>
                    </td>
                    <td>{statusBadge(a.status)}</td>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{a.assessmentDate || '—'}</td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <button className="btn-csx btn-csx-outline btn-csx-sm" onClick={() => openEdit(a)}>Edit</button>
                        <button className="btn-csx btn-csx-danger btn-csx-sm" onClick={() => handleDelete(a.assessmentId)}>Delete</button>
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
                <h5 className="modal-title">{editId !== null ? 'Edit Assessment' : 'Create Assessment'}</h5>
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
                      <label>Assessor ID <span className="text-danger">*</span></label>
                      <input type="number" className="form-control" value={form.assessorId || ''} onChange={(e) => setForm({ ...form, assessorId: Number(e.target.value) })} required />
                    </div>
                  </div>
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label>Assessment Date <span className="text-danger">*</span></label>
                      <input type="date" className="form-control" value={form.assessmentDate} max={new Date().toISOString().split('T')[0]} onChange={(e) => setForm({ ...form, assessmentDate: e.target.value })} required />
                    </div>
                    <div className="form-group col-md-6">
                      <label>Estimated Loss ($) <span className="text-danger">*</span></label>
                      <input type="number" step="0.01" className="form-control" value={form.estimatedLoss || ''} onChange={(e) => setForm({ ...form, estimatedLoss: Number(e.target.value) })} required />
                    </div>
                  </div>
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label>Status</label>
                      <select className="form-control" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value as AssessmentStatus })}>
                        {STATUSES.map((s) => <option key={s}>{s}</option>)}
                      </select>
                    </div>
                  </div>
                  <div className="form-group">
                    <label>Assessment Notes</label>
                    <textarea className="form-control" rows={3} value={form.notes ?? ''} onChange={(e) => setForm({ ...form, notes: e.target.value })} />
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

export default AssessmentsPage;
