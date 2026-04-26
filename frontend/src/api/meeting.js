import request from '@/utils/request'

export function getRoomList(params) {
  return request({
    url: '/meeting/room/list',
    method: 'get',
    params
  })
}

export function getRoomById(id) {
  return request({
    url: `/meeting/room/${id}`,
    method: 'get'
  })
}

export function createRoom(data) {
  return request({
    url: '/meeting/room',
    method: 'post',
    data
  })
}

export function updateRoom(data) {
  return request({
    url: '/meeting/room',
    method: 'put',
    data
  })
}

export function deleteRoom(id) {
  return request({
    url: `/meeting/room/${id}`,
    method: 'delete'
  })
}

export function getReservationList(params) {
  return request({
    url: '/meeting/reservation/list',
    method: 'get',
    params
  })
}

export function getMyReservation(params) {
  return request({
    url: '/meeting/reservation/my',
    method: 'get',
    params
  })
}

export function getReservationById(id) {
  return request({
    url: `/meeting/reservation/${id}`,
    method: 'get'
  })
}

export function createReservation(data) {
  return request({
    url: '/meeting/reservation',
    method: 'post',
    data
  })
}

export function cancelReservation(id) {
  return request({
    url: `/meeting/reservation/cancel/${id}`,
    method: 'post'
  })
}

export function approveReservation(data) {
  return request({
    url: '/meeting/reservation/approve',
    method: 'post',
    data
  })
}

export function getRoomSchedule(roomId, date) {
  return request({
    url: `/meeting/room/schedule/${roomId}`,
    method: 'get',
    params: { date }
  })
}

export function getStatistics(params) {
  return request({
    url: '/meeting/statistics',
    method: 'get',
    params
  })
}
