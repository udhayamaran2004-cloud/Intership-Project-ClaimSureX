import React, { useEffect, useState } from 'react';
import { getNotificationsByUserId, createNotification, updateNotificationStatus, deleteNotification } from '../api/notifications';
import { NotificationResponse, NotificationRequest, NotificationCategory } from '../types';
import { useAuth } from '../context/AuthContext';

const ALL_CATEGORIES: NotificationCategory[] = ['CLAIM', 'ASSESSMENT', 'PAYMENT', 'FRAUD'];

const ROLE_CATEGORIES: Record<string, NotificationCategory[]> = {
  ADMIN:        ['CLAIM', 'ASSESSMENT', 'PAYMENT', 'FRAUD'],
  MANAGER:      ['CLAIM', 'ASSESSMENT', 'PAYMENT', 'FRAUD'],
  ADJUSTER:     ['CLAIM', 'ASSESSMENT', 'PAYMENT'],
  INVESTIGATOR: ['FRAUD', 'CLAIM'],
  AGENT:        ['CLAIM'],
  CUSTOMER:     ['CLAIM', 'ASSESSMENT', 'PAYMENT'],
};

const statusBadge = (s: string) => {
  const map: Record<string, string> = { UNREAD: 'badge-open', READ: 'badge-completed', DISMISSED: 'badge-inactive' };
  return <span className={`csx-badge ${map[s] || 'badge-inactive'}`}>{s}</span>;
};

const categoryBadge = (c: string) => (
  <span className="csx-badge badge-open">{c}</span>
);

const NotificationsPage: React.FC = () => {
  const { userId, role } = useAuth();
  const isCustomer = role === 'CUSTOMER';
  const allowedCategories: NotificationCategory[] =
    (role && ROLE_CATEGORIES[role.replace('ROLE_', '')]) ?? ALL_CATEGORIES;
  const [items, setItems] = useState<NotificationResponse[]>([]);
  const [loading, setLoading] = useState(false);
  const [showModal, setShowModal] = useState(false);
  const [searchUserId, setSearchUserId] = useState(userId ? String(userId) : '');
  const [form, setForm] = useState<NotificationRequest>({
    userId: userId || 0, message: '', category: allowedCategories[0] ?? 'CLAIM', status: 'UNREAD',
  });
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');

  const fetchData = async (uid: number) => {
    setLoading(true);
    setError('');
    try {
      const data = await getNotificationsByUserId(uid);
      setItems(Array.isArray(data) ? data : []);
    } catch { setError('Failed to load notifications.'); }
    setLoading(false);
  };

  useEffect(() => {
    if (userId) fetchData(userId);
  }, [userId]);

  const handleSearch = () => {
    const uid = Number(searchUserId);
    if (uid > 0) fetchData(uid);
    else setError('Please enter a valid User ID.');
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      await createNotification(form);
      setSuccessMsg('Notification sent.');
      setShowModal(false);
      if (userId) fetchData(userId);
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err: any) { setError(err?.response?.data?.message || 'Failed to send notification.'); }
  };

  const handleStatusUpdate = async (id: number, status: string) => {
    try {
      await updateNotificationStatus(id, status);
      setSuccessMsg('Marked as read.');
      if (userId) fetchData(Number(searchUserId) || userId);
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch { setError('Update failed.'); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this notification?')) return;
    try {
      await deleteNotification(id);
      setSuccessMsg('Deleted.');
      setItems((prev) => prev.filter((n) => n.notificationId !== id));
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch { setError('Delete failed.'); }
  };

  const unreadCount = items.filter((n) => n.status === 'UNREAD').length;

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-header-title">
            Notifications
            {unreadCount > 0 && (
              <span className="csx-badge badge-denied" style={{ fontSize: '0.7rem' }}>
                {unreadCount} unread
              </span>
            )}
          </h1>
          <p className="page-header-sub">{items.length} notification{items.length !== 1 ? 's' : ''}</p>
        </div>
        {!isCustomer && (
          <button className="btn-csx btn-csx-primary" onClick={() => setShowModal(true)}>
            + Send Notification
          </button>
        )}
      </div>

      {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}>{error}</div>}
      {successMsg && <div className="csx-alert csx-alert-success" style={{ marginBottom: 16 }}>{successMsg}</div>}

      {/* Search by User ID — staff only */}
      {!isCustomer && (
        <div className="csx-toolbar" style={{ marginBottom: 16 }}>
          <div className="csx-search" style={{ maxWidth: 340 }}>
            <span className="csx-search-icon">🔍</span>
            <input
              type="number"
              placeholder="Search notifications by User ID..."
              value={searchUserId}
              onChange={(e) => setSearchUserId(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
            />
          </div>
          <button className="btn-csx btn-csx-outline" onClick={handleSearch}>Search</button>
        </div>
      )}

      <div className="csx-card">
        <div className="csx-card-header">
          <span className="csx-card-header-title">Notification Inbox</span>
          {unreadCount > 0 && (
            <span style={{ fontSize: '0.8rem', color: 'var(--danger)', fontWeight: 600 }}>{unreadCount} unread</span>
          )}
        </div>
        <div className="csx-table-wrap">
          {loading ? (
            <div style={{ padding: '48px 0', textAlign: 'center' }}><div className="spinner-border text-primary" /></div>
          ) : items.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-icon" style={{ fontSize: '2rem' }}>—</div>
              <div className="empty-state-title">No notifications</div>
              <div className="empty-state-sub">Notifications will appear here when they arrive.</div>
            </div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>ID</th><th>User ID</th><th>Category</th><th>Message</th>
                  <th>Status</th><th>Created</th><th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {items.map((n) => (
                  <tr key={n.notificationId} style={n.status === 'UNREAD' ? { background: '#eff6ff' } : {}}>
                    <td><span style={{ fontWeight: 700, color: 'var(--accent)' }}>#{n.notificationId}</span></td>
                    <td style={{ color: 'var(--text-secondary)' }}>{n.userId}</td>
                    <td>{categoryBadge(n.category)}</td>
                    <td>
                      <span title={n.message} style={{ maxWidth: 200, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', display: 'block', color: 'var(--text-secondary)', fontSize: '0.82rem' }}>
                        {n.message}
                      </span>
                    </td>
                    <td>{statusBadge(n.status)}</td>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{n.createdDate ? String(n.createdDate).substring(0, 10) : '—'}</td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        {n.status === 'UNREAD' && (
                          <button className="btn-csx btn-csx-outline btn-csx-sm" onClick={() => handleStatusUpdate(n.notificationId, 'READ')}>Mark Read</button>
                        )}
                        {!isCustomer && (
                          <button className="btn-csx btn-csx-danger btn-csx-sm" onClick={() => handleDelete(n.notificationId)}>Delete</button>
                        )}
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
          <div className="modal-dialog" onClick={(e) => e.stopPropagation()}>
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">Send Notification</h5>
                <button className="close" onClick={() => setShowModal(false)}><span>&times;</span></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
                  {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}>{error}</div>}
                  <div className="form-group">
                    <label>User ID <span className="text-danger">*</span></label>
                    <input type="number" className="form-control" value={form.userId || ''} onChange={(e) => setForm({ ...form, userId: Number(e.target.value) })} required />
                  </div>
                  <div className="form-group">
                    <label>Category</label>
                    <select className="form-control" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value as NotificationCategory })}>
                      {allowedCategories.map((c) => <option key={c}>{c}</option>)}
                    </select>
                  </div>
                  <div className="form-group">
                    <label>Message <span className="text-danger">*</span></label>
                    <textarea className="form-control" rows={3} value={form.message} onChange={(e) => setForm({ ...form, message: e.target.value })} required />
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                  <button type="submit" className="btn-csx btn-csx-primary">Send</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default NotificationsPage;
