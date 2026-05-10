import React, { useEffect, useState } from 'react';
import {
  getAllAdjusterTasks,
  createAdjusterTask,
  updateAdjusterTask,
  deleteAdjusterTask,
} from '../api/adjusterTasks';
import { AdjusterTaskRequest, AdjusterTaskResponse, TaskStatus } from '../types';
import { useAuth } from '../context/AuthContext';

const STATUSES: TaskStatus[] = ['OPEN', 'PENDING', 'IN_PROGRESS', 'COMPLETED', 'CLOSED'];
const statusColor: Record<string, string> = {
  OPEN: 'info', PENDING: 'warning', IN_PROGRESS: 'info', COMPLETED: 'success', CLOSED: 'secondary',
};

const empty = (userId: number): AdjusterTaskRequest => ({
  claimId: 0, adjusterId: userId, taskDescription: '', dueDate: '', status: 'PENDING',
});

const AdjusterTasksPage: React.FC = () => {
  const { userId } = useAuth();
  const [tasks, setTasks] = useState<AdjusterTaskResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [editing, setEditing] = useState<AdjusterTaskResponse | null>(null);
  const [form, setForm] = useState<AdjusterTaskRequest>(empty(userId || 0));
  const [saving, setSaving] = useState(false);
  const [formErr, setFormErr] = useState('');

  const load = async () => {
    setLoading(true);
    try { setTasks(await getAllAdjusterTasks()); }
    catch { setError('Failed to load adjuster tasks.'); }
    finally { setLoading(false); }
  };

  useEffect(() => { load(); }, []);

  const openNew = () => { setEditing(null); setForm(empty(userId || 0)); setFormErr(''); setShowModal(true); };
  const openEdit = (t: AdjusterTaskResponse) => {
    setEditing(t);
    setForm({ claimId: t.claimId, adjusterId: t.adjusterId, taskDescription: t.taskDescription, dueDate: t.dueDate, status: t.status as TaskStatus });
    setFormErr('');
    setShowModal(true);
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.claimId || !form.taskDescription || !form.dueDate) {
      setFormErr('Please fill in all required fields.'); return;
    }
    setSaving(true); setFormErr('');
    try {
      if (editing) await updateAdjusterTask(editing.taskId, form);
      else await createAdjusterTask(form);
      setShowModal(false);
      load();
    } catch (err: any) {
      setFormErr(err?.response?.data?.message || 'Save failed.');
    } finally { setSaving(false); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this task?')) return;
    try { await deleteAdjusterTask(id); load(); }
    catch { alert('Delete failed.'); }
  };

  const handle = (k: keyof AdjusterTaskRequest, v: any) => setForm(f => ({ ...f, [k]: v }));

  return (
    <div style={{ animation: 'fadeInUp .4s ease' }}>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 style={{ fontWeight: 700, color: 'var(--text-primary)', margin: 0 }}>Adjuster Tasks</h2>
        <button className="btn btn-csx" onClick={openNew}>+ New Task</button>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <div className="csx-card">
        <div className="csx-card-header"><span>All Tasks</span></div>
        <div className="csx-card-body p-0">
          {loading ? (
            <div className="text-center py-4"><div className="spinner-border text-primary" /></div>
          ) : tasks.length === 0 ? (
            <div className="text-center text-muted py-4">No tasks found.</div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>Task ID</th><th>Claim ID</th><th>Adjuster ID</th>
                  <th>Description</th><th>Due Date</th><th>Status</th><th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {tasks.map(t => (
                  <tr key={t.taskId}>
                    <td>#{t.taskId}</td>
                    <td>#{t.claimId}</td>
                    <td>{t.adjusterId}</td>
                    <td style={{ maxWidth: 240 }}>{t.taskDescription}</td>
                    <td>{new Date(t.dueDate).toLocaleDateString()}</td>
                    <td>
                      <span className={`csx-badge csx-badge-${statusColor[t.status] || 'secondary'}`}>{t.status}</span>
                    </td>
                    <td>
                      <div className="d-flex" style={{ gap: 6 }}>
                        <button className="btn btn-sm btn-outline-primary" onClick={() => openEdit(t)}>Edit</button>
                        <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(t.taskId)}>Delete</button>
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
        <div className="modal show d-block" style={{ background: 'rgba(0,0,0,.5)' }}>
          <div className="modal-dialog modal-lg">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">{editing ? 'Edit Task' : 'New Adjuster Task'}</h5>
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
                      <label style={{ fontWeight: 600, fontSize: 13 }}>Due Date *</label>
                      <input type="date" className="form-control" value={form.dueDate}
                        onChange={e => handle('dueDate', e.target.value)} />
                    </div>
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Description *</label>
                    <textarea className="form-control" rows={3} value={form.taskDescription}
                      onChange={e => handle('taskDescription', e.target.value)} />
                  </div>
                  <div className="form-group">
                    <label style={{ fontWeight: 600, fontSize: 13 }}>Status</label>
                    <select className="form-control" value={form.status} onChange={e => handle('status', e.target.value as TaskStatus)}>
                      {STATUSES.map(s => <option key={s}>{s}</option>)}
                    </select>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-outline-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                  <button type="submit" className="btn btn-csx" disabled={saving}>{saving ? 'Saving…' : 'Save Task'}</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default AdjusterTasksPage;
