import request from './request'

export const getCompanyPageApi = (params) => {
  return request({
    url: '/company/page',
    method: 'GET',
    params
  })
}

export const getCompanyByIdApi = (id) => {
  return request({
    url: `/company/${id}`,
    method: 'GET'
  })
}

export const createCompanyApi = (data) => {
  return request({
    url: '/company',
    method: 'POST',
    data
  })
}

export const updateCompanyApi = (data) => {
  return request({
    url: '/company',
    method: 'PUT',
    data
  })
}

export const deleteCompanyApi = (id) => {
  return request({
    url: `/company/${id}`,
    method: 'DELETE'
  })
}

export const getMyCompanyApi = () => {
  return request({
    url: '/company/my',
    method: 'GET'
  })
}

export const updateCertificationStatusApi = (data) => {
  return request({
    url: '/company/certification',
    method: 'PUT',
    data
  })
}

