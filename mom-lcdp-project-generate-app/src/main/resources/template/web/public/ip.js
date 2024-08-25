var gateway_ip = `${gateway.das.sunsheen.cn}`
var service_ip = `${gateway.das.sunsheen.cn}`
var iam_ip = `${gateway.das.sunsheen.cn}`
var default_prefix = `stinprline1`


// 创建一个新的 XMLHttpRequest 对象
var xhr = new XMLHttpRequest()

xhr.open('GET', 'system/info', false)

try {
    // 发送请求
    xhr.send()
    if (xhr.status >= 200 && xhr.status < 300) {
        if (xhr.data) {
            iam_ip = xhr.data.iamUrl
            gateway_ip = xhr.data.gatewayUrl
            service_ip = xhr.data.serviceUrl
            default_prefix = xhr.data.contextPath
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