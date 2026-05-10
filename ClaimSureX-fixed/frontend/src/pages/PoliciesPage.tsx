import React, { useEffect, useState } from 'react';
import {
  getAllPolicies, createPolicy, updatePolicy, deletePolicy, getPoliciesByCustomer,
} from '../api/policies';
import { PolicyResponse, PolicyRequest, ProductType, PolicyStatus } from '../types';
import { useAuth } from '../context/AuthContext';

const PRODUCT_TYPES: ProductType[] = ['AUTO', 'HOME', 'HEALTH', 'LIFE'];
const STATUSES: PolicyStatus[] = ['ACTIVE', 'INACTIVE', 'EXPIRED', 'CANCELLED'];

const emptyForm: PolicyRequest = {
  policyNumber: '',
  customerId: 0,
  productType: 'AUTO',
  effectiveDate: '',
  expiryDate: '',
  status: 'ACTIVE',
};

const statusBadge = (s: string) => {
  const map: Record<string, string> = {
    ACTIVE: 'badge-active', INACTIVE: 'badge-inactive',
    EXPIRED: 'badge-expired', CANCELLED: 'badge-cancelled', PENDING: 'badge-pending',
  };
  return <span className={`csx-badge ${map[s] || 'badge-inactive'}`}>{s}</span>;
};

const productTypeBadge = (t: string) => (
  <span className="csx-badge badge-open">{t}</span>
);

const PoliciesPage: React.FC = () => {
  const { role, userId } = useAuth();
  const isCustomer = role === 'CUSTOMER';
  const [policies, setPolicies] = useState<PolicyResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState<PolicyRequest>(emptyForm);
  const [editId, setEditId] = useState<number | null>(null);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [searchTerm, setSearchTerm] = useState('');

  const fetchPolicies = async () => {
    setLoading(true);
    try {
      const data = isCustomer && userId
        ? await getPoliciesByCustomer(userId)
        : await getAllPolicies();
      setPolicies(data);
    } catch {
      setError('Failed to load policies.');
    }
    setLoading(false);
  };

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => { fetchPolicies(); }, [isCustomer, userId]);

  const openCreate = () => { setForm(emptyForm); setEditId(null); setError(''); setShowModal(true); };

  const openEdit = (p: PolicyResponse) => {
    setForm({
      policyNumber: p.policyNumber, customerId: p.customerId,
      productType: p.productType, effectiveDate: p.effectiveDate,
      expiryDate: p.expiryDate, status: p.status,
    });
    setEditId(p.policyId);
    setError('');
    setShowModal(true);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      if (editId !== null) {
        await updatePolicy(editId, form);
        setSuccessMsg('Policy updated successfully.');
      } else {
        await createPolicy(form);
        setSuccessMsg('Policy created successfully.');
      }
      setShowModal(false);
      fetchPolicies();
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err: any) {
      setError(err?.response?.data?.message || 'Operation failed.');
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this policy?')) return;
    try {
      await deletePolicy(id);
      setSuccessMsg('Policy deleted.');
      fetchPolicies();
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch {
      setError('Delete failed.');
    }
  };

  const filtered = policies.filter(
    (p) =>
      p.policyNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
      String(p.customerId).includes(searchTerm)
  );

  return (
    <div className="fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-header-title">{isCustomer ? 'My Policies' : 'Policies'}</h1>
          <p className="page-header-sub">{policies.length} total polic{policies.length !== 1 ? 'ies' : 'y'}</p>
        </div>
        {!isCustomer && (
          <button className="btn-csx btn-csx-primary" onClick={openCreate}>+ New Policy</button>
        )}
      </div>

      {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}>{error}</div>}
      {successMsg && <div className="csx-alert csx-alert-success" style={{ marginBottom: 16 }}>{successMsg}</div>}

      <div className="csx-toolbar">
        <div className="csx-search">
          <span className="csx-search-icon">🔍</span>
          <input
            placeholder="Search by policy number or customer ID..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>
      </div>

      <div className="csx-card">
        <div className="csx-card-header">
          <span className="csx-card-header-title">Policies</span>
          <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{filtered.length} result{filtered.length !== 1 ? 's' : ''}</span>
        </div>
        <div className="csx-table-wrap">
          {loading ? (
            <div style={{ padding: '48px 0', textAlign: 'center' }}>
              <div className="spinner-border text-primary" />
            </div>
          ) : filtered.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-icon" style={{ fontSize: '2rem' }}>—</div>
              <div className="empty-state-title">{searchTerm ? 'No policies match your search' : 'No policies yet'}</div>
              <div className="empty-state-sub">Policies will appear here once created.</div>
            </div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Policy Number</th>
                  <th>Customer ID</th>
                  <th>Product Type</th>
                  <th>Effective Date</th>
                  <th>Expiry Date</th>
                  <th>Status</th>
                  {!isCustomer && <th>Actions</th>}
                </tr>
              </thead>
              <tbody>
                {filtered.map((p) => (
                  <tr key={p.policyId}>
                    <td><span style={{ fontWeight: 700, color: 'var(--accent)' }}>#{p.policyId}</span></td>
                    <td style={{ fontWeight: 600 }}>{p.policyNumber}</td>
                    <td style={{ color: 'var(--text-secondary)' }}>{p.customerId}</td>
                    <td>{productTypeBadge(p.productType)}</td>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{p.effectiveDate}</td>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{p.expiryDate}</td>
                    <td>{statusBadge(p.status)}</td>
                    {!isCustomer && (
                      <td>
                        <div style={{ display: 'flex', gap: 6 }}>
                          <button className="btn-csx btn-csx-outline btn-csx-sm" onClick={() => openEdit(p)}>Edit</button>
                          <button className="btn-csx btn-csx-danger btn-csx-sm" onClick={() => handleDelete(p.policyId)}>Delete</button>
                        </div>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>

      {/* Create / Edit Modal */}
      {showModal && (
        <div className="modal d-block" style={{ backgroundColor: 'rgba(0,0,0,0.5)' }} onClick={() => setShowModal(false)}>
          <div className="modal-dialog modal-lg" onClick={(e) => e.stopPropagation()}>
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">{editId !== null ? 'Edit Policy' : 'Create New Policy'}</h5>
                <button className="close" onClick={() => setShowModal(false)}><span>&times;</span></button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="modal-body">
                  {error && <div className="csx-alert csx-alert-danger" style={{ marginBottom: 16 }}>{error}</div>}
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label>Policy Number <span className="text-danger">*</span></label>
                      <input className="form-control" placeholder="POL-1001" value={form.policyNumber} onChange={(e) => setForm({ ...form, policyNumber: e.target.value })} required />
                    </div>
                    <div className="form-group col-md-6">
                      <label>Customer ID <span className="text-danger">*</span></label>
                      <input type="number" className="form-control" value={form.customerId || ''} onChange={(e) => setForm({ ...form, customerId: Number(e.target.value) })} required />
                    </div>
                  </div>
                  <div className="form-row">
                    <div className="form-group col-md-4">
                      <label>Product Type</label>
                      <select className="form-control" value={form.productType} onChange={(e) => setForm({ ...form, productType: e.target.value as ProductType })}>
                        {PRODUCT_TYPES.map((t) => <option key={t}>{t}</option>)}
                      </select>
                    </div>
                    <div className="form-group col-md-4">
                      <label>Status</label>
                      <select className="form-control" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value as PolicyStatus })}>
                        {STATUSES.map((s) => <option key={s}>{s}</option>)}
                      </select>
                    </div>
                  </div>
                  <div className="form-row">
                    <div className="form-group col-md-6">
                      <label>Effective Date <span className="text-danger">*</span></label>
                      <input type="date" className="form-control" value={form.effectiveDate} onChange={(e) => setForm({ ...form, effectiveDate: e.target.value })} required />
                    </div>
                    <div className="form-group col-md-6">
                      <label>Expiry Date <span className="text-danger">*</span></label>
                      <input type="date" className="form-control" value={form.expiryDate} onChange={(e) => setForm({ ...form, expiryDate: e.target.value })} required />
                    </div>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                  <button type="submit" className="btn-csx btn-csx-primary">{editId !== null ? 'Update Policy' : 'Create Policy'}</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default PoliciesPage;
