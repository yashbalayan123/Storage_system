import api from './axios';

export const listFiles = (folderId) =>
  api.get('/api/files', { params: folderId ? { folderId } : {} });

export const uploadFile = (file, folderId, onProgress) => {
  const form = new FormData();
  form.append('file', file);
  if (folderId) form.append('folderId', folderId);
  return api.post('/api/files/upload', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: (e) => onProgress && onProgress(Math.round((e.loaded * 100) / e.total)),
  });
};

export const getDownloadUrl = (id) => api.get(`/api/files/${id}/download-url`);
export const getPreviewUrl  = (id) => api.get(`/api/files/${id}/preview-url`);
export const deleteFile     = (id) => api.delete(`/api/files/${id}`);
export const renameFile     = (id, name) => api.patch(`/api/files/${id}/rename`, { name });
export const shareFile      = (id) => api.post(`/api/files/${id}/share`);
export const getStorageStats = () => api.get('/api/storage/stats');
