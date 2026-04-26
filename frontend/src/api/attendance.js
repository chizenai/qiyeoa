import request from '@/utils/request'

export function punch(data) {
  return request({
    url: '/attendance/punch',
    method: 'post',
    data
  })
}

export function getTodayStatus() {
  return request({
    url: '/attendance/today-status',
    method: 'get'
  })
}

export function getMyRecord(params) {
  return request({
    url: '/attendance/my-record',
    method: 'get',
    params
  })
}

export function getStatistics(params) {
  return request({
    url: '/attendance/statistics',
    method: 'get',
    params
  })
}

export function exportReport(params) {
  return request({
    url: '/attendance/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
