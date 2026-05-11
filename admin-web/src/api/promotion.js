import request from './request'

export const getPromotions = (params) => request.get('/promotions', { params })
export const getPromotion = (id) => request.get(`/promotions/${id}`)
export const createPromotion = (data) => request.post('/promotions', data)
export const updatePromotion = (id, data) => request.put(`/promotions/${id}`, data)
export const endPromotion = (id) => request.put(`/promotions/${id}/end`)
export const deletePromotion = (id) => request.delete(`/promotions/${id}`)
export const getCoupons = (params) => request.get('/coupons', { params })
export const getCoupon = (id) => request.get(`/coupons/${id}`)
export const createCoupon = (data) => request.post('/coupons', data)
export const updateCoupon = (id, data) => request.put(`/coupons/${id}`, data)
export const deleteCoupon = (id) => request.delete(`/coupons/${id}`)
