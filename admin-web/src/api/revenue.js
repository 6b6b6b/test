import request from './request'

export const getRevenueRecords = (params) => request.get('/revenue/records', { params })
export const createRevenueRecord = (data) => request.post('/revenue/records', data)
export const getDailySummary = (params) => request.get('/revenue/daily-summary', { params })
export const getRevenueStats = () => request.get('/revenue/stats')
