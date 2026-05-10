import React, { useEffect, useState, useCallback } from 'react';
import { useParams, useHistory } from 'react-router-dom';
import { getClaimById } from '../api/claims';
import { getDocumentsByClaimId, uploadDocument, deleteDocument, downloadDocument } from '../api/documents';
import { ClaimResponse, DocumentResponse } from '../types';
import { useAuth } from '../context/AuthContext';

const DOC_TYPES = ['FNOL_REPORT', 'POLICE_REPORT', 'MEDICAL_REPORT', 'PHOTOS', 'INVOICES', 'OTHER'];

const statusColor: Record<string, string> = {
  PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger',
  UNDER_REVIEW: 'info', CLOSED: 'secondary',
};
const verifyColor: Record<string, string> = {
  PENDING: 'warning', VERIFIED: 'success', REJECTED: 'danger',
};

const ClaimDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const { role } = useAuth();
  const history = useHistory();
  const claimId = Number(id);

  const [claim, setClaim] = useState<ClaimResponse | null>(null);
  const [docs, setDocs] = useState<DocumentResponse[]>([]);
  const [loadingClaim, setLoadingClaim] = useState(true);
  const [loadingDocs, setLoadingDocs] = useState(true);
  const [error, setError] = useState('');

  // upload state
  const [docType, setDocType] = useState(DOC_TYPES[0]);
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [fileInputKey, setFileInputKey] = useState(0); // increment to reset the file input
  const [uploading, setUploading] = useState(false);
  const [uploadErr, setUploadErr] = useState('');
  const [uploadOk, setUploadOk] = useState('');

  const canUpload = ['ADMIN', 'MANAGER', 'AGENT', 'ADJUSTER', 'CUSTOMER'].includes(role || '');
  const canDelete = ['ADMIN', 'MANAGER', 'ADJUSTER'].includes(role || '');

  const fetchClaim = useCallback(async () => {
    try {
      const c = await getClaimById(claimId);
      setClaim(c);
    } catch {
      setError('Failed to load claim details.');
    } finally {
      setLoadingClaim(false);
    }
  }, [claimId]);

  const fetchDocs = useCallback(async () => {
    try {
      const d = await getDocumentsByClaimId(claimId);
      setDocs(d);
    } catch {
      // docs endpoint may return empty
      setDocs([]);
    } finally {
      setLoadingDocs(false);
    }
  }, [claimId]);

  useEffect(() => { fetchClaim(); fetchDocs(); }, [fetchClaim, fetchDocs]);

  const handleUpload = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedFile) { setUploadErr('Please select a file.'); return; }
    if (selectedFile.size > 10 * 1024 * 1024) { setUploadErr('File must be under 10 MB.'); return; }
    const allowed = ['application/pdf', 'image/jpeg', 'image/jpg', 'image/png'];
    if (!allowed.includes(selectedFile.type)) { setUploadErr('Only PDF, JPG, and PNG files are allowed.'); return; }
    setUploading(true); setUploadErr(''); setUploadOk('');
    try {
      await uploadDocument(claimId, docType, selectedFile);
      setUploadOk('Document uploaded successfully.');
      setSelectedFile(null);
      setFileInputKey(k => k + 1); // reset the native file input
      fetchDocs();
    } catch (err: any) {
      setUploadErr(err?.response?.data?.message || 'Upload failed.');
    } finally {
      setUploading(false);
    }
  };

  const handleDelete = async (docId: number) => {
    if (!window.confirm('Delete this document?')) return;
    try {
      await deleteDocument(docId);
      setDocs(d => d.filter(x => x.docId !== docId));
    } catch {
      alert('Delete failed.');
    }
  };

  if (loadingClaim) {
    return (
      <div className="d-flex justify-content-center align-items-center" style={{ height: 200 }}>
        <div className="spinner-border text-primary" />
      </div>
    );
  }
  if (error) {
    return <div className="alert alert-danger">{error}</div>;
  }
  if (!claim) return null;

  return (
    <div style={{ animation: 'fadeInUp .4s ease' }}>
      <div className="d-flex align-items-center mb-4" style={{ gap: 12 }}>
        <button className="btn btn-sm btn-outline-secondary" onClick={() => history.goBack()}>
          ← Back
        </button>
        <h2 className="mb-0" style={{ fontWeight: 700, color: 'var(--text-primary)' }}>
          Claim #{claim.claimId}
        </h2>
        <span className={`badge badge-${statusColor[claim.status] || 'secondary'}`}
          style={{ fontSize: 13, padding: '5px 12px', borderRadius: 20 }}>
          {claim.status}
        </span>
      </div>

      {/* Claim Info */}
      <div className="csx-card mb-4">
        <div className="csx-card-header"><span>Claim Information</span></div>
        <div className="csx-card-body">
          <div className="row">
            {[
              ['Policy ID', claim.policyId],
              ['Reported By', claim.reportedByUserId],
              ['Loss Date', new Date(claim.lossDate).toLocaleDateString()],
              ['Reported Date', new Date(claim.reportedDate).toLocaleDateString()],
              ['Loss Type', claim.lossType],
            ].map(([label, val]) => (
              <div className="col-md-4 mb-3" key={String(label)}>
                <div style={{ fontSize: 11, fontWeight: 600, color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: 1 }}>{label}</div>
                <div style={{ fontWeight: 600, marginTop: 2 }}>{val}</div>
              </div>
            ))}
          </div>
          <div>
            <div style={{ fontSize: 11, fontWeight: 600, color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: 1 }}>Description</div>
            <p style={{ marginTop: 4 }}>{claim.lossDescription}</p>
          </div>
        </div>
      </div>

      {/* Documents */}
      <div className="csx-card mb-4">
        <div className="csx-card-header"><span>Documents</span></div>
        <div className="csx-card-body">
          {loadingDocs ? (
            <div className="text-center py-3"><div className="spinner-border spinner-border-sm text-primary" /></div>
          ) : docs.length === 0 ? (
            <div className="text-center text-muted py-3">No documents uploaded for this claim.</div>
          ) : (
            <table className="csx-table">
              <thead>
                <tr>
                  <th>File Name</th>
                  <th>Type</th>
                  <th>Size</th>
                  <th>Uploaded</th>
                  <th>Verification</th>
                  {canDelete && <th style={{ width: 80 }}>Action</th>}
                </tr>
              </thead>
              <tbody>
                {docs.map(doc => (
                  <tr key={doc.docId}>
                    <td>
                      <button
                        className="btn btn-link p-0"
                        style={{ textAlign: 'left' }}
                        onClick={() => downloadDocument(doc.docId, doc.originalFileName)}
                      >
                        {doc.originalFileName}
                      </button>
                    </td>
                    <td>{doc.documentType}</td>
                    <td>{(doc.fileSize / 1024).toFixed(1)} KB</td>
                    <td>{new Date(doc.uploadedDate).toLocaleDateString()}</td>
                    <td>
                      <span className={`csx-badge csx-badge-${verifyColor[doc.verificationStatus] || 'secondary'}`}>
                        {doc.verificationStatus}
                      </span>
                    </td>
                    {canDelete && (
                      <td>
                        <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(doc.docId)}>
                          Delete
                        </button>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          )}

          {/* Upload Form */}
          {canUpload && (
            <form onSubmit={handleUpload} className="mt-4" style={{ borderTop: '1px solid var(--border)', paddingTop: 20 }}>
              <h6 style={{ fontWeight: 600, marginBottom: 12 }}>Upload Document</h6>
              {uploadErr && <div className="alert alert-danger py-2">{uploadErr}</div>}
              {uploadOk && <div className="alert alert-success py-2">{uploadOk}</div>}
              <div className="form-row align-items-end">
                <div className="col-md-3">
                  <label className="form-label" style={{ fontWeight: 600, fontSize: 13 }}>Document Type</label>
                  <select className="form-control" value={docType} onChange={e => setDocType(e.target.value)}>
                    {DOC_TYPES.map(t => <option key={t}>{t}</option>)}
                  </select>
                </div>
                <div className="col-md-5">
                  <label className="form-label" style={{ fontWeight: 600, fontSize: 13 }}>File</label>
                  <input
                    key={fileInputKey}
                    type="file"
                    accept=".pdf,.jpg,.jpeg,.png"
                    className="form-control-file"
                    style={{ paddingTop: 6 }}
                    onChange={e => setSelectedFile(e.target.files?.[0] || null)}
                  />
                </div>
                <div className="col-md-4 mt-2 mt-md-0">
                  <button className="btn btn-csx w-100" type="submit" disabled={uploading}>
                    {uploading ? 'Uploading…' : 'Upload Document'}
                  </button>
                </div>
              </div>
            </form>
          )}
        </div>
      </div>
    </div>
  );
};

export default ClaimDetailPage;
