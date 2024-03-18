import axios from "axios";

const $ = window.$;

// 拦截axios请求，验证登录
axios.interceptors.request.use(
  (config) => {
      const headers = config.headers;
      const token = localStorage.getItem("das-access-token") || localStorage.getItem("token");
      if (!headers?.Authorization && token) {
        headers.Authorization = token;
      }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

axios.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    console.log(error)
    if (error && error.response && error.response.status === 400) {
      // 验证token失败，返回登录
      window.location.href = "./#/login";
    }
    return Promise.reject(error);
  }
);

// 拦截ajax请求，验证登录
$.ajaxSetup({
  headers: {
    Authorization: localStorage.getItem("das-access-token") || localStorage.getItem("token")
  },
  //请求携带token必须设置以下参数
  //--------------------------
  crossDomain: true,
  xhrFields: {
    withCredentials: true // 要在这里设置 跨域设置cookie
  },
  //--------------------------
  complete: function (XMLHttpRequest, textStatus) {
	let status = XMLHttpRequest.status;
    if (status === 400 || status === 401) {
      // 验证token失败，返回登录
      window.location.href = "./#/login";
    }
  }
})
