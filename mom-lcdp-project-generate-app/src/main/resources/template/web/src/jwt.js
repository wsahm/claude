const DAS_ACCESS_TOKEN = "das-access-token";
const DAS_ACCESS_REFRESH_TOKEN = "das-access-refresh-token";


export const getIsStandAlone = () => {
    let isStandAlone = true;
    let standAloneFlag = getQueryString('isStandAlone')
    if (standAloneFlag == false || standAloneFlag === 'false') {
        isStandAlone = false;
    }
    return isStandAlone;
}


export const getQueryString = (name, isLoop) => {
    let reg = new RegExp('(^|&)' + name + '=([^&]*)(&|$)', 'i');
    var r = window.location.search.substr(1).match(reg);
    // false为以前的方式或者不提供该参数
    if (isLoop === false || !isLoop) {
        if (!r) {
            try {
                r = window.top.location.search.substr(1).match(reg);
            } catch (e) {
                if (e.code === 18) {
                    console.log("跨域错误", e);
                }
            }
        }
        if (r != null) {
            return unescape(r[2]);
        }
        return null;
    }

    // 页面处于嵌套时获取顶层窗口值，跨域时会报错，需要将值写在子iframe的url中
    if (!r) {
        try {
            r = window.top.location.search.substr(1).match(reg);
        } catch (e) {
            if (e.code === 18) {
                console.log("跨域错误", e);
                // 顶层获取出现异常，尝试从父级获取，获取到值或发生异常跳出
                let self = window;
                let parent = window.parent;
                while (parent != self) {
                    try {
                        r = parent.location.search.substr(1).match(reg);
                        // r有值就跳出
                        if (r) {
                            break;
                        }
                        self = parent;
                        parent = parent.parent;
                    } catch (e) {
                        // 异常也即刻跳出
                        break;
                    }
                }
            } else {
                console.log(e);
            }
        }

    }
    if (r != null) {
        return unescape(r[2]);
    }
    return null;
}

export const getJwt = () => {
    // 非独立应用（即外部应用通过iframe方式挂载HKDAS），优先从url上获取
    let isStandAlone = getIsStandAlone();
    // debugger
    if (isStandAlone === false) {
        let jwt = getQueryString(DAS_ACCESS_TOKEN, true);
        console.log(jwt)
        if (jwt) {
            setJwt(jwt);
        } else {
            jwt = getLocalCookie(DAS_ACCESS_TOKEN);
        }
        return jwt ? jwt : "";
    }
    // 非首次加载优先从缓存中获取
    let isTwice = sessionStorage.getItem("isTwice");
    if (isTwice) {
        let jwt = getLocalCookie(DAS_ACCESS_TOKEN);
        if (jwt) {
            return jwt;
        }
        jwt = getQueryString(DAS_ACCESS_TOKEN);
        if (jwt) {
            setJwt(jwt);
            return jwt;
        }
        return "";
    }
    // 首次加载时才首先从url中获取
    let jwt = getQueryString(DAS_ACCESS_TOKEN);
    if (jwt) {
        setJwt(jwt);
    } else {
        jwt = getLocalCookie(DAS_ACCESS_TOKEN);
    }
    return jwt ? jwt : "";
}

export const getRefreshJwt = () => {
    let isStandAlone = getIsStandAlone();
    // 非独立应用（即外部应用通过iframe方式挂载HKDAS），优先从url上获取
    if (isStandAlone === false) {
        let jwt = getQueryString(DAS_ACCESS_REFRESH_TOKEN, true);
        if (jwt) {
            setRefreshJwt(jwt);
        } else {
            jwt = getLocalCookie(DAS_ACCESS_REFRESH_TOKEN);
        }
        return jwt ? jwt : "";
    }
    // 非首次加载优先从缓存中获取
    let isTwice = sessionStorage.getItem("isTwice");
    if (isTwice) {
        let jwt = getLocalCookie(DAS_ACCESS_REFRESH_TOKEN);
        if (jwt) {
            return jwt;
        }
        jwt = getQueryString(DAS_ACCESS_REFRESH_TOKEN);
        if (jwt) {
            setRefreshJwt(jwt);
            return jwt;
        }
        return "";
    }
    let jwt = getQueryString(DAS_ACCESS_REFRESH_TOKEN);
    if (jwt) {
        setRefreshJwt(jwt);
    } else {
        jwt = getLocalCookie(DAS_ACCESS_REFRESH_TOKEN);
    }
    return jwt ? jwt : "";
}

/**
         * 设置JWT
         * 
         */
export const setJwt = (jwt) => {
    if (jwt) {
        setLocalCookie(DAS_ACCESS_TOKEN, jwt);
        sessionStorage.setItem("isTwice", true);
    }
}
/**
 * 设置刷新JWT
 * 
 */
export const setRefreshJwt = (jwt) => {
    if (jwt) {
        setLocalCookie(DAS_ACCESS_REFRESH_TOKEN, jwt);
        sessionStorage.setItem("isTwice", true);
    }
}
/**
 * 清除本地的存储的jwt
 * @returns
 */
export const clearJwt = () => {
    clearLocalData(DAS_ACCESS_TOKEN);
    clearLocalData(DAS_ACCESS_REFRESH_TOKEN);
}

export const parseRefreshJwt = () => {
    let token = getRefreshJwt();
    if (token) {
        var regex = new RegExp("-", 'g');
        var _regex = new RegExp("_", 'g');

        return JSON.parse(decodeURIComponent(escape(window.atob(token.split('.')[1].replace(regex, "+").replace(_regex, "/")))));
    }

    return {};
}

export const parseJwt = () => {
    let token = getJwt();
    if (token) {
        var regex = new RegExp("-", 'g');
        var _regex = new RegExp("_", 'g');

        return JSON.parse(decodeURIComponent(escape(window.atob(token.split('.')[1].replace(regex, "+").replace(_regex, "/")))));
    }

    return {};
}

/**
 * 解析给定token
 * @param {token参数} token 
 * @returns 
 */
export const parse = (token) => {
    if (token) {
        var regex = new RegExp("-", 'g');
        var _regex = new RegExp("_", 'g');

        return JSON.parse(decodeURIComponent(escape(window.atob(token.split('.')[1].replace(regex, "+").replace(_regex, "/")))));
    }

    return {};
}

/*本地数据存储 t:cookie有效时间，单位s; domain:cookie存储所属的domain域*/
export const setLocalCookie = (k, v, t, domain) => {
    //如果当前浏览器不支持localStorage将存储在cookie中
    typeof window.localStorage !== "undefined" ? localStorage.setItem(k, v) :
        (function () {
            t = t || 365 * 12 * 60 * 60;
            domain = domain ? domain : ".sunsheen.cn";
            document.cookie = k + "=" + v + ";max-age=" + t + ";domain=" + domain + ";path=/";
        })()
}
/*获取本地存储数据*/
export const getLocalCookie = (k) => {
    k = k || "localDataTemp";
    return typeof window.localStorage !== "undefined" ? localStorage.getItem(k) :
        (function () {
            var all = document.cookie.split(";");
            var cookieData = {};
            for (var i = 0, l = all.length; i < l; i++) {
                var p = all[i].indexOf("=");
                var dataName = all[i].substring(0, p).replace(/^[\s\uFEFF\xA0]+|[\s\uFEFF\xA0]+$/g, "");
                cookieData[dataName] = all[i].substring(p + 1);
            }
            return cookieData[k]
        })();
}
/*删除本地存储数据*/
export const clearLocalData = (k) => {
    k = k || "localDataTemp";
    typeof window.localStorage !== "undefined" ? localStorage.removeItem(k) :
        (function () {
            document.cookie = k + "=temp" + ";max-age=0";
        })()
}