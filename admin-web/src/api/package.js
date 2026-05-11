import request from './request'

export const getPackages = (params) => request.get('/packages', { params })
export const getPackage = (id) => request.get(`/packages/${id}`)
export const createPackage = (data) => request.post('/packages', data)
export const updatePackage = (id, data) => request.put(`/packages/${id}`, data)
export const deletePackage = (id) => request.delete(`/packages/${id}`)
