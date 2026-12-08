import request from './request'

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

export const getFavoriteListApi = (params) => {
  return request({
    url: '/favorite/list',
    method: 'GET',
    params
  })
}

export const checkFavoriteApi = (jobId) => {
  return request({
    url: `/favorite/check/${jobId}`,
    method: 'GET'
  })
}

