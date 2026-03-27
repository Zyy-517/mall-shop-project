import request from '@/utils/request'
export function fetchList(pid,params) {
  return request({
    url:'/shop-product/sku/list/'+pid,
    method:'get',
    params:params
  })
}

export function update(pid,data) {
  return request({
    url:'/shop-product/sku/update/'+pid,
    method:'post',
    data:data
  })
}
