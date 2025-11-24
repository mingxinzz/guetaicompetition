import axios from 'axios';

// 创建 axios 实例
const service = axios.create({
  baseURL: '/api', // 替换为你的后端 API 地址
  timeout: 50000, // 请求超时时间
});

// 请求拦截器：在发送请求前统一添加 token
service.interceptors.request.use(
  (config) => {
    // 从本地存储（如 localStorage）获取 token
    const token = localStorage.getItem('token'); // 或 sessionStorage

    // 如果 token 存在，添加到请求头
    if (token) {
      // config.headers.Authorization = `Bearer ${token}`; // Bearer 方案（JWT 常用）
      // 或直接传递 token：
      config.headers['token'] = token;
    }

    return config;
  },
  (error) => {
    // 对请求错误做些什么
    return Promise.reject(error);
  }
);

// 响应拦截器：统一处理错误（如 token 过期）
service.interceptors.response.use(
  (response) => {
    // 对响应数据做点什么
    return response.data; // 直接返回后端响应的数据部分
  },
  (error) => {
    // 对响应错误做点什么（如 token 过期跳转到登录页）
    if (error.response.status === 401) {
      localStorage.removeItem('token'); // 清除无效 token
      // window.location.href = '/login'; // 跳转到登录页
    }
    return Promise.reject(error);
  }
);

export default service;