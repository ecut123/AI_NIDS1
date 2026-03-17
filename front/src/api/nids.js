import request from './request'

export const loginApi = (data) => request.post('/auth/login', data)
export const getDashboardApi = () => request.get('/dashboard/summary')
export const detectApi = (data) => request.post('/detect/run', data)
export const realtimeDetectApi = (data) => request.post('/detect/realtime/run', data)
export const startRealtimeTaskApi = (data) => request.post('/detect/realtime/start', data)
export const stopRealtimeTaskApi = (streamId) => request.post('/detect/realtime/stop', null, { params: { streamId } })
export const getRealtimeStatusApi = (streamId) => request.get('/detect/realtime/status', { params: { streamId } })
export const getRecordsApi = (params) => request.get('/detect/records', { params })
export const getAlertsApi = () => request.get('/alerts/list')
export const getBlacklistApi = () => request.get('/blacklist/list')
export const addBlacklistApi = (data) => request.post('/blacklist/add', data)
export const deleteBlacklistApi = (id) => request.delete(`/blacklist/${id}`)
export const aiHealthApi = () => request.get('/detect/health')
export const uploadBatchApi = (formData) => request.post('/batch/upload', formData, {
  headers: { 'Content-Type': 'multipart/form-data' }
})
