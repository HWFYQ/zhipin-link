import request from './request'

export const getJobPageApi = (params) => {
  return request({
    url: '/job/page',
    method: 'GET',
    params
  })
}

export const getMyJobPageApi = (params) => {
  return request({
    url: '/job/my',
    method: 'GET',
    params
  })
}

export const getJobByIdApi = (id) => {
  return request({
    url: `/job/${id}`,
    method: 'GET'
  })
}

export const createJobApi = (data) => {
  return request({
    url: '/job',
    method: 'POST',
    data
  })
}

export const updateJobApi = (data) => {
  return request({
    url: '/job',
    method: 'PUT',
    data
  })
}

export const deleteJobApi = (id) => {
  return request({
    url: `/job/${id}`,
    method: 'DELETE'
  })
}

export const updateJobStatusApi = (data) => {
  return request({
    url: '/job/status',
    method: 'PUT',
    data
  })
}

export const getHotJobsApi = (params) => {
  return request({
    url: '/job/hot',
    method: 'GET',
    params
  })
}

export const getJobDetailApi = (id) => {
  return request({
    url: `/job/${id}`,
    method: 'GET'
  })
}

export const addFavoriteApi = (jobId) => {
  return request({
    url: `/favorite/${jobId}`,
    method: 'POST'
  })
}

export const removeFavoriteApi = (jobId) => {
  return request({
    url: `/favorite/${jobId}`,
    method: 'DELETE'
  })
}

export const checkFavoriteApi = (jobId) => {
  return request({
    url: `/favorite/check/${jobId}`,
    method: 'GET'
  })
}

export const applyJobApi = (data) => {
  return request({
    url: '/application',
    method: 'POST',
    data
  })
}

