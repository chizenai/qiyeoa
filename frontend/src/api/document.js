import request from '@/utils/request'

export function getFolderList(params) {
  return request.get('/document/folder/list', { params })
}

export function createFolder(data) {
  return request.post('/document/folder', data)
}

export function updateFolder(id, data) {
  return request.put(`/document/folder/${id}`, data)
}

export function deleteFolder(id) {
  return request.delete(`/document/folder/${id}`)
}

export function getDocumentList(params) {
  return request.get('/document/list', { params })
}

export function uploadFile(file, extraData = {}) {
  const formData = new FormData()
  formData.append('file', file)
  if (extraData.folderId) formData.append('folderId', extraData.folderId)
  if (extraData.description) formData.append('description', extraData.description)
  if (extraData.tags) formData.append('tags', extraData.tags)
  
  return request.post('/document/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function downloadFile(id) {
  return request.get(`/document/download/${id}`, {
    responseType: 'blob'
  })
}

export function deleteDocument(id) {
  return request.delete(`/document/${id}`)
}

export function updateDocument(id, data) {
  return request.put(`/document/${id}`, data)
}

export function createShare(data) {
  return request.post('/document/share', data)
}

export function getShareList() {
  return request.get('/document/share/list')
}

export function getReceivedShareList() {
  return request.get('/document/share/received')
}

export function cancelShare(id) {
  return request.delete(`/document/share/${id}`)
}
