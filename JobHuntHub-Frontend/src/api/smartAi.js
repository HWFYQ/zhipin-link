import { aiRequest } from './request'

export const recommendJobs = (limit = 5) => {
    return aiRequest.get('/smart-ai/recommend-jobs', { params: { limit } })
}

export const recommendCandidates = (jobId, limit = 5) => {
    return aiRequest.get(`/smart-ai/recommend-candidates/${jobId}`, { params: { limit } })
}

export const intelligentSearch = (query) => {
    return aiRequest.get('/smart-ai/intelligent-search', { params: { query } })
}

export const analyzeJobMatch = (resumeId, jobId) => {
    return aiRequest.get('/smart-ai/analyze-match', { params: { resumeId, jobId } })
}

export const generateInterviewQuestions = (jobId) => {
    return aiRequest.get(`/smart-ai/interview-questions/${jobId}`)
}

export const optimizeJobDescription = (jobId) => {
    return aiRequest.post(`/smart-ai/optimize-jd/${jobId}`)
}

export const analyzeSalaryRange = (jobTitle, location) => {
    return aiRequest.get('/smart-ai/analyze-salary', { params: { jobTitle, location } })
}

export const analyzeSalaryRangeApi = analyzeSalaryRange

export const analyzeCompetitiveness = (resumeId) => {
    return aiRequest.get(`/smart-ai/analyze-competitiveness/${resumeId}`)
}

export const analyzeCompetitivenessApi = analyzeCompetitiveness
export const recommendJobsApi = recommendJobs
export const recommendCandidatesApi = recommendCandidates
export const intelligentSearchApi = intelligentSearch
export const analyzeJobMatchApi = analyzeJobMatch
export const generateInterviewQuestionsApi = generateInterviewQuestions
export const optimizeJobDescriptionApi = optimizeJobDescription
