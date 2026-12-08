import request from './request'

export const createInterviewApi = (data) => {
  return request({
    url: '/interview',
    method: 'POST',
    data
  })
}

export const updateInterviewApi = (data) => {
  return request({
    url: '/interview',
    method: 'PUT',
    data
  })
}

export const confirmInterviewApi = (id) => {
  return request({
    url: `/interview/confirm/${id}`,
    method: 'PUT'
  })
}

export const cancelInterviewApi = (data) => {
  return request({
    url: '/interview/cancel',
    method: 'PUT',
    data
  })
}

export const getJobseekerInterviewsApi = (params) => {
  return request({
    url: '/interview/jobseeker',
    method: 'GET',
    params
  })
}

export const getRecruiterInterviewsApi = (params) => {
  return request({
    url: '/interview/recruiter',
    method: 'GET',
    params
  })
}

export const getAllInterviewsApi = (params) => {
  return request({
    url: '/interview/all',
    method: 'GET',
    params
  })
}

export const getInterviewByIdApi = (id) => {
  return request({
    url: `/interview/${id}`,
    method: 'GET'
  })
}

export const updateInterviewStatusApi = (data) => {
  return request({
    url: '/interview/status',
    method: 'PUT',
    data
  })
}

