import axiosInstance from './axiosConfig';
import { DocumentResponse } from '../types';

export const uploadDocument = (
  claimId: number,
  documentType: string,
  file: File
): Promise<DocumentResponse> => {
  const form = new FormData();
  form.append('file', file);
  form.append('claimId', String(claimId));
  form.append('documentType', documentType);
  // Do NOT set Content-Type manually — axios will auto-set multipart/form-data
  // with the correct boundary when given a FormData object.
  return axiosInstance
    .post<DocumentResponse>('/api/fnol/documents/upload', form)
    .then(r => r.data);
};

export const getDocumentsByClaimId = (claimId: number): Promise<DocumentResponse[]> =>
  axiosInstance.get<DocumentResponse[]>(`/api/fnol/documents/${claimId}`).then(r => r.data);

export const deleteDocument = (docId: number): Promise<void> =>
  axiosInstance.delete(`/api/fnol/documents/${docId}`).then(() => {});

export const downloadDocument = async (docId: number, fileName: string): Promise<void> => {
  const response = await axiosInstance.get(`/api/fnol/documents/download/${docId}`, {
    responseType: 'blob',
  });
  const url = window.URL.createObjectURL(new Blob([response.data]));
  const link = document.createElement('a');
  link.href = url;
  link.setAttribute('download', fileName || `document-${docId}`);
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
};
