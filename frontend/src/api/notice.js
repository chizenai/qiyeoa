import request from '@/utils/request'

export function getNoticeList(params) {
  return request({
    url: '/notice/list',
    method: 'get',
    params
  })
}

export function getNoticeById(id) {
  return request({
    url: `/notice/${id}`,
    method: 'get'
  })
}

export function createNotice(data) {
  return request({
    url: '/notice',
    method: 'post',
    data
  })
}

export function updateNotice(data) {
  return request({
    url: '/notice',
    method: 'put',
    data
  })
}

export function deleteNotice(id) {
  return request({
    url: `/notice/${id}`,
    method: 'delete'
  })
}

export function publishNotice(id) {
  return request({
    url: `/notice/publish/${id}`,
    method: 'post'
  })
}

export function getMessageList(params) {
  return request({
    url: '/message/list',
    method: 'get',
    params
  })
}

export function getUnreadCount() {
  return request({
    url: '/message/unread-count',
    method: 'get'
  })
}

export function markAsRead(id) {
  return request({
    url: `/message/read/${id}`,
    method: 'post'
  })
}

export function markAllAsRead() {
  return request({
    url: '/message/read-all',
    method: 'post'
  })
}
