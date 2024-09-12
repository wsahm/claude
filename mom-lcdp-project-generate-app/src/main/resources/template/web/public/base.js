// //Create By JFUI Engine ver 3.0.1 2019-09-18 09:25:20
// import {startWorkflow} from '../../src/services/ip'
const startWorkflow = `http://gateway.das.sunsheen.cn/das-pm/pm`
const getIdTableData = `http://gateway.das.sunsheen.cn/base-service/data/SelectData.Map`
$.ajaxPrefilter((options) => {
    options.headers = {
        'Das-Access-Token': localStorage.getItem('das-access-token'),
        'das-access-token': localStorage.getItem('das-access-token'),
        'das-access-refresh-token': localStorage.getItem('das-access-refresh-token'),
        ...options.headers
    }
});
// 请求的全局监听，添加请求头
(function () {
    const originalOpen = XMLHttpRequest.prototype.open;
    const originalSend = XMLHttpRequest.prototype.send;
    const originalSetRequestHeader = XMLHttpRequest.prototype.setRequestHeader;

    XMLHttpRequest.prototype.open = function (method, url, async, user, password) {
        this._url = url; // 保存请求 URL
        this._headers = {}; // 用于保存请求头
        console.log(url)
        return originalOpen.apply(this, arguments);
    };

    XMLHttpRequest.prototype.setRequestHeader = function (header, value) {
        this._headers[header] = value; // 保存请求头
        return originalSetRequestHeader.apply(this, arguments);
    };

    XMLHttpRequest.prototype.send = function (body) {
        if (!this._headers["das-access-token"] && !this._headers["Das-Access-Token"]) {
            this.setRequestHeader('das-access-token', localStorage.getItem('das-access-token'));
        }
        if (!this._headers["das-access-refresh-token"] && !this._headers["Das-Access-REFRESH-Token"]) {
            this.setRequestHeader('das-access-refresh-token', localStorage.getItem('das-access-refresh-token'));
        }
        return originalSend.apply(this, arguments);
    };
})();
var STRINGUTIL = {
    //     key: 0,
    //     hex: new Array("0","1","2","3","4","5","6","7","8","9","A","B","C","D","E","F","G","H","I","J","K","L","M","N","O","P","Q","R","S","T","U","V","W","X","Y","Z"),
    //     decimaltoAnother: function(B, C) {
    //         B = 1 * B;
    //         s = "";
    //         while (B >= C) {
    //             s += StringUtil.hex[B % C];
    //             B = Math.floor(B / C)
    //         }
    //         return StringUtil.transpose(s += StringUtil.hex[B])
    //     },
    //     transpose: function(C) {
    //         N = C.length;
    //         for (var B = 0, A = ""; B < N; B++) {
    //             A += C.substring(N - B - 1, N - B)
    //         }
    //         return A
    //     },
    //     autoid20: function() {
    //         var B = new Date();
    //         var A = StringUtil.decimaltoAnother(B.getTime() + StringUtil.key++, 36).toLowerCase();
    //         return A
    //     },
    uuid: function (len, radix) {
        var CHARS = '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz'.split('');
        var chars = CHARS, uuid = [], i;
        radix = radix || chars.length;

        if (len) {
            // Compact form
            for (i = 0; i < len; i++) uuid[i] = chars[0 | Math.random() * radix];
        } else {
            // rfc4122, version 4 form
            var r;

            // rfc4122 requires these characters
            uuid[8] = uuid[13] = uuid[18] = uuid[23] = '-';
            uuid[14] = '4';

            // Fill in random data.  At i==19 set the high bits of clock sequence as
            // per rfc4122, sec. 4.1.5
            for (i = 0; i < 36; i++) {
                if (!uuid[i]) {
                    r = 0 | Math.random() * 16;
                    uuid[i] = chars[(i == 19) ? (r & 0x3) | 0x8 : r];
                }
            }
        }

        return uuid.join('');
    },
    convertToJson: function (str) {
        // return eval("(" + str + ")")
        try {
            return JSON.parse(str);
        } catch (error) {
            console.error('解析 JSON 字符串失败：', error);
            return null; // 或者根据具体需求返回适当的值
        }
    },
    //     concat: function(A, B) {
    //         A = A == null || A == undefined ? "" : A;
    //         return A.concat(B)
    //     },
    //     charAt: function(B, A) {
    //         return B.charAt(A)
    //     },
    //     indexOf: function(B, A, C) {
    //         if (typeof (C) == "number") {
    //             return B.indexOf(A, C)
    //         } else {
    //             if (typeof (C) == "string" && !isNaN(parseInt(C))) {
    //                 return B.indexOf(A, parseInt(C))
    //             } else {
    //                 return B.indexOf(A)
    //             }
    //         }
    //     },
    //     lastIndexOf: function(B, A, C) {
    //         if (typeof (C) == "number") {
    //             return B.lastIndexOf(A, C)
    //         } else {
    //             if (typeof (C) == "string" && !isNaN(parseInt(C))) {
    //                 return B.lastIndexOf(A, parseInt(C))
    //             } else {
    //                 return B.lastIndexOf(A)
    //             }
    //         }
    //     },
    //     match: function(B, A, C) {
    //         return B.match(A, C)
    //     },
    //     replace: function(B, A, C) {
    //         if (B) {
    //             return B.replace(A, C)
    //         }
    //         return null
    //     },
    //     search: function(A, B) {
    //         return A.search(B)
    //     },
    //     split: function(A, C, B) {
    //         if (typeof (B) == "number") {
    //             return A.split(C, B)
    //         } else {
    //             if (typeof (B) == "string" && !isNaN(parseInt(B))) {
    //                 return A.split(C, parseInt(B))
    //             } else {
    //                 return A.split(C)
    //             }
    //         }
    //     },
    //     substr: function(A, C, B) {
    //         if (typeof (B) == "number") {
    //             return A.substr(C, B)
    //         } else {
    //             if (typeof (B) == "string" && !isNaN(parseInt(B))) {
    //                 return A.substr(C, parseInt(B))
    //             } else {
    //                 return A.substr(C)
    //             }
    //         }
    //     },
    //     substring: function(A, C, B) {
    //         if (typeof (B) == "number") {
    //             return A.substring(C, B)
    //         } else {
    //             if (typeof (B) == "string" && !isNaN(parseInt(B))) {
    //                 return A.substring(C, parseInt(B))
    //             } else {
    //                 return A.substring(C)
    //             }
    //         }
    //     },
    //     trim: function(A) {
    //         return A.replace(/(^\s*)|(\s*$)/g, "")
    //     },
    //     ltrim: function(A) {
    //         return A.replace(/(^\s*)/g, "")
    //     },
    //     rtrim: function(A) {
    //         return A.replace(/(\s*$)/g, "")
    //     }
};
// 



var _$ = window._$
var BUTTON = {
    setDisabled: (id, isdisabled) => {
        const button = _$(id);
        button.setState({ disabled: isdisabled })
    },
    disable: (id) => {
        const button = _$(id);
        button.disable()
    },
    enable: (id) => {
        const button = _$(id);
        button.enable()
    },
    show: (id) => {
        const button = _$(id);
        button.show()
    },
    hide: (id) => {
        const button = _$(id);
        button.hide()
    },
    setVisible: (id, isVisible) => {
        const button = _$(id);
        button.setState({ hidden: !isVisible })
    },
    isVisible: (id) => {
        const button = _$(id);
        return button.isVisible()
    },
    setText: (id, text) => {
        const button = _$(id);
        button.setState({ text: text })
    },
    getText: (id) => {
        const button = _$(id);
        return button.getText()
    }
}


var TREE = {
    getCheckedNodes: (id) => {
        const tree = _$(id);
        return tree.getCheckedNodes()
    },

    getCurrentNodes: (id) => {
        const tree = _$(id);
        return tree.getCurrentNodes()
    },
    selectedNode(treeid, nodeid) {
        const tree = _$(treeid);
        tree.selectedNode(nodeid)
    },
    getNodeData(treeid, nodeid) {
        const tree = _$(treeid);
        return tree.getNodeData(nodeid)
    },
    reload(id) {
        const tree = _$(id);
        tree.reload()
    }
}

var MODAL = {
    open: (id) => {
        const modal = _$(id);
        modal.setState({ open: true })
    },

    close: (id) => {
        const modal = _$(id);
        modal.setState({ open: false })
    }
}

var TABLE = {
    setData: (id, data) => {
        const table = _$(id);
        table.setState({ data: data })
    }
}


var FORM = {
    addField: (formId, index, field) => {
        const form = _$(formId);
        form.addField(index, field)
    },
    removeField: (formId, inputId) => {
        const form = _$(formId);
        form.removeField(inputId)
    },
    getFormValue: (id, code) => {
        const form = _$(id);
        return form.getFormValue(code)
    },
    getFormValues: ({ id, callBack }) => {
        const form = _$(id);
        form.getFormValues().then(res => {
            callBack(res)
        })
    },
    getFormDataMapping: (id) => {
        const form = _$(id);
        return form.getFormDataMapping()
    },
    setFormValue: (id, name, value) => {
        const form = _$(id);
        form.setFormValue(name, value)
    },
    setFormValues: (id, json) => {
        const form = _$(id);
        form.setFormValues(json)
    },
    reset: (id) => {
        const form = _$(id);
        form.reset()
    },
    getCheckboxText: (id, checkboxName) => {
        const form = _$(id);
        const data = form.getCheckboxText(checkboxName)
        return data
    },
    getCheckboxValue: (id, checkboxName) => {
        const form = _$(id);
        const data = form.getCheckboxValue(checkboxName)
        return data
    },
    getComboText: (id, combold) => {
        const form = _$(id);
        const data = form.getComboText(combold)
        return data
    },
    getRadioText: (id, radioName) => {
        const form = _$(id);
        const data = form.getRadioText(radioName)
        return data
    },
    getRadioValue: (id, radioName) => {
        const form = _$(id);
        const data = form.getRadioValue(radioName)
        return data
    },
    setCheckboxValue: (id, checkboxName, values) => {
        const form = _$(id);
        form.setFormValue(checkboxName, values)
    },
    setRadioValue: (id, radioName, values) => {
        const form = _$(id);
        form.setFormValue(radioName, values)
    },
    setDisabled: (id, values) => {
        const form = _$(id);

        form.setDisabled(values)
    },
    setFieldDisabled: (id, values) => {
        const form = _$(id);
        form.setFieldDisabled(id, values)
    },
    setFieldVisible: (id, values) => {
        const form = _$(id);
        form.setFieldVisible(id, values)
    },
    setData: (id, data) => {
        const form = _$(id);
        form.setData(data)
    },
    reload: (id, url, params) => {
        const form = _$(id);
        form.reload(url, params)
    },
    valid: ({ url, data, success, error }) => {

    }
}

var Slider = {
    setDisabled: (id, boolean) => {
        const Slider = _$(id);
        Slider.setDisabled(boolean)
    },
    setValue: (id, value) => {
        const Slider = _$(id);
        Slider.setValue(value)
    }
}

var Switch = {
    setDisabled: (id, boolean) => {
        const Switch = _$(id);
        Switch.setDisabled(boolean)
    },
    setChecked: (id, value) => {
        const Switch = _$(id);
        Switch.setChecked(value)
    }
}



var MSG = {
    tip: function (A, B) {
        window.message.info(A, B);
    },
    error: function (A, B) {
        window.Modal.error({ content: A, onOk: B });
    },
    error1: function (A) {
        window.message.error(A);
    },
    success: function (A, B) {
        window.Modal.success({ content: A, onOk: B });
    },
    success1: function (A) {
        window.message.success(A);
    },
    loading: function (A, B) {
        window.message.loading(A, B);
    },
    warning: function (A, B) {
        window.Modal.warning({ content: A, onOk: B });
    },
    alert: function (A, B) {
        window.Modal.info({ content: A, onOk: B });
    },

    confirm: function ({ content, success, error }) {
        window.Modal.confirm({
            content: content,
            okText: "确定",
            cancelText: "取消",
            onOk: function (e) {
                if (typeof success == "function") {
                    success.call(this, e)
                }
                return new Promise(function (resolve, reject) {
                    resolve(1)
                })
            },
            onCancel: function (e) {
                if (typeof error == "function"
                ) {
                    error.call(this, e)
                }
                return new Promise(function (resolve, reject) {
                    resolve(1)
                })
            }
        });
    },

}



var HKDAS = {
    getUserInfo: function ({ url, data, success, error }) {
        let ajaxUrl = "http://gateway.das.sunsheen.cn/das-iam/external/get-jwtpayload"
        if (url && url != window.gateway_ip) {
            ajaxUrl = url
        }
        $.ajax({
            url: ajaxUrl,
            type: "GET",
            headers: {
                Authorization: localStorage.getItem("das-access-token")
            },
            data: data,
            success: function (e) {
                if (typeof success == "function") {
                    success.call(this, e)
                }
            },
            error: function (e) {
                if (typeof error == "function") {
                    error.call(this, e)
                }
            }
        });
    },
    getUserInfoByToken: function () {
        let token = localStorage.getItem("das-access-token");
        if (token) {
            var regex = new RegExp("-", 'g');
            var _regex = new RegExp("_", 'g');

            return JSON.parse(decodeURIComponent(escape(window.atob(token.split('.')[1].replace(regex, "+").replace(_regex, "/")))));
        }

        return {};
    },
    ajax: function (data) {
        $.ajax({
            url: data.url,
            type: data.type || "GET",
            async: data.async || true,
            contentType: data.contentType
                || "application/x-www-form-urlencoded" + ";charset=utf-8",
            data: data.data || {},
            timeout: data.timeout || 60000,
            success: data.success,
            error: data.error || function (e, messagge) {
                if (messagge == null) {
                } else if (messagge == "timeout") {
                    alert(data.url + "请求超时")
                } else if (messagge == "error") {
                    alert(e.responseText + "请求错误")
                } else if (messagge == "notmodified") {
                    alert(data.url + "notmodified")
                } else if (messagge == "parsererror") {
                    alert(data.url + "parsererror")
                }
            }
        });
    },
    GET: function ({ url, data, success, error }) {
        var type;
        var data = data || {}
        // 添加参数
        if (((type = typeof data) != "undefined") && (data != null)) {
            if (type == "string") {
                data = JSON.parse(data);
            }
        }

        HKDAS.ajax({
            url: url,
            type: "GET",
            data: data,
            success: function (e) {
                if (typeof success == "function") {
                    success.call(this, e)
                }
            },
            error: function (e) {
                if (typeof error == "function") {
                    error.call(this, e)
                }
            }
        })
    },
    GET1: function ({ url, dataId, data, success, error }) {
        var type;
        var data = data || {}
        // 添加参数
        if (((type = typeof data) != "undefined") && (data != null)) {
            if (type == "string") {
                data = JSON.parse(data);
            }
        }
        data.dataId = dataId
        HKDAS.ajax({
            url: url,
            type: "GET",
            data: data,
            success: function (e) {
                if (typeof success == "function") {
                    success.call(this, e)
                }
            },
            error: function (e) {
                if (typeof error == "function") {
                    error.call(this, e)
                }
            }
        })
    },
    POST: function ({ url, data, success, error }) {
        var type;
        var data = data || {}
        // 添加参数
        // if (((type = typeof data) != "undefined") && (data != null)) {
        //     if (type == "string") {
        //         data = JSON.parse(data);
        //     }
        // }
        HKDAS.ajax({
            url: url,
            type: "POST",
            contentType: "application/json",
            data: data,
            success: function (e) {
                if (typeof success == "function") {
                    success.call(this, e)
                }
            },
            error: function (e) {
                if (typeof error == "function") {
                    error.call(this, e)
                }
            }
        });
    },
    POST1: function ({ url, dataId, data, success, error }) {
        var type;
        var data = data || {}
        // 添加参数
        let postdata = { dataId: dataId, data: data }
        HKDAS.ajax({
            url: url,
            type: "POST",
            contentType: "application/json",
            data: JSON.stringify(postdata),
            success: function (e) {
                if (typeof success == "function") {
                    success.call(this, e)
                }
            },
            error: function (e) {
                if (typeof error == "function") {
                    error.call(this, e)
                }
            }
        });
    }
}

var EDITGRID = {
    getModifiedData: function (gridId, rowIndex, data) {
        const grid = _$(gridId);
        return grid.modifyRow
    },
    addRow: function (gridId, rowIndex, data) {
        const grid = _$(gridId);
        if (rowIndex == 'before') {
            rowIndex = 0
        }
        if (rowIndex == 'after') {
            let data = grid.state.data
            rowIndex = data.length + 1
        }
        if (!data) {
            data = {}
        }
        grid.addRow(rowIndex, data)
    },
    addRowAfter: function (gridId, data) {
        const grid = _$(gridId);
        let dataSource = grid.state.data
        rowIndex = dataSource.length + 1
        if (!data) {
            data = {}
        }
        grid.addRow(rowIndex, data)
    },
    addRowBefore: function (gridId, data) {
        const grid = _$(gridId);
        rowIndex = 0
        if (!data) {
            data = {}
        }
        grid.addRow(rowIndex, data)
    },
    setData: function (gridId, data) {
        const grid = _$(gridId);
        grid.setState({ dataSource: data })
    },
    setCellData: function (gridId, rowIndex, dataIndex, value) {
        const grid = _$(gridId);
        let data = grid.state.data
        try {
            data[rowIndex][dataIndex] = value
        } catch (e) {

        }
        grid.setState({ data: data }, () => {
            grid.props.onafteredit && grid.props.onafteredit()
        })
    },
    setCellDataNoAfterEdit: function (gridId, rowIndex, dataIndex, value) {
        const grid = _$(gridId);
        let data = grid.state.data
        try {
            data[rowIndex][dataIndex] = value
        } catch (e) {

        }
        grid.setState({ data: data })
    },
    removeRow: function (gridId, rowIndex) {
        const grid = _$(gridId);
        if (rowIndex > -1)
            grid.removeRow(rowIndex)
    },
    setRowData: function (gridId, rowIndex, data) {
        const grid = _$(gridId);
        let gridData = grid.state.data
        try {
            gridData[rowIndex] = data
        } catch (e) {

        }
        grid.setState({ data: gridData }, () => {
            grid.props.onafteredit && grid.props.onafteredit()
        })
    },
    setRowDataNoAfterEdit: function (gridId, rowIndex, data) {
        const grid = _$(gridId);
        let gridData = grid.state.data
        try {
            gridData[rowIndex] = data
        } catch (e) {

        }
        grid.setState({ data: gridData })
    },
    removeAll: function (gridId) {
        const grid = _$(gridId);
        grid.setState({ data: [] })
        grid.modifyRow = []
    },
    getModifiedRowData: function (gridId) {
        const grid = _$(gridId);
        return grid.modify
    },
}


var GRID = {
    insertBlankRow: function (gridId, index) {
        const grid = _$(gridId);
        let data = grid.state.data ? [...grid.state.data] : []
        let columns = grid.state.columns
        let item = {}
        columns.forEach(it => {
            item[it.dataIndex] = ""
        })
        if (index == 'LAST') {
            grid.addRow(data.length, item)
        } else {
            grid.addRow(index, item)
        }
    },
    insertRow: function (gridId, data, index) {
        const grid = _$(gridId);
        let dataSource = grid.state.data ? [...grid.state.data] : []
        if (index == 'LAST') {
            grid.addRow(dataSource.length, data)
        } else {
            grid.addRow(index, data)
        }
    },
    reload: function (gridId, url, method, data) {
        const grid = _$(gridId);
        grid.reload(url, data, method)
    },
    selectFirstRow: function (gridId) {
        const grid = _$(gridId);
        let { rowKey, data } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        if (data && data.length > 0) {
            grid.setState({ selectedRowKeys: [data[0][rowKey]] })
        }

    },
    getCurrentRowsCellData: function (gridId, selectRowIndex, dataIndex) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        if (selectRowIndex < selectedRowKeys.length) {
            let key = selectedRowKeys[selectRowIndex]
            let item = data.find(item => item[rowKey] == key)
            return item[dataIndex]
        } else {
            return null
        }
    },
    getDatas: function (gridId) {
        const grid = _$(gridId);
        return grid.state.data
    },
    selectAll: function (gridId) {
        const grid = _$(gridId);
        let { data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        if (data) {
            let selectedRowKeys = data.map(item => item[rowKey])
            grid.setState({ selectedRowKeys })
        }

    },
    getSelections: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        let arr = []
        selectedRowKeys.forEach(key => {
            let d = data.find(item => item[rowKey] == key)
            d && arr.push(d)
        })
        return arr
    },
    deselectRow: function (gridId, rowIndex) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        let arr = []
        let row = data[rowIndex]
        if (row) {
            grid.setState({ selectedRowKeys: selectedRowKeys.filter(item => item != row[rowKey]) })
        }
    },
    removeSelectedRow: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        selectedRowKeys.forEach(item => {
            let index = data.findIndex(d => d[rowKey] == item)
            if (index >= 0) {
                data.splice(index, 1)
            }
        })
        grid.setState({ data })

    },
    removeAllRow: function (gridId) {
        const grid = _$(gridId);
        grid.setState({ data: [] })
    },
    removeRow: function (gridId, rowIndex) {
        const grid = _$(gridId);
        let data = grid.state.data
        if (rowIndex > -1) {
            data.splice(rowIndex, 1)
            grid.setState({ data })
        }

    },
    getCurrentRowIndex: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        return data.findIndex(item => item[rowKey] == selectedRowKeys[0])
    },
    getCurrentRowsIndex: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        return selectedRowKeys.map(key => data.findIndex(item => item[rowKey] == key))
    },
    selectNext: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        if (selectedRowKeys.length == 1) {
            let index = data.findIndex(item => item[rowKey] == selectedRowKeys[0])
            let next = data[index + 1]
            if (next) {
                grid.setState({ selectedRowKeys: [next[rowKey]] })
            }
        } else {
            let min = -1
            selectedRowKeys.forEach(key => {

                let index = data.findIndex(item => item[rowKey] == key)
                if (index > -1) {
                    if (min == -1) {
                        min = index
                    }
                } else if (index < min) {
                    min = index
                }
            })
            if (min > -1) {
                grid.setState({ selectedRowKeys: [data[min + 1][rowKey]] })
            }
        }
    },
    selectPrevious: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        if (selectedRowKeys.length == 1) {
            let index = data.findIndex(item => item[rowKey] == selectedRowKeys[0])
            let next = data[index - 1]
            if (next) {
                grid.setState({ selectedRowKeys: [next[rowKey]] })
            }
        } else {
            let min = -1
            selectedRowKeys.forEach(key => {

                let index = data.findIndex(item => item[rowKey] == key)
                if (index > -1) {
                    if (min == -1) {
                        min = index
                    }
                } else if (index < min) {
                    min = index
                }
            })
            if (min > 0) {
                grid.setState({ selectedRowKeys: [data[min - 1][rowKey]] })
            }
        }
    },
    selectLastRow: function (gridId) {
        const grid = _$(gridId);
        let { data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        grid.setState({ selectedRowKeys: [data[data.length - 1][rowKey]] })
    },
    getCurrentRowData: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        return data.find(item => item[rowKey] == selectedRowKeys[0])
    },
    getCurrentRowsData: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        return selectedRowKeys.map(key => data.find(item => item[rowKey] == key))
    },
    clearSelections: function (gridId) {
        const grid = _$(gridId);
        grid.setState({ selectedRowKeys: [] })
    },
    getRowData: function (gridId, rowIndex) {
        const grid = _$(gridId);
        let data = grid.state.data
        return data[rowIndex]
    },
    selectRange: function (gridId, startRowIndex, endRowIndex) {
        const grid = _$(gridId);
        let { data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        let selectedRowKeys = []
        for (let i = startRowIndex; i <= endRowIndex; i++) {
            selectedRowKeys.push(data[i][rowKey])
        }
        grid.setState({ selectedRowKeys })
    },
    getCurrentRowCellData: function (gridId, dataIndex) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        let key = selectedRowKeys[0]
        if (key) {
            let row = data.find(item => item[rowKey] == key)
            if (row) {
                return row[dataIndex]
            }
        }
        return null
    },
    selectRows: function (gridId, indexArr) {
        const grid = _$(gridId);
        let { data, rowKey } = grid.state
        let selectedRowKeys = []
        rowKey = rowKey ? rowKey : 'id'
        indexArr.forEach(index => {
            let key = data[index][rowKey]
            selectedRowKeys.push(key)
        })
        grid.setState({ selectedRowKeys })
    },
    selectRow: function (gridId, index) {
        const grid = _$(gridId);
        let { data, rowKey } = grid.state
        let selectedRowKeys = []
        rowKey = rowKey ? rowKey : 'id'
        let key = data[index][rowKey]
        selectedRowKeys.push(key)
        grid.setState({ selectedRowKeys })
    },
    deselectRange: function (gridId, startRowIndex, endRowIndex) {
        const grid = _$(gridId);
        let { selectedRowKeys, data, rowKey } = grid.state
        rowKey = rowKey ? rowKey : 'id'
        let keys = selectedRowKeys.filter(key => {
            let index = data.findIndex(item => item[rowKey] == key)
            return index != -1 && (index < startRowIndex || index > endRowIndex)
        })
        grid.setState({ selectedRowKeys: keys })
    },
}

var STEPS = {
    setState: (id, key, value) => {
        const steps = _$(id);
        steps.setState({ [key]: value })
    },
    addStep: (id, data, index) => {
        const steps = _$(id);
        steps.addStep(data, index)
    },
    removeStep: (id, index) => {
        const steps = _$(id);
        steps.removeStep(index)
    }
}


var UPLOAD = {
    setState: (id, key, value) => {
        const upload = _$(id);
        debugger
        upload.setState({ [key]: value })
    },
    getFileList: (id) => {
        const upload = _$(id);
        return upload.getFileList()
    },
}



var CHART = {
    clear: (chartId) => {
        const echarts = _$(chartId);
        echarts.clear()
    },
    restore: (chartId) => {
        const echarts = _$(chartId);
        echarts.restore()
    },
    getChartType: (chartId) => {
        const echarts = _$(chartId);
        return echarts.getChartType()
    },
    setSize: (chartId, width, height) => {
        const echarts = _$(chartId);
        return echarts.setSize(width, height)
    },
    getJSONData: (chartId) => {
        const echarts = _$(chartId);
        return echarts.getJSONData()
    },
    setOption: (chartId, option) => {
        const echarts = _$(chartId);
        return echarts.setOption(option)
    },
    dispose: (chartId) => {
        const echarts = _$(chartId);
        return echarts.dispose()
    },
    reload: (chartId, url, data) => {
        const echarts = _$(chartId);
        return echarts.reload(url, data)
    },
}

var TRANSFER = {
    getTargetKeys: (transferId) => {
        const transfer = _$(transferId);
        return transfer.state.targetKeys
    },
    getTargetDatas: (transferId) => {
        const transfer = _$(transferId);
        let targetKeys = transfer.state.targetKeys
        const data = transfer.state.data ? transfer.state.data : []
        return targetKeys.map(key => {
            let item = data.find(d => d.key = key)
            return item
        })
    },
}

var HKWF = {
    startProcess: (data) => {
        let param = {
            processId: data.defineId,
            key: data.key,
            variables: data.vars
        }
        $.ajax({
            url: `${startWorkflow}/instance`,
            type: "post",
            async: true,
            contentType: "application/json" + ";charset=utf-8",
            data: JSON.stringify(param),
            timeout: 60000,
            success: data.callback,
            error: data.callback || function (e, messagge) {
                if (messagge == null) {
                } else if (messagge == "timeout") {
                    alert("请求超时")
                } else if (messagge == "error") {
                    alert(e.responseText + "请求错误")
                } else if (messagge == "notmodified") {
                    alert("notmodified")
                } else if (messagge == "parsererror") {
                    alert("parsererror")
                }
            }
        });
    },
    startSkipProcess: (data) => {
        let param = {
            processId: data.defineId,
            key: data.key,
            variables: data.vars,
            skip: 1
        }
        $.ajax({
            url: `${startWorkflow}/instance`,
            type: "post",
            async: true,
            contentType: "application/json" + ";charset=utf-8",
            data: JSON.stringify(param),
            timeout: 60000,
            success: data.callback,
            error: data.callback || function (e, messagge) {
                if (messagge == null) {
                } else if (messagge == "timeout") {
                    alert("请求超时")
                } else if (messagge == "error") {
                    alert(e.responseText + "请求错误")
                } else if (messagge == "notmodified") {
                    alert("notmodified")
                } else if (messagge == "parsererror") {
                    alert("parsererror")
                }
            }
        });
    },
    redoProcess: (data) => {
        $.ajax({
            url: `${startWorkflow}/instance/${data.instanceId}/redo`,
            type: "post",
            async: true,
            contentType: "multipart/form-data" + ";charset=utf-8",
            data: { processId: data.processId },
            timeout: 60000,
            success: data.callback,
            error: data.callback || function (e, messagge) {
                if (messagge == null) {
                } else if (messagge == "timeout") {
                    alert("请求超时")
                } else if (messagge == "error") {
                    alert(e.responseText + "请求错误")
                } else if (messagge == "notmodified") {
                    alert("notmodified")
                } else if (messagge == "parsererror") {
                    alert("parsererror")
                }
            }
        });
    },
    showProcessImage: (data) => {
        // window.open(`${startWorkflow}/image/${data.instanceId}/svg?menu=1`);
        const httpAddress = `${startWorkflow}/image/instance/${data}/svg?menu=1`;


        window.showModal({
            title: '作业流',
            width: 1201, // 自定义宽度
            src: httpAddress
        });
    }
}

var DAO = {
    insert: (data) => {
        $.ajax({
            url: window.gateway_ip + "/" + window.default_prefix + "/json/SaveData.json",
            type: "post",
            async: true,
            contentType: "application/json;charset=utf-8",
            data: JSON.stringify({
                "dsId": data.dsId ? data.dsId : "Demo.insert_demo_vacate",
                "data": data.param
            }),
            timeout: 60000,
            success: data.callback,
            error: data.callback || function (e, messagge) {
                if (messagge == null) {
                } else if (messagge == "timeout") {
                    alert("请求超时")
                } else if (messagge == "error") {
                    alert(e.responseText + "请求错误")
                } else if (messagge == "notmodified") {
                    alert("notmodified")
                } else if (messagge == "parsererror") {
                    alert("parsererror")
                }
            }
        })
    },
    update: (data) => {
        $.ajax({
            url: window.gateway_ip + "/" + window.default_prefix + "/json/SaveData.json",
            type: "post",
            async: true,
            contentType: "application/json;charset=utf-8",
            data: JSON.stringify({
                "dsId": data.dsId ? data.dsId : "Demo.update_demo_vacate",
                "data": data.param
            }),
            timeout: 60000,
            success: data.callback,
            error: data.callback || function (e, messagge) {
                if (messagge == null) {
                } else if (messagge == "timeout") {
                    alert("请求超时")
                } else if (messagge == "error") {
                    alert(e.responseText + "请求错误")
                } else if (messagge == "notmodified") {
                    alert("notmodified")
                } else if (messagge == "parsererror") {
                    alert("parsererror")
                }
            }
        })
    },
    del: (data) => {
        $.ajax({
            url: window.gateway_ip + "/" + window.default_prefix + "/json/SaveData.json",
            type: "post",
            async: true,
            contentType: "application/json;charset=utf-8",
            data: JSON.stringify({
                "dsId": data.dsId ? data.dsId : "Demo.delete_demo_vacate",
                "data": data.param
            }),
            timeout: 60000,
            success: data.callback,
            error: data.callback || function (e, messagge) {
                if (messagge == null) {
                } else if (messagge == "timeout") {
                    alert("请求超时")
                } else if (messagge == "error") {
                    alert(e.responseText + "请求错误")
                } else if (messagge == "notmodified") {
                    alert("notmodified")
                } else if (messagge == "parsererror") {
                    alert("parsererror")
                }
            }
        })
    },
    save: (data) => {
        let data1;
        if (data.dataId) {
            data1 = {};
            data1.dataId = data.dataId
            if (data.paramArr) {
                data1.data = data.paramArr;
            }
            if (data.data) {
                data1.data = data.data;
            }

        } else {
            if (data.paramArr) {
                data1 = data.paramArr;
            }
            if (data.data) {
                data1 = data.data;
            }
        }

        $.ajax({
            url: window.gateway_ip + "/" + window.default_prefix + "/json/SaveData.json",
            type: "post",
            async: true,
            contentType: "application/json;charset=utf-8",
            data: JSON.stringify(data1),
            timeout: 60000,
            success: data.callback,
            error: data.callback || function (e, messagge) {
                if (messagge == null) {
                } else if (messagge == "timeout") {
                    alert("请求超时")
                } else if (messagge == "error") {
                    alert(e.responseText + "请求错误")
                } else if (messagge == "notmodified") {
                    alert("notmodified")
                } else if (messagge == "parsererror") {
                    alert("parsererror")
                }
            }
        })
    }
}



var SERVER = {
    getMapWithParam: (data) => {
        $.ajax({
            url: `${getIdTableData}?dsId=${data.dsId}`,
            type: "post",
            async: true,
            contentType: "application/json;charset=utf-8",
            data: JSON.stringify({
                "data": data.data
            }),
            timeout: 60000,
            success: data.callback,
            error: data.callback || function (e, messagge) {
                if (messagge == null) {
                } else if (messagge == "timeout") {
                    alert("请求超时")
                } else if (messagge == "error") {
                    alert(e.responseText + "请求错误")
                } else if (messagge == "notmodified") {
                    alert("notmodified")
                } else if (messagge == "parsererror") {
                    alert("parsererror")
                }
            }
        })
    }
}

var URLFUN = {
    getParameter: function (C) {
        var B = location.href;
        var E = B.substring(B.indexOf("?") + 1, B.length).split("&");
        var A = {};
        for (var D = 0; j = E[D]; D++) {
            A[j.substring(0, j.indexOf("="))] = j.substring(j.indexOf("=") + 1, j.length)
        }
        var F = A[C];
        if (typeof (F) == "undefined") {
            return ""
        } else {
            return F
        }
        return F
    },
    paramToJson: function (B) {
        var G = {};
        var A = [];
        var E = ""
            , F = "";
        var D = B.substring(B.indexOf("?") + 1, B.length).split("&");
        for (var C = 0; C < D.length; C++) {
            A = D[C].split("=");
            E = A[0];
            F = A[1];
            G[E] = F
        }
        return G
    }
};

function Stack() {
    var stack = new Array();  // 存放栈的数组
    this.stack = stack;
    // 入栈
    this.push = function (o) {
        stack.push(o);
    };
    this.top = function (o) {
        var o = stack[stack.length - 1];
        return o;
    };
    // 出栈
    this.pop = function () {
        var o = stack[stack.length - 1];
        stack.splice(stack.length - 1, 1);
        return o;
    };
    // 检查栈是否为空
    this.isEmpty = function () {
        if (stack.length > 0) {
            return false;
        }
        else {
            return true;
        }
    }
}

var DIALOG = {
    modals: new Stack(),
    datas: new Stack(),
    afterCloses: new Stack(),
    show: function ({ url, width, height, title, data, okText, cancelText, onOk, onCancel, afterClose }) {
        let winTop = window.top;
        if (!window.top.DIALOG) {
            winTop = window;
        }
        if (window.location.href.indexOf("renderPage") !== -1 && !url.startsWith("http://") && !url.startsWith("https://")) {
            let href = window.location.href;
            url = href.substring(0, href.lastIndexOf("#") + 1) + url;
        } else if (!url.startsWith("http://") && !url.startsWith("https://")) {
            let href = window.location.href;
            url = href.substring(0, href.lastIndexOf("#") + 1) + url.replace("_", ".");
        }
        let modal = winTop.showModal({
            title: title,
            width: width,
            height: height,
            src: url,
            onOk: onOk,
            okText: okText,
            onCancel: onCancel,
            cancelText: cancelText
        });
        winTop.DIALOG.modals.push(modal);
        winTop.DIALOG.datas.push(data);
        winTop.DIALOG.afterCloses.push(afterClose);
    },
    close: function (retData) {
        let winTop = window.top;
        if (!winTop.DIALOG) {
            winTop = window.parent;
        }
        let modal = winTop.DIALOG.modals.pop();
        modal.destroy();

        setTimeout(() => {
            if (retData) {
                let afterClose = winTop.DIALOG.afterCloses.pop();
                afterClose && afterClose(retData);
            }
        }, 200)
    },
    getParameter: function () {
        let winTop = window.top;
        if (!winTop.DIALOG) {
            winTop = window.parent;
        }
        return winTop.DIALOG.datas.top();
    }
}

var MAP = {
    moveToMapPoint(mapId, center, zoom) {
        const map = _$(mapId);
        map.moveToMapPoint(center, zoom)
    },
    setPointConfig(mapId, pointConfig) {
        const map = _$(mapId);
        map.moveToMapPoint(pointConfig)
    },
    setDrawConfig(mapId, drawConfig) {
        const map = _$(mapId);
        map.setDrawConfig(drawConfig)
    },
    setTileConfig(mapId, tileConfig) {
        const map = _$(mapId);
        map.setTileConfig(tileConfig)
    }
}


