import request from './request'

export const getJobseekerStatisticsApi = () => {
  return request({
    url: '/statistics/jobseeker',
    method: 'GET'
  })
}

export const getRecruiterStatisticsApi = () => {
  return request({
    url: '/statistics/recruiter',
    method: 'GET'
  })
}

export const getAdminStatisticsApi = () => {
  return request({
    url: '/statistics/admin',
    method: 'GET'
  })
}

export const getApplicationTrendApi = (params) => {
  return request({
    url: '/statistics/trend',
    method: 'GET',
    params
  })
}

export const getHotJobsStatisticsApi = (params) => {
  return request({
    url: '/statistics/hot-jobs',
    method: 'GET',
    params
  })
}

export const getHotCompaniesApi = (params) => {
  return request({
    url: '/statistics/hot-companies',
    method: 'GET',
    params
  })
}

export const getApplicationStatistics = (params) => {
  return request({
    url: '/statistics/applications',
    method: 'GET',
    params
  })
}

