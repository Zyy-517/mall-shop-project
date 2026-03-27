import request from '@/utils/request'
export function fetchList(params) {
  return request({
    url:'/shop-product/brand/page',
    method:'get',
    params:params
  })
}
export function createBrand(data) {
  return request({
    url:'/shop-product/brand/save',
    method:'post',
    data:data
  })
}
export function updateShowStatus(data) {
  return request({
    url:'/shop-product/brand/update/showStatus',
    method:'post',
    data:data
  })
}

export function updateFactoryStatus(data) {
  return request({
    url:'/shop-product/brand/update/factoryStatus',
    method:'post',
    data:data
  })
}

export function deleteBrand(id) {
  return request({
    url:'/shop-product/brand/remove/'+id,
    method:'get',
  })
}

export function getBrand(id) {
  return request({
    url:'/shop-product/brand/getInfo/'+id,
    method:'get',
  })
}

export function updateBrand(id,data) {
  return request({
    url:'/shop-product/brand/update/'+id,
    method:'post',
    data:data
  })
}

