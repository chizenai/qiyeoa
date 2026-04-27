import request from '@/utils/request'

export function getCategoryList() {
  return request.get('/knowledge/category/list')
}

export function createCategory(data) {
  return request.post('/knowledge/category', data)
}

export function updateCategory(id, data) {
  return request.put(`/knowledge/category/${id}`, data)
}

export function deleteCategory(id) {
  return request.delete(`/knowledge/category/${id}`)
}

export function getKnowledgeList(params) {
  return request.get('/knowledge/list', { params })
}

export function getKnowledgeById(id) {
  return request.get(`/knowledge/${id}`)
}

export function createKnowledge(data) {
  return request.post('/knowledge', data)
}

export function updateKnowledge(id, data) {
  return request.put(`/knowledge/${id}`, data)
}

export function deleteKnowledge(id) {
  return request.delete(`/knowledge/${id}`)
}

export function likeKnowledge(id) {
  return request.post(`/knowledge/like/${id}`)
}

export function toggleTop(id) {
  return request.post(`/knowledge/toggle-top/${id}`)
}

export function getFAQList(params) {
  return request.get('/knowledge/faq/list', { params })
}

export function getFAQById(id) {
  return request.get(`/knowledge/faq/${id}`)
}

export function createFAQ(data) {
  return request.post('/knowledge/faq', data)
}

export function updateFAQ(id, data) {
  return request.put(`/knowledge/faq/${id}`, data)
}

export function deleteFAQ(id) {
  return request.delete(`/knowledge/faq/${id}`)
}
