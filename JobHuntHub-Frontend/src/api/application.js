import request from './request'

export const applyJobApi = (data) => {
  return request({
    url: '/application',
    method: 'POST',
    data
  })
}

export const withdrawApplicationApi = (id) => {
  return request({
    url: `/application/${id}`,
    method: 'DELETE'
  })
}

export const getMyApplicationsApi = (params) => {
  return request({
    url: '/application/my',
    method: 'GET',
    params
  })
}

export const getReceivedApplicationsApi = (params) => {
  return request({
    url: '/application/received',
    method: 'GET',
    params
  })
}

export const getAllApplicationsApi = (params) => {
  return request({
    url: '/application/all',
    method: 'GET',
    params
  })
}

export const getApplicationByIdApi = (id) => {
  return request({
    url: `/application/${id}`,
    method: 'GET'
  })
}

export const updateApplicationStatusApi = (data) => {
  return request({
    url: '/application/status',
    method: 'PUT',
    data
  })
}

