import request from '@/utils/request'

export function getApprovalList(params) {
  return request({
    url: '/approval/list',
    method: 'get',
    params
  })
}

export function getPendingList(params) {
  return request({
    url: '/approval/pending',
    method: 'get',
    params
  })
}

export function getHistoryList(params) {
  return request({
    url: '/approval/history',
    method: 'get',
    params
  })
}

export function getApprovalById(id) {
  return request({
    url: `/approval/${id}`,
    method: 'get'
  })
}

export function createApproval(data) {
  return request({
    url: '/approval',
    method: 'post',
    data
  })
}

export function submitApproval(id) {
  return request({
    url: `/approval/submit/${id}`,
    method: 'post'
  })
}

export function approveApproval(data) {
  return request({
    url: '/approval/approve',
    method: 'post',
    data
  })
}

export function rejectApproval(data) {
  return request({
    url: '/approval/reject',
    method: 'post',
    data
  })
}

export function cancelApproval(id) {
  return request({
    url: `/approval/cancel/${id}`,
    method: 'post'
  })
}

export function getApprovalProcess(params) {
  return request({
    url: '/approval/process/list',
    method: 'get',
    params
  })
}

export function getStats() {
  return request({
    url: '/approval/stats',
    method: 'get'
  })
}
