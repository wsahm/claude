import axios from 'axios'

const ip = `${window.gateway_ip}`; //"${gateway.das.sunsheen.cn}";
// const ip = "";

export const iamLogin = (data) => {
  return axios(ip + "/das-iam/sso/login", {
    method: 'post',
    data: data
  })
}

// 根据token获取信息,异步函数
export const getIamJwtpayload = () => {
  return axios(ip + "/das-iam/external/get-jwtpayload", {
    method: 'get',
    params: {}
  })
}

// 工程列表,异步函数
export const getIamGroupTree = (data) => {
  return axios(`${ip}/das-iam/external/get-group-tree/${data.account}/${data.projectKey}/${data.sourceId}`, {
    method: 'get',
  })
}
