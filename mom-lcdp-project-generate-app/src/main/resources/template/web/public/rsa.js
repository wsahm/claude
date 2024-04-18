const ip = `${window.gateway_ip}`; //"http://gateway.das.sunsheen.cn";


let getPublicKey = function () {
    // 获取公钥
    var publicKey = sessionStorage.getItem("public_key");
    if (!publicKey) {
        //获取公钥
        $.ajax({
            url: ip + '/das-iam/system/public-key',
            type: "GET",
            async: false,
            success: function (res) {
                publicKey = res.data;
                sessionStorage.setItem('public_key', publicKey);
            },
            error: function (error1, error2, error3) {
                console.log();
            }
        });
    }
    // 加密
    return publicKey;
}
let RSAEncrypt = function (data) {
    var encrypt = new JSEncrypt();
    encrypt.setPublicKey(getPublicKey());
    return encrypt.encrypt(data);
}

