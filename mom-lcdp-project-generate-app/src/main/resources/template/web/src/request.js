import axios from "axios";
import { setJwt, setRefreshJwt, parseJwt, parseRefreshJwt, getJwt, getRefreshJwt, clearJwt } from './jwt'

const $ = window.$;
const getTokenUrl = `${window.gateway_ip}` + "${gateway.das.sunsheen.cn}/das-iam/sso/token";
const DAS_ACCESS_TOKEN = "das-access-token";
const DAS_ACCESS_REFRESH_TOKEN = "das-access-refresh-token";

// 拦截axios请求，验证登录
axios.interceptors.request.use(
	(config) => {
		if (config.headers['allow'] === "allow") {
			return config;
		}
		console.log("来了")
		let data = parseJwt();
		let refreshData = parseRefreshJwt();
		if (data == {} || refreshData == {}) {
			return config;
		}
		let value = validate(data, refreshData);
		if (value > 0 & value < 4) {
			// 从接口获取token
			let entity = getToken(data);
			entity.then(res => {
				// hkdas接口
				if (res?.data?.status) {
					setJwt(res.data.data.token);
					setRefreshJwt(res.data.data.refreshToken);
				} else {
					console.log("获取token发生错误:" + res.data.msg)
				}
			}).catch(error => {
				console.log("获取token发生错误:" + error)
			})
		}
		let token = getJwt();
		let refreshToken = getRefreshJwt();
		// 增加请求头
		config.headers['das-access-token'] = token;
		config.headers['das-access-refresh-token'] = refreshToken;
		if (!config.headers?.Authorization && token) {
			config.headers.Authorization = token;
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
		if (error && error?.response?.status === 400 || error?.response?.status === 401) {
			// 验证token失败，返回登录
			window.location.href = "./#/login";
		}
		return Promise.reject(error);
	}
);

// 拦截ajax请求，验证登录
$.ajaxSetup({
	headers: {
		"das-access-token": getJwt(),
		"das-access-refresh-token": getRefreshJwt(),
		Authorization: localStorage.getItem("das-access-token") || localStorage.getItem("token")
	},
	//请求携带token必须设置以下参数
	//--------------------------
	crossDomain: true,
	xhrFields: {
		withCredentials: true // 要在这里设置 跨域设置cookie
	},
	//--------------------------
	complete: function(XMLHttpRequest, textStatus) {
		let status = XMLHttpRequest.status;
		if (status === 400 || status === 401) {
			clearJwt();
			// 验证token失败，返回登录
			window.location.href = "./#/login";
			return ;
		}
		let jwt = XMLHttpRequest.getResponseHeader(DAS_ACCESS_TOKEN);
		setJwt(jwt);
		let refreshJwt = XMLHttpRequest.getResponseHeader(DAS_ACCESS_REFRESH_TOKEN);
		setRefreshJwt(refreshJwt);
	},
	statusCode: {
		400: function(data) {
			window.location.href = "./#/login";
		},
		401: function(data) {
			window.location.href = "./#/login";
		},
		404: function() {
			alert('数据获取/输入失败，没有此服务。404');
		},
		504: function() {
			alert('数据获取/输入失败，服务器没有响应。504');
		},
		500: function() {
			alert('服务器有误。500');
		}
	}
})

/**
 * 0代表直接通过，1代表token剩余时间只有一分钟，2代表refresh通过，3代表refresh剩下于一半，4代表全部过期
 * @param {*} token 
 * @param {*} refreshToken 
 * @returns 
 */
const validate = (token, refreshToken) => {
	let exp = token.exp;
	let now = new Date().getTime();

	if (exp > now) {
		let sub = exp - now;
		if (sub > 60 * 1000) {
			return 0;
		} else {
			return 1;
		}
	}
	exp = refreshToken.exp;
	if (exp < now) {
		return 4;
	}
	if (exp - now > exp / 2) {
		return 2;
	}
	return 3;
}

const getToken = async (data) => {
	let res = await axios.get(getTokenUrl, {
		headers: {
			'allow': 'allow'
		},
		params: {
			account: data.account,
			sourceId: data.sourceId
		}
	});
	return res;
}
