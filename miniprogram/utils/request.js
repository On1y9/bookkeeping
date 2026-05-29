// 自动检测：开发工具用 localhost，真机用局域网 IP
const platform = uni.getSystemInfoSync().platform
const BASE_URL = platform === 'devtools'
  ? 'http://localhost:8080'
  : 'http://10.230.22.96:8080'  // 改成你的局域网 IP

export function request(options) {
  const token = uni.getStorageSync('token')
  const headers = {
    'Authorization': token ? 'Bearer ' + token : ''
  }

  // 只有带 data 的写请求才设 JSON Content-Type
  const method = options.method || 'GET'
  const isWrite = method === 'POST' || method === 'PUT'
  let body = options.data

  if (isWrite && body) {
    headers['Content-Type'] = 'application/json'
    body = JSON.stringify(body) // uni.request 需要手动序列化
  }

  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + options.url,
      method: method,
      data: body,
      header: headers,
      success: (res) => resolve(res.data),
      fail: (err) => reject(err)
    })
  })
}
