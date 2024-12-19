var gateway_ip = `${gateway.das.sunsheen.cn}`
// 未使用
var service_ip = `${gateway.das.sunsheen.cn}`
var iam_ip = `${iam.das.sunsheen.cn}`
var default_prefix = `${default_prefix}`

// 创建一个新的 XMLHttpRequest 对象
var xhr = new XMLHttpRequest()
let currentHref = window.location.href;
currentHref = currentHref.substring(0, currentHref.indexOf("#")) + "system/info";
xhr.open('GET', currentHref, false)

try {
    // 发送请求
    xhr.send()
    if (xhr.status >= 200 && xhr.status < 300) {
        let ret = xhr.responseText;
        if (ret) {
            if (typeof (ret) === "string") {
                ret = JSON.parse(ret);
            }
            let data = ret.data;
            iam_ip = data?.iamUrl
            gateway_ip = data?.gatewayUrl
            service_ip = data?.serviceUrl
            default_prefix = data?.contextPath
        }
        // 请求成功，处理响应
        console.log('Success:', xhr.responseText)
    } else {
        // 请求失败，处理错误
        console.error('Error:', xhr.statusText)
    }
} catch (error) {
    console.error('Request failed', error)
}

