import axios from 'axios'

// 是否启用本地模拟后端（纯前端 + localStorage，无需服务器）
// 由 Vite 环境变量 VITE_USE_LOCAL 控制，生产构建默认开启
const USE_LOCAL = import.meta.env.VITE_USE_LOCAL === 'true'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  },
  transformResponse: [function (data) {
    // 后端返回的日期字符串（yyyy-MM-dd / yyyy-MM-dd HH:mm）保持为字符串，
    // 避免前端被解析成 Date 对象后又被序列化回错误格式
    try {
      return JSON.parse(data, function (key, value) {
        if (typeof value === 'string') {
          const dateRegex = /^\d{4}-\d{2}-\d{2}$/
          if (dateRegex.test(value)) {
            return value
          }
          const dateTimeRegex = /^\d{4}-\d{2}-\d{2} \d{2}:\d{2}$/
          if (dateTimeRegex.test(value)) {
            return value
          }
        }
        return value
      })
    } catch (e) {
      return data
    }
  }]
})

// 本地模式下，用自定义 adapter 拦截所有请求，转发到本地模拟后端
if (USE_LOCAL) {
  request.defaults.adapter = async (config) => {
    const local = await import('../local/server')
    // axios 会把对象类型的 data 序列化成 JSON 字符串再交给 adapter，这里还原回来
    let data = config.data
    if (typeof data === 'string') {
      try {
        data = JSON.parse(data)
      } catch (e) {
        // 保持原字符串
      }
    }
    let path = config.url || ''
    // 去掉 baseURL 前缀，统一以 /entity/action 形式交给本地路由
    if (path.startsWith('/api')) path = path.slice(4)

    let result
    try {
      result = await local.localRequest(config.method, path, {
        params: config.params,
        data
      })
    } catch (e) {
      // 失败：包装成统一的 { code, msg } 结构，交给响应拦截器按业务错误处理
      const msg = (e && e.message) ? e.message : '请求失败'
      return {
        data: { code: 500, msg, data: null },
        status: 200,
        statusText: 'OK',
        headers: {},
        config,
        request: {}
      }
    }
    // 成功：包装成 { code:200, msg, data }，与后端契约保持一致
    return {
      data: { code: 200, msg: 'success', data: result },
      status: 200,
      statusText: 'OK',
      headers: {},
      config,
      request: {}
    }
  }
} else {
  // 真实后端模式：开发时用 /api 代理到 Spring Boot，打印请求/响应便于调试
  request.interceptors.request.use(
    config => {
      console.log('发送请求:', config.url, config.params)
      return config
    },
    error => {
      return Promise.reject(error)
    }
  )
}

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    } else {
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

export default request
