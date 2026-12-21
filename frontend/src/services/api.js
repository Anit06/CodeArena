import axios from 'axios'

const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api', timeout: 5000 })
let accessToken = null

export function setAccessToken(token) {
  accessToken = token
}

api.interceptors.request.use((config) => {
  if (accessToken) config.headers.Authorization = `Bearer ${accessToken}`
  return config
})

export async function getHealth() {
  const response = await api.get('/health')
  return response.data
}

export async function registerAccount(payload) {
  const response = await api.post('/auth/register', payload)
  return response.data
}

export async function loginAccount(payload) {
  const response = await api.post('/auth/login', payload)
  return response.data
}

export async function getCurrentUser() {
  const response = await api.get('/auth/me')
  return response.data
}

export async function listProblems({ page = 0, size = 10, difficulty = '', search = '' } = {}) {
  const response = await api.get('/problems', { params: { page, size, difficulty: difficulty || undefined, search: search || undefined } })
  return response.data
}

export async function getProblem(id) {
  const response = await api.get(`/problems/${id}`)
  return response.data
}

export async function createProblem(payload) {
  const response = await api.post('/problems', payload)
  return response.data
}

export async function updateProblem(id, payload) {
  const response = await api.put(`/problems/${id}`, payload)
  return response.data
}

export async function deleteProblem(id) {
  await api.delete(`/problems/${id}`)
}

export async function submitSolution(payload) {
  const response = await api.post('/submissions', payload)
  return response.data
}

export async function getSubmission(id) {
  const response = await api.get(`/submissions/${id}`)
  return response.data
}

export async function getSubmissionResult(id) {
  const response = await api.get(`/submissions/${id}/result`)
  return response.data
}

export async function getMySubmissions() {
  const response = await api.get('/submissions/my')
  return response.data
}

export async function getProblemSubmissions(problemId) {
  const response = await api.get(`/submissions/problem/${problemId}`)
  return response.data
}

export async function listContests({ status = '', search = '', sort = 'START_TIME' } = {}) {
  const response = await api.get('/contests', { params: { status: status || undefined, search: search || undefined, sort } })
  return response.data
}

export async function getContest(id) {
  const response = await api.get(`/contests/${id}`)
  return response.data
}

export async function getContestParticipants(id) {
  const response = await api.get(`/contests/${id}/participants`)
  return response.data
}

export async function registerForContest(id) {
  const response = await api.post(`/contests/${id}/register`)
  return response.data
}

export async function getMyContests() {
  const response = await api.get('/contests/my')
  return response.data
}

export async function createContest(payload) {
  const response = await api.post('/contests', payload)
  return response.data
}

export async function updateContest(id, payload) {
  const response = await api.put(`/contests/${id}`, payload)
  return response.data
}

export async function deleteContest(id) {
  await api.delete(`/contests/${id}`)
}

export async function addProblemToContest(contestId, problemId) {
  const response = await api.post(`/contests/${contestId}/problems/${problemId}`)
  return response.data
}

export async function removeProblemFromContest(contestId, problemId) {
  const response = await api.delete(`/contests/${contestId}/problems/${problemId}`)
  return response.data
}

export async function getGlobalLeaderboard({ page = 0, size = 10, search = '' } = {}) {
  const response = await api.get('/leaderboard/global', { params: { page, size, search: search || undefined } })
  return response.data
}

export async function getGlobalLeaderboardTop(limit = 10) {
  const response = await api.get('/leaderboard/global/top', { params: { limit } })
  return response.data
}

export async function getContestLeaderboard(contestId, { page = 0, size = 10, search = '' } = {}) {
  const response = await api.get(`/leaderboard/contests/${contestId}`, { params: { page, size, search: search || undefined } })
  return response.data
}

export async function getMyPerformance() {
  const response = await api.get('/leaderboard/me')
  return response.data
}

export async function getUserPerformance(userId) {
  const response = await api.get(`/leaderboard/users/${userId}`)
  return response.data
}

export async function getMyDashboardStats() {
  const response = await api.get('/dashboard/me')
  return response.data
}

export async function getAdminAnalyticsOverview() {
  const response = await api.get('/admin/analytics/overview')
  return response.data
}

export async function getAdminSubmissionAnalytics(days = 30) {
  const response = await api.get('/admin/analytics/submissions', { params: { days } })
  return response.data
}

export async function getAdminProblemAnalytics() {
  const response = await api.get('/admin/analytics/problems')
  return response.data
}

export async function getAdminUserAnalytics() {
  const response = await api.get('/admin/analytics/users')
  return response.data
}

export async function getAdminContestAnalytics() {
  const response = await api.get('/admin/analytics/contests')
  return response.data
}
