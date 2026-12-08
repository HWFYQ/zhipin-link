import request from './request'

export const getResumeListApi = () => {
  return request({
    url: '/resume/list',
    method: 'GET'
  })
}

export const getMyResumesApi = getResumeListApi

export const getResumeByIdApi = (id) => {
  return request({
    url: `/resume/${id}`,
    method: 'GET'
  })
}

export const viewResumeByIdApi = (id) => {
  return request({
    url: `/resume/view/${id}`,
    method: 'GET'
  })
}

export const createResumeApi = (data) => {
  return request({
    url: '/resume',
    method: 'POST',
    data
  })
}

export const updateResumeApi = (data) => {
  return request({
    url: '/resume',
    method: 'PUT',
    data
  })
}

export const deleteResumeApi = (id) => {
  return request({
    url: `/resume/${id}`,
    method: 'DELETE'
  })
}

export const setDefaultResumeApi = (id) => {
  return request({
    url: `/resume/default/${id}`,
    method: 'PUT'
  })
}

export const getDefaultResumeApi = () => {
  return request({
    url: '/resume/default',
    method: 'GET'
  })
}

