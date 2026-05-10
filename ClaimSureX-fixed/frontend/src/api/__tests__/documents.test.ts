import {
  getDocumentsByClaimId, deleteDocument,
} from '../documents';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeDoc = {
  documentId: 1, claimId: 5, documentType: 'POLICE_REPORT',
  fileName: 'report.pdf', uploadDate: '2026-03-10',
};

describe('documents API', () => {
  beforeEach(() => jest.clearAllMocks());

  it('getDocumentsByClaimId — GETs documents for a claim', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeDoc] });
    const result = await getDocumentsByClaimId(5);
    expect(mockApi.get).toHaveBeenCalledWith('/api/fnol/documents/5');
    expect(result).toHaveLength(1);
  });

  it('getDocumentsByClaimId — returns empty array when none', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [] });
    const result = await getDocumentsByClaimId(99);
    expect(result).toHaveLength(0);
  });

  it('deleteDocument — DELETEs by docId', async () => {
    mockApi.delete.mockResolvedValueOnce({ data: undefined });
    await expect(deleteDocument(1)).resolves.toBeUndefined();
    expect(mockApi.delete).toHaveBeenCalledWith('/api/fnol/documents/1');
  });

  it('propagates errors on getDocumentsByClaimId', async () => {
    mockApi.get.mockRejectedValueOnce({ response: { status: 404 } });
    await expect(getDocumentsByClaimId(999)).rejects.toMatchObject({ response: { status: 404 } });
  });

  it('propagates errors on deleteDocument', async () => {
    mockApi.delete.mockRejectedValueOnce({ response: { status: 403 } });
    await expect(deleteDocument(999)).rejects.toMatchObject({ response: { status: 403 } });
  });
});
