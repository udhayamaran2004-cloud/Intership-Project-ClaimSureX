import {
  getAllAdjusterTasks, getAdjusterTaskById,
  createAdjusterTask, updateAdjusterTask, deleteAdjusterTask,
} from '../adjusterTasks';
import api from '../axiosConfig';

jest.mock('../axiosConfig');
const mockApi = api as jest.Mocked<typeof api>;

const fakeTask = {
  taskId: 1, claimId: 5, adjusterName: 'John Doe',
  taskDescription: 'Inspect vehicle', dueDate: '2026-05-01',
  status: 'PENDING' as any,
};

describe('adjusterTasks API', () => {
  beforeEach(() => jest.clearAllMocks());

  it('getAllAdjusterTasks — returns array', async () => {
    mockApi.get.mockResolvedValueOnce({ data: [fakeTask] });
    const result = await getAllAdjusterTasks();
    expect(mockApi.get).toHaveBeenCalledWith('/api/adjuster-tasks');
    expect(result).toHaveLength(1);
  });

  it('getAdjusterTaskById — GETs by id', async () => {
    mockApi.get.mockResolvedValueOnce({ data: fakeTask });
    const result = await getAdjusterTaskById(1);
    expect(mockApi.get).toHaveBeenCalledWith('/api/adjuster-tasks/1');
    expect(result.taskId).toBe(1);
  });

  it('createAdjusterTask — POSTs payload', async () => {
    mockApi.post.mockResolvedValueOnce({ data: fakeTask });
    const result = await createAdjusterTask({ claimId: 5, adjusterName: 'John', taskDescription: 'Inspect', dueDate: '2026-05-01', status: 'PENDING' as any });
    expect(mockApi.post).toHaveBeenCalledWith('/api/adjuster-tasks', expect.any(Object));
    expect(result.taskId).toBe(1);
  });

  it('updateAdjusterTask — PUTs partial update', async () => {
    const updated = { ...fakeTask, status: 'COMPLETED' as any };
    mockApi.put.mockResolvedValueOnce({ data: updated });
    const result = await updateAdjusterTask(1, { status: 'COMPLETED' as any });
    expect(mockApi.put).toHaveBeenCalledWith('/api/adjuster-tasks/1', { status: 'COMPLETED' });
    expect(result.status).toBe('COMPLETED');
  });

  it('deleteAdjusterTask — DELETEs by id', async () => {
    mockApi.delete.mockResolvedValueOnce({ data: undefined });
    await expect(deleteAdjusterTask(1)).resolves.toBeUndefined();
    expect(mockApi.delete).toHaveBeenCalledWith('/api/adjuster-tasks/1');
  });

  it('propagates errors', async () => {
    mockApi.get.mockRejectedValueOnce({ response: { status: 404 } });
    await expect(getAllAdjusterTasks()).rejects.toMatchObject({ response: { status: 404 } });
  });
});
