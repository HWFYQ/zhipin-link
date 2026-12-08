import { aiRequest } from './request'

export const optimizeResumeApi = (data) => {
  return aiRequest({
    url: '/resume/ai/optimize',
    method: 'POST',
    data
  })
}

export const generateSelfEvaluationApi = (data) => {
  return aiRequest({
    url: '/resume/ai/self-evaluation',
    method: 'POST',
    data
  })
}

export const analyzeJobMatchApi = (data) => {
  return aiRequest({
    url: '/resume/ai/job-match',
    method: 'POST',
    data
  })
}

