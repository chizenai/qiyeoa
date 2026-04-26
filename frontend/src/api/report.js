import request from '@/utils/request'

export function getReportList(params) {
  return request({
    url: '/report/list',
    method: 'get',
    params
  })
}

export function getReportById(id) {
  return request({
    url: `/report/${id}`,
    method: 'get'
  })
}

export function createReport(data) {
  return request({
    url: '/report',
    method: 'post',
    data
  })
}

export function updateReport(data) {
  return request({
    url: '/report',
    method: 'put',
    data
  })
}

export function deleteReport(id) {
  return request({
    url: `/report/${id}`,
    method: 'delete'
  })
}

export function reviewReport(data) {
  return request({
    url: '/report/review',
    method: 'post',
    data
  })
}

export function getStatistics(params) {
  return request({
    url: '/report/statistics',
    method: 'get',
    params
  })
}
