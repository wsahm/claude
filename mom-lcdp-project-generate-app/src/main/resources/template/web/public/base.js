// //Create By JFUI Engine ver 3.0.1 2019-09-18 09:25:20
// var HashMap = Seam.Remoting.Map;
// var JSONUTIL = {
//     n: "\n",
//     t: "\t",
//     convertToString: function(A) {
//         return JSONUTIL.__writeObj(A, 1)
//     },
//     __writeObj: function(I, A, J) {
//         if (I == null) {
//             return "null"
//         }
//         if (I.constructor == Number || I.constructor == Date || I.constructor == String || I.constructor == Boolean) {
//             var M = I.toString();
//             var F = J ? JSONUTIL.__repeatStr(JSONUTIL.t, A - 1) : "";
//             if (I.constructor == String) {
//                 return F + ("\"" + M.replace(/\n/ig, "\\n").replace(/\t/ig, "\\t") + "\"")
//             } else {
//                 if (I.constructor == String || I.constructor == Date) {
//                     return F + (M.replace(/\n/ig, "\\n").replace(/\t/ig, "\\t"))
//                 } else {
//                     if (I.constructor == Boolean) {
//                         return F + M.toLowerCase()
//                     } else {
//                         return F + (M)
//                     }
//                 }
//             }
//         }
//         var L = [];
//         for (var B in I) {
//             var O = [];
//             var H = JSONUTIL.__repeatStr(JSONUTIL.t, A);
//             O.push(H);
//             O.push(B + " : ");
//             var E = I[B];
//             if (E == null) {
//                 O.push("null")
//             } else {
//                 var K = E.constructor;
//                 if (K == Array) {
//                     O.push("[" + JSONUTIL.n);
//                     var C = A + 2;
//                     var D = [];
//                     for (var G = 0; G < E.length; G++) {
//                         D.push(JSONUTIL.__writeObj(E[G], C, true))
//                     }
//                     O.push(D.join("," + JSONUTIL.n));
//                     O.push(JSONUTIL.n + H + "]")
//                 } else {
//                     if (K == Function) {
//                         O.push(K.toString().substring(9).replace(/[\n\r]/gi, ""))
//                     } else {
//                         O.push(JSONUTIL.__writeObj(E, A + 1))
//                     }
//                 }
//             }
//             L.push(O.join(""))
//         }
//         return (A > 1 && !J ? JSONUTIL.n : "") + JSONUTIL.__repeatStr(JSONUTIL.t, A - 1) + "{" + JSONUTIL.n + L.join("," + JSONUTIL.n) + JSONUTIL.n + JSONUTIL.__repeatStr(JSONUTIL.t, A - 1) + "}"
//     },
//     __isArray: function(A) {
//         if (A) {
//             return A.constructor == Array
//         }
//         return false
//     },
//     __repeatStr: function(D, C) {
//         var A = [];
//         if (C > 0) {
//             for (var B = 0; B < C; B++) {
//                 A.push(D)
//             }
//         }
//         return A.join("")
//     },
//     clone: function(D) {
//         var B;
//         if (D instanceof Array) {
//             B = [];
//             var C = D.length;
//             while (C--) {
//                 B[C] = JSONUTIL.clone(D[C])
//             }
//             return B
//         }
//         if (D instanceof Date) {
//             return D
//         } else {
//             if (D instanceof Object) {
//                 B = {};
//                 for (var A in D) {
//                     B[A] = JSONUTIL.clone(D[A])
//                 }
//                 return B
//             } else {
//                 return D
//             }
//         }
//     },
//     put: function(C, A, B) {
//         if (!C) {
//             C = {}
//         }
//         C[A] = B;
//         return C
//     },
//     get: function(B, A) {
//         if (!B) {
//             return null
//         }
//         return B[A]
//     },
//     apply: function(C, A, B) {
//         return JFUI.apply(C, A, B)
//     },
//     applyIf: function(C, A, B) {
//         return JFUI.applyIf(C, A, B)
//     },
//     applyArray: function(C) {
//         if (JFUI.isArray(C)) {
//             var A = C.length;
//             var D;
//             if (A > 0) {
//                 D = C[0]
//             }
//             for (var B = 1; B < C.length; B++) {
//                 D = JFUI.apply(D, C[B])
//             }
//             return D
//         }
//         return {}
//     },
//     applyArrayIf: function(C) {
//         if (JFUI.isArray(C)) {
//             var A = C.length;
//             var D;
//             if (A > 0) {
//                 D = C[0]
//             }
//             for (var B = 1; B < C.length; B++) {
//                 D = JFUI.applyIf(D, C[B])
//             }
//             return D
//         }
//         return {}
//     }
// };
// SYSTEM = {
//     requestEncrypt: true,
//     refresh: function() {
//         MSG.confirm(LOCALE.base.loginQuestion, function(A) {
//             if (A == "yes") {
//                 TOPWIN.location.reload()
//             }
//         })
//     },
//     refresh: function() {
//         TOPWIN.location.reload()
//     },
//     logout: function() {
//         TOPWIN.JFUI.MessageBox.confirm(LOCALE.base.logoutTitle, LOCALE.base.logoutTitleConfirm, function(B) {
//             if (B == "yes") {
//                 var A = TOPWIN.$dom("login:logout");
//                 if (A) {
//                     A.click()
//                 } else {
//                     tip("首页没有相关代码，无法注销")
//                 }
//             }
//         })
//     },
//     changeSkin: function() {
//         var A = {
//             url: "com/sunsheen/jfids/dsi/sysman/ui/changeskin.xhtml",
//             window: window,
//             width: 756,
//             height: 507,
//             resizable: true,
//             minimizable: true,
//             maximizable: true,
//             iconCls: "office_palette_png",
//             title: "更换皮肤",
//             data: {
//                 startDate: new Date()
//             }
//         };
//         DIALOG.show(A)
//     }
// };
// BASE = {
//     convertJsonToMap: function(A) {
//         if (A) {
//             var B = new HashMap();
//             for (var C in A) {
//                 if (A[C] != undefined && A[C] != null) {
//                     if (A[C].beanName) {
//                         if (A[C].type == "data") {
//                             B.put(C, DAO.initData_Data(Seam.Component.newInstance(A[C].beanName), A[C].data))
//                         } else {
//                             B.put(C, DAO.initData_Form(Seam.Component.newInstance(A[C].beanName)))
//                         }
//                     } else {
//                         if (JFUI.isArray(A[C])) {
//                             B.put(C, BASE.convertArrayToList(A[C]))
//                         } else {
//                             if (A[C]instanceof Date) {
//                                 B.put(C, A[C])
//                             } else {
//                                 if (typeof (A[C]) == "object") {
//                                     if (A[C]instanceof HashMap) {
//                                         B.put(C, A[C])
//                                     } else {
//                                         if (A[C].constructor.__name) {
//                                             B.put(C, A[C])
//                                         } else {
//                                             B.put(C, BASE.convertJsonToMap(A[C]))
//                                         }
//                                     }
//                                 } else {
//                                     B.put(C, A[C])
//                                 }
//                             }
//                         }
//                     }
//                 } else {
//                     B.put(C, null)
//                 }
//             }
//             return B
//         }
//         return null
//     },
//     convertArrayToList: function(C) {
//         if (JFUI.isArray(C)) {
//             var A = [];
//             for (var B = 0; B < C.length; B++) {
//                 if (C[B] != undefined && C[B] != null) {
//                     if (C[B].beanName) {
//                         if (C[B].type == "data") {
//                             A.push(DAO.initData_Data(Seam.Component.newInstance(C[B].beanName), C[B].data))
//                         } else {
//                             A.push(DAO.initData_Form(Seam.Component.newInstance(C[B].beanName)))
//                         }
//                     } else {
//                         if (JFUI.isArray(C[B])) {
//                             A.push(BASE.convertArrayToList(C[B]))
//                         } else {
//                             if (C[B]instanceof Date) {
//                                 A.push(C[B])
//                             } else {
//                                 if (typeof (C[B]) == "object") {
//                                     if (C[B]instanceof HashMap) {
//                                         A.push(C[B])
//                                     } else {
//                                         if (C[B].constructor.__name) {
//                                             A.push(C[B])
//                                         } else {
//                                             A.push(BASE.convertJsonToMap(C[B]))
//                                         }
//                                     }
//                                 } else {
//                                     A.push(C[B])
//                                 }
//                             }
//                         }
//                     }
//                 } else {
//                     A.push(null)
//                 }
//             }
//             return A
//         } else {
//             return C
//         }
//     },
//     convertMapToJson: function(D) {
//         var B = null;
//         if (D) {
//             var C = D.keySet();
//             if (C.length > 0) {
//                 B = {}
//             }
//             for (var A = 0; A < C.length; A++) {
//                 B[C[A]] = D.get(C[A])
//             }
//         }
//         return B
//     },
//     convertDataToStr: function(G) {
//         var E = this;
//         switch (typeof (G)) {
//         case "string":
//             return "\"" + G.replace(/(["\\])/g, "\\$1") + "\"";
//         case "array":
//             return "[" + G.map(E.convertDataToStr).join(",") + "]";
//         case "object":
//             if (G instanceof Array) {
//                 var D = [];
//                 var A = G.length;
//                 for (var C = 0; C < A; C++) {
//                     D.push(E.convertDataToStr(G[C]))
//                 }
//                 return "[" + D.join(",") + "]"
//             } else {
//                 if (G == null) {
//                     return "null"
//                 } else {
//                     if (G instanceof HashMap) {
//                         return E.convertDataToStr(E.convertMapToJson(G))
//                     } else {
//                         if (G instanceof Date) {
//                             return G
//                         } else {
//                             var B = [];
//                             for (var F in G) {
//                                 B.push(E.convertDataToStr(F) + ":" + E.convertDataToStr(G[F]))
//                             }
//                             return "{" + B.join(",") + "}"
//                         }
//                     }
//                 }
//             }
//         case "function":
//             return G;
//         case "number":
//             return G;
//         case false:
//             return G;
//         default:
//             return G
//         }
//     }
// };
// MSG = {
//     tip: function(A, B) {
//         tip(A, B)
//     },
//     error: function(B, A) {
//         JFUI.MessageBox.show({
//             title: LOCALE.base.systemInformation,
//             msg: B,
//             width: 300,
//             buttons: JFUI.MessageBox.OK,
//             icon: JFUI.MessageBox.ERROR,
//             fn: A
//         })
//     },
//     question: function(B, A) {
//         JFUI.MessageBox.show({
//             title: LOCALE.base.systemInformation,
//             msg: B,
//             width: 300,
//             buttons: JFUI.MessageBox.OK,
//             icon: JFUI.MessageBox.QUESTION,
//             fn: A
//         })
//     },
//     alert: function(B, A) {
//         JFUI.MessageBox.show({
//             title: LOCALE.base.systemInformation,
//             msg: B,
//             width: 300,
//             fn: A,
//             minButtonWidth: 75,
//             buttons: JFUI.MessageBox.OK,
//             icon: JFUI.MessageBox.INFO
//         })
//     },
//     confirm: function(B, A) {
//         JFUI.MessageBox.confirm(LOCALE.base.systemInformation, B, function(C) {
//             if (A) {
//                 A(C)
//             }
//         })
//     },
//     loading: function(A) {
//         JFUI.MessageBox.show({
//             title: LOCALE.base.systemInformation,
//             msg: A == null ? LOCALE.base.loading : A,
//             width: 200,
//             closable: true
//         })
//     },
//     endLoading: function() {
//         JFUI.MessageBox.hide()
//     },
//     alertJson: function(A, B) {
//         alertJson(A, B)
//     },
//     showJson: function(A) {
//         showJson(A)
//     },
//     login: function(C) {
//         if (!MSG.loginWindow) {
//             var A = new JFUI.form.TextField({
//                 id: "uname",
//                 fieldLabel: "用户名",
//                 name: "name",
//                 allowBlank: false,
//                 blankText: "用户名不能为空"
//             });
//             var D = new JFUI.form.TextField({
//                 id: "pwd",
//                 inputType: "password",
//                 fieldLabel: "密　码",
//                 maxLength: 10,
//                 name: "password",
//                 allowBlank: false,
//                 blankText: "密码不能为空"
//             });
//             var E = new JFUI.FormPanel({
//                 labelWidth: 75,
//                 defaultType: "textfield",
//                 border: false,
//                 buttonAlign: "center",
//                 border: false,
//                 items: [{
//                     xtype: "label",
//                     text: "由于您长时间未操作，请重新登录",
//                     width: 200
//                 }, A, D],
//                 buttons: [{
//                     text: "登录",
//                     type: "submit",
//                     handler: B
//                 }, {
//                     text: "取消",
//                     handler: function() {
//                         MSG.loginWindow.hide()
//                     }
//                 }],
//                 keys: [{
//                     key: JFUI.EventObject.ENTER,
//                     fn: B,
//                     scope: this
//                 }]
//             });
//             function B() {
//                 var F = A.getValue();
//                 var G = D.getValue();
//                 if (E.form.isValid()) {
//                     E.form.submit({
//                         waitMsg: "正在进行登录验证,请稍后...",
//                         url: "data/DefaultLogin.svt",
//                         method: "post",
//                         params: {
//                             username: F,
//                             password: __convetPassword(G)
//                         },
//                         success: function(H, I) {
//                             if (I.result.data == "OK") {
//                                 tip("登录成功");
//                                 if (C) {
//                                     C()
//                                 }
//                                 MSG.loginWindow.hide();
//                                 MSG.loginWindow.destroy();
//                                 MSG.loginWindow = null
//                             } else {
//                                 if (I.result.data == "ERROR") {
//                                     tip("用户名密码不匹配，登录失败！")
//                                 }
//                             }
//                         },
//                         failure: function(H, I) {
//                             switch (I.failureType) {
//                             case JFUI.form.Action.CLIENT_INVALID:
//                                 JFUI.Msg.alert("错误提示", "表单数据非法请核实后重新输入！");
//                                 break;
//                             case JFUI.form.Action.CONNECT_FAILURE:
//                                 JFUI.Msg.alert("错误提示", "网络连接异常！");
//                                 break;
//                             case JFUI.form.Action.SERVER_INVALID:
//                                 JFUI.Msg.alert("错误提示", "您的输入用户信息有误，请核实后重新输入！");
//                                 E.form.reset()
//                             }
//                         }
//                     })
//                 }
//             }
//             MSG.loginWindow = new JFUI.Window({
//                 id: "win",
//                 layout: "fit",
//                 align: "center",
//                 modal: true,
//                 title: "系统登录",
//                 width: 330,
//                 height: 182,
//                 resizable: false,
//                 draggable: false,
//                 border: false,
//                 maximizable: false,
//                 closeAction: "close",
//                 closable: false,
//                 items: E
//             })
//         }
//         MSG.loginWindow.show()
//     }
// };
// var EDITTREE = {
//     getTreeComp: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         if (A && !A.loader.key) {
//             alert("请设置可编辑表格树的loader的属性key")
//         }
//         return A
//     },
//     addChildNode: function(A, E, C) {
//         A = EDITTREE.getTreeComp(A);
//         if (typeof (E) == "string") {
//             E = A.getNodeById(E)
//         }
//         if (C) {
//             C["belongto"] = E.attributes.data.id;
//             C["grade"] = E.attributes.data.grade + 1
//         }
//         var F = JFUI.apply({
//             uiProvider: JFUI.tree.ColumnNodeUI,
//             data: C
//         }, C);
//         var G = F[A.loader.key];
//         if (!G) {
//             alert("参数没有设置[" + A.loader.key + "]的值");
//             return
//         }
//         if (!E) {
//             return "NODE_NOT_EXISTS"
//         }
//         var D;
//         if (E.isLeaf()) {
//             D = E.appendChild(new JFUI.tree.TreeNode(F));
//             E.expand()
//         } else {
//             E.expand();
//             D = E.appendChild(new JFUI.tree.TreeNode(F))
//         }
//         D.select();
//         A.modifiedNode[G] = JFUI.apply(C, {
//             $MODE: "insert"
//         });
//         var B = {};
//         B[A.loader.key] = G;
//         A.modifiedData[G] = JFUI.apply(B, {
//             $MODE: "insert"
//         })
//     },
//     addRootChildNode: function(A, B) {
//         A = EDITTREE.getTreeComp(A);
//         var C = JFUI.apply({
//             uiProvider: JFUI.tree.ColumnNodeUI,
//             data: B
//         }, B);
//         A.getRootNode().appendChild(new JFUI.tree.TreeNode(C))
//     },
//     removeNode: function(A, C) {
//         A = EDITTREE.getTreeComp(A);
//         if (typeof (C) == "string") {
//             C = A.getNodeById(C)
//         }
//         if (!C) {
//             return
//         }
//         C.parentNode.removeChild(C);
//         var E = C.attributes[A.loader.key];
//         var D = A.modifiedNode[E];
//         if (D && D.$MODE == "insert") {
//             delete A.modifiedNode[E];
//             delete A.modifiedData[E]
//         } else {
//             var B = {};
//             B[A.loader.key] = E;
//             A.modifiedNode[E] = JFUI.apply({
//                 $MODE: "del",
//                 id: E
//             }, B, C.attributes.data);
//             A.modifiedData[E] = JFUI.apply({
//                 $MODE: "del",
//                 id: E
//             }, B)
//         }
//     },
//     removeSelectNode: function(A) {
//         var B = EDITTREE.getCurrentNode(A);
//         EDITTREE.removeNode(A, B)
//     },
//     reload: function(A, B) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         A.operBox = {};
//         A.modifiedNode = {};
//         A.modifiedData = {};
//         if (B) {
//             A.loader.dataUrl = B
//         }
//         A.root.reload()
//     },
//     getCurrentNode: function(A) {
//         A = EDITTREE.getTreeComp(A);
//         var B = A.getSelectionModel();
//         return B.getSelectedNode()
//     },
//     setNodeData: function(C, E) {
//         var M = C.getOwnerTree();
//         var H = M.columns.length;
//         var F = M.editor;
//         F.editNode = C;
//         var I = JFUI.query("div[tree-node-id=\"" + C.id + "\"]", M.getEl().dom);
//         if (I != null && I.length > 0) {
//             I = I[0]
//         }
//         var B;
//         var L = JFUI.query("span[colindex='0']", I);
//         if (L && L.length > 0) {
//             B = [L[0]]
//         } else {
//             B = [null]
//         }
//         var A = JFUI.select(".x-tree-col-text", false, I);
//         if (A != null) {
//             B = B.concat(A.elements)
//         }
//         for (var D = 0; D < H; D++) {
//             F.boundEl = JFUI.get(B[D]);
//             var J = M.columns[D].dataIndex;
//             var G = M.columns[D].editor;
//             F.editColIndex = D;
//             F.editCol = B[D];
//             if (G && "combo" == G.xtype && E[J + "_hidden"] !== undefined) {
//                 F.dataColIndex = J + "_hidden";
//                 F.updateNode(M.columns[D], E[F.dataColIndex]);
//                 delete F.dataColIndex
//             }
//             var K = E[J];
//             if (K !== undefined) {
//                 F.updateNode(M.columns[D], E[J])
//             }
//         }
//         F.cancelEdit();
//         C.attributes.data = JFUI.apply(C.attributes.data, E)
//     },
//     getCheckedNodes: function(A) {
//         A = EDITTREE.getTreeComp(A);
//         return CHECKBOXTREE.getCheckedNodes(A.id)
//     },
//     getCheckedNodesData: function(A) {
//         var B = EDITTREE.getCheckedNodes(A);
//         var C = {};
//         for (o in B) {
//             C[o] = B[o].attributes.data
//         }
//         return C
//     },
//     getModifiedNodesForSave: function(B, G) {
//         B = EDITTREE.getTreeComp(B);
//         var D = B.modifiedNode;
//         var E = [];
//         for (var F in D) {
//             var A = D[F];
//             var C = {
//                 beanName: G,
//                 mode: A.$MODE,
//                 type: "data",
//                 data: A
//             };
//             E = E.concat(C)
//         }
//         return E
//     }
// };
// TREE = {
//     LISTENER: {
//         dragNodeForSave: function(B, E, A, G) {
//             var F = TREE.getNodeDatas(E);
//             var C = TREE.getNodeDatas(E.parentNode);
//             F.belongto = C.id;
//             F.grade = (C.grade || C.grade === 0) ? C.grade + 1 : 0;
//             if (E.previousSibling && E.nextSibling) {
//                 var H = TREE.getNodeDatas(E.nextSibling);
//                 var D = TREE.getNodeDatas(E.previousSibling);
//                 if ((H.sequence - D.sequence) > 1) {
//                     F.sequence = H.sequence - 1
//                 } else {
//                     F.sequence = D.sequence
//                 }
//             } else {
//                 if (E.previousSibling) {
//                     var D = TREE.getNodeDatas(E.previousSibling);
//                     F.sequence = D.sequence + 1
//                 }
//                 if (E.nextSibling) {
//                     var H = TREE.getNodeDatas(E.nextSibling);
//                     F.sequence = H.sequence - 1
//                 }
//             }
//             DAO.update([{
//                 beanName: B.beanName,
//                 type: "data",
//                 includeField: "sequence,grade,belongto",
//                 data: F
//             }])
//         }
//     },
//     filter: function(A, B) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         A.loader.baseParams = {
//             FILTER: B
//         };
//         A.root.reload()
//     },
//     reload: function(A, B) {
//         A = $$(A);
//         A.operBox = {};
//         A.modifiedNode = {};
//         A.modifiedData = {};
//         if (!A.loader) {
//             alert("无法找到树[" + A.id + "]的数据源")
//         }
//         if (B) {
//             A.loader.dataUrl = B
//         }
//         if (A.rootVisible) {
//             A.root.reload()
//         } else {
//             if (A.root.loaded) {
//                 A.root.reload()
//             } else {
//                 A.loader.load(A.root, A.root.loadCallBack)
//             }
//         }
//     },
//     selectNode: function(A, C) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         var B = A.getNodeById(C);
//         if (B != undefined) {
//             B.select();
//             var D = B.ui.getDDRepairXY()[1];
//             A.getTreeEl().dom.scrollTop = D - 50
//         }
//     },
//     selectNodes: function(A, C) {
//         for (var B = 0; B < C.length; B++) {}
//     },
//     getCurrentNodeDatas: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         var B = A.getSelectionModel().selNode;
//         if (B) {
//             return B.attributes.data
//         }
//         return null
//     },
//     getCurrentNodeData: function(A, B) {
//         var C = TREE.getCurrentNodeDatas(A);
//         if (C) {
//             return C[B]
//         }
//         return null
//     },
//     getNodeDatas: function(A) {
//         if (A && A.attributes) {
//             return A.attributes.data
//         }
//         return null
//     },
//     getNodeData: function(B, A) {
//         if (B && B.attributes) {
//             return B.attributes.data[A]
//         }
//         return null
//     },
//     getCurrentNode: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         return A.getSelectionModel().selNode
//     },
//     expandAll: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         A.expandAll()
//     },
//     getCheckedNodes: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         return A.getChecked()
//     },
//     getCheckedDatas: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var C = B.getChecked();
//         var A = [];
//         for (var D = 0; D < C.length; D++) {
//             A.push(TREE.getNodeDatas(C[D]))
//         }
//         return A
//     }
// };
// COMBO = {
//     reload: function(B, A, C) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         if (B) {
//             if (B.xtype == "combotree") {
//                 TREE.reload(B.tree, A)
//             } else {
//                 if (B.store.proxy) {
//                     B.store.proxy.conn.url = A;
//                     B.clearValue();
//                     B.store.load({
//                         params: C
//                     })
//                 } else {
//                     tip("静态数据源不能指定url")
//                 }
//             }
//         } else {
//             alert("下拉列表为：" + B)
//         }
//     },
//     selectByIndex: function(B, A) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         B.setValue(B.store.getRange()[A].data.code)
//     }
// };
// EDITGRID = {
//     getGridComp: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         return A
//     },
//     addRow: function(B, A, C) {
//         B = EDITGRID.getGridComp(B);
//         if (typeof A != "number") {
//             if (A != "after") {
//                 A = "before"
//             }
//         }
//         B.addRow(A, C)
//     },
//     addRowBefore: function(A, B) {
//         A = EDITGRID.getGridComp(A);
//         A.addRow("before", B)
//     },
//     addRowAfter: function(A, B) {
//         A = EDITGRID.getGridComp(A);
//         A.addRow("after", B)
//     },
//     setRowData: function(A, C, B) {
//         A = EDITGRID.getGridComp(A);
//         A.setRowData(C, B)
//     },
//     setRowDataNoAfterEdit: function(A, C, B) {
//         A = EDITGRID.getGridComp(A);
//         A.setRowData(C, B, true)
//     },
//     setCellData: function(B, E, A, D) {
//         B = EDITGRID.getGridComp(B);
//         var C = {};
//         C[A] = D;
//         B.setRowData(E, C)
//     },
//     setCellDataNoAfterEdit: function(B, E, A, D) {
//         B = EDITGRID.getGridComp(B);
//         var C = {};
//         C[A] = D;
//         B.setRowData(E, C, true)
//     },
//     removeRow: function(A) {
//         A = EDITGRID.getGridComp(A);
//         A.removeRow()
//     },
//     removeAllRow: function(A) {
//         A = EDITGRID.getGridComp(A);
//         A.removeAllRow()
//     },
//     removeAll: function(A) {
//         A = EDITGRID.getGridComp(A);
//         A.removeAll()
//     },
//     isValid: function(A) {
//         A = EDITGRID.getGridComp(A);
//         return A.isValid()
//     },
//     getModifiedData: function(A) {
//         A = EDITGRID.getGridComp(A);
//         return A.modifiedData
//     },
//     getModifiedRowData: function(A) {
//         A = EDITGRID.getGridComp(A);
//         return A.store.modified
//     },
//     getModifiedRowForSave: function(B, D) {
//         B = EDITGRID.getGridComp(B);
//         var A = B.store.modified;
//         var C = [];
//         JFUI.each(A, function(E) {
//             var F = {
//                 beanName: D,
//                 mode: E.data.$MODE,
//                 type: "data",
//                 data: E.data
//             };
//             C = C.concat(F)
//         });
//         return C
//     },
//     completeEdit: function(A) {
//         A = EDITGRID.getGridComp(A);
//         A.activeEditor.completeEdit()
//     },
//     getActiveEditorRow: function(A) {
//         A = EDITGRID.getGridComp(A);
//         if (A) {
//             var B = A.activeEditor;
//             if (B) {
//                 return B.row
//             }
//         }
//         return -1
//     },
//     getActiveEditorCol: function(A) {
//         A = EDITGRID.getGridComp(A);
//         if (A) {
//             var B = A.activeEditor;
//             if (B) {
//                 return B.col
//             }
//         }
//         return -1
//     },
//     batchModify: function(E, F) {
//         var B = E.grid;
//         if (!B) {
//             return
//         }
//         if (!F) {
//             F = function(I, J) {
//                 var H = {};
//                 H[I.field] = I.value;
//                 return H
//             }
//         }
//         var C = B.getSelectionModel().selections;
//         for (var A = 0; A < C.length; A++) {
//             var D = null;
//             var G = B.store.indexOf(C.itemAt(A));
//             if (F && typeof (F) == "function") {
//                 D = F(E, G)
//             } else {
//                 continue
//             }
//             EDITGRID.setRowDataNoAfterEdit(B, G, D)
//         }
//     },
//     changeEditor: function(B, A, C) {
//         B = EDITGRID.getGridComp(B);
//         B.colModel.config[A].editor = new JFUI.grid.GridEditor(JFUI.ComponentMgr.create(C))
//     }
// };
// GRID = {
//     queryToExcel: function(G) {
//         if (typeof (G) == "string") {
//             G = $$(G)
//         }
//         var D = G.colModel.columns;
//         var H = JFUI.encode(G.store.baseParams);
//         var F = G.store.proxy.conn.url;
//         if (!title) {
//             title = top.$$("mainPanel").activeTab.title
//         }
//         if (F.indexOf("sqlid") === -1) {
//             alert("暂不支持非GridData.svt数据源导出");
//             return
//         }
//         for (var E = 0; E < D.length; E++) {
//             if (D[E].dataIndex == "") {
//                 D.splice(E, 1)
//             }
//             D[E].export_ = !D[E].hidden;
//             if (!D[E].width) {
//                 D[E].width = 100
//             }
//         }
//         if (!JFUI.fly("hiddenIframeFordownLoad")) {
//             JFUI.DomHelper.append(document.body, {
//                 tag: "iframe",
//                 id: "hiddenIframeFordownLoad",
//                 name: "hiddenIframeFordownLoad",
//                 style: "display:none"
//             })
//         }
//         var B = JFUI.DomHelper.append(document.body, {
//             tag: "form",
//             method: "post",
//             target: "hiddenIframeFordownLoad",
//             id: "getExcel",
//             action: "./data/GridToExcel.svt",
//             style: "position: absolute; left: -100px; top: -100px; width: 100px; height: 100px"
//         });
//         JFUI.DomHelper.append(B, {
//             tag: "input",
//             type: "hidden",
//             id: "baseparams",
//             name: "baseparams",
//             value: encodeURIComponent(baseParams)
//         });
//         JFUI.DomHelper.append(B, {
//             tag: "input",
//             type: "hidden",
//             id: "dataurl",
//             name: "dataurl",
//             value: url
//         });
//         JFUI.DomHelper.append(B, {
//             tag: "input",
//             type: "hidden",
//             id: "column",
//             name: "column",
//             value: encodeURIComponent(columns)
//         });
//         JFUI.DomHelper.append(B, {
//             tag: "input",
//             type: "hidden",
//             id: "title",
//             name: "title",
//             value: encodeURIComponent(title)
//         });
//         JFUI.DomHelper.append(B, {
//             tag: "input",
//             type: "hidden",
//             id: "autosize",
//             name: "autosize",
//             value: encodeURIComponent(autosize === true)
//         });
//         var C = new JFUI.LoadMask(document.body,{
//             msg: "Please wait..."
//         });
//         C.show();
//         B.submit();
//         document.body.removeChild(B);
//         C.hide()
//     },
//     gridtoExcel: function(B, I, J) {
//         var C = {};
//         C = $$(B).colModel.columns;
//         var A = JFUI.encode($$(B).store.baseParams);
//         var D = $$(B).store.proxy.conn.url;
//         if (!I) {
//             I = top.$$("mainPanel").activeTab.title
//         }
//         if (D.indexOf("sqlid") === -1) {
//             alert("暂不支持非sqlid数据源导出");
//             return
//         }
//         var G = [];
//         var F = -1;
//         for (var E = 0; E < C.length; E++) {
//             var H = C[E];
//             if (H.dataIndex == "") {
//                 continue
//             }
//             F++;
//             G[F] = {
//                 dataIndex: H.dataIndex,
//                 header: H.header,
//                 width: H.width ? H.width : 100,
//                 export_: !H.hidden,
//                 dateFormat: H.dateFormat,
//                 numberFormat: H.numberFormat
//             }
//         }
//         GRID.callExcel(A, D, JFUI.encode(G), I, J)
//     },
//     callExcel: function(H, E, F, G, D) {
//         if (!JFUI.fly("hiddenIframeFordownLoad")) {
//             JFUI.DomHelper.append(document.body, {
//                 tag: "iframe",
//                 id: "hiddenIframeFordownLoad",
//                 name: "hiddenIframeFordownLoad",
//                 style: "display:none"
//             })
//         }
//         var B = JFUI.DomHelper.append(document.body, {
//             tag: "form",
//             method: "post",
//             target: "hiddenIframeFordownLoad",
//             id: "getExcel",
//             action: "./data/GridToExcel.svt",
//             style: "position: absolute; left: -100px; top: -100px; width: 100px; height: 100px"
//         });
//         JFUI.DomHelper.append(B, {
//             tag: "input",
//             type: "hidden",
//             id: "baseparams",
//             name: "baseparams",
//             value: encodeURIComponent(H)
//         });
//         JFUI.DomHelper.append(B, {
//             tag: "input",
//             type: "hidden",
//             id: "dataurl",
//             name: "dataurl",
//             value: E
//         });
//         JFUI.DomHelper.append(B, {
//             tag: "input",
//             type: "hidden",
//             id: "column",
//             name: "column",
//             value: encodeURIComponent(F)
//         });
//         JFUI.DomHelper.append(B, {
//             tag: "input",
//             type: "hidden",
//             id: "title",
//             name: "title",
//             value: encodeURIComponent(G)
//         });
//         JFUI.DomHelper.append(B, {
//             tag: "input",
//             type: "hidden",
//             id: "autosize",
//             name: "autosize",
//             value: encodeURIComponent(D === true)
//         });
//         var C = new JFUI.LoadMask(document.body,{
//             msg: "Please wait..."
//         });
//         C.show();
//         B.submit();
//         document.body.removeChild(B);
//         C.hide()
//     },
//     callExcel3: function(J, A, D, H) {
//         var E = document.createElement("iframe");
//         var B = document.createElement("form");
//         B.action = "./data/GridToExcel.svt";
//         B.method = "get";
//         var C = document.createElement("input");
//         C.name = "baseparams";
//         C.value = J;
//         var I = document.createElement("input");
//         I.name = "dataurl";
//         I.value = A;
//         var F = document.createElement("input");
//         F.name = "column";
//         F.value = D;
//         var G = document.createElement("input");
//         G.name = "title";
//         G.value = H;
//         B.appendChild(C);
//         B.appendChild(I);
//         B.appendChild(F);
//         B.appendChild(G);
//         E.appendChild(B);
//         document.body.appendChild(E);
//         B.submit()
//     },
//     reload: function(D, C, A) {
//         if (typeof (D) == "string") {
//             D = $$(D)
//         }
//         var B = D.store;
//         if (A) {
//             JFUI.apply(B.baseParams, A)
//         }
//         if (C) {
//             B.proxy.conn.url = C;
//             if (B.lastOptions && B.lastOptions.params) {
//                 B.lastOptions.params = B.baseParams
//             }
//         }
//         B.removeAll();
//         B.reload({
//             params: {
//                 start: 0
//             }
//         });
//         if (D.xtype == "editorgrid") {
//             D.modifiedData = {}
//         }
//         if (D.bottomToolbar) {
//             D.bottomToolbar.updateInfo()
//         }
//     },
//     reloadWithData: function(B, A) {
//         GRID.reload(B, null, A)
//     },
//     queryLoad: function(C, A) {
//         var B = {};
//         for (o in A) {
//             B[o] = A[o].value
//         }
//         GRID.reloadWithData(C, JFUI.applyIf(B, {
//             baseQuery: JSONUTIL.convertToString(A)
//         }))
//     },
//     queryLoadWithForm: function(E, B) {
//         var A = FORM.getFormDataMappingForQuery(B);
//         for (var D in A) {
//             var C = A[D].value;
//             if (JFUI.isDate(C) == true) {
//                 C = new Date(86400000 + C.getTime());
//                 A[D].value = new Date(C.getFullYear(),C.getMonth(),C.getDate())
//             }
//         }
//         GRID.queryLoad(E, FORM.getFormDataMappingForQuery(B))
//     },
//     load: function(C, B, E, D) {
//         if (typeof (C) == "string") {
//             C = $$(C)
//         }
//         var A = C.store;
//         if (B) {
//             A.proxy.conn.url = B;
//             if (A.lastOptions && A.lastOptions.params) {
//                 A.lastOptions.params = A.baseParams
//             }
//         }
//         E.start = 0;
//         if (D) {
//             E.callBack = D
//         }
//         A.reload({
//             params: {
//                 start: 0
//             }
//         });
//         if (C.xtype == "editorgrid") {
//             C.modifiedData = {}
//         }
//     },
//     blurQuery: function(B, D) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = B.store;
//         var C = A.baseParams;
//         C.BLURQUERY = D;
//         A.baseParams = C;
//         A.removeAll();
//         A.reload({
//             params: {
//                 start: 0
//             }
//         });
//         if (B.bottomToolbar) {
//             B.bottomToolbar.updateInfo()
//         }
//     },
//     setRowButtonDisabled: function(D, C, A) {
//         var B = $dom(D + "_" + C);
//         B.setAttribute("disabled", A);
//         if (A) {
//             B.setAttribute("onclickBak", B.getAttribute("onclick"));
//             B.removeAttribute("onclick")
//         } else {
//             B.setAttribute("onclick", B.getAttribute("onclickBak"));
//             B.removeAttribute("onclickBak")
//         }
//     },
//     setRowButtonCSS: function(D, E, C, B) {
//         if (typeof (D) == "string") {
//             D = $$(D)
//         }
//         var A = D.store.getAt(E);
//         if (A) {
//             A.set(C, B)
//         }
//     },
//     setRowButtonAllCSS: function(C, A) {
//         var B = JFUI.DomQuery.select("span[id^=" + C + "]");
//         JFUI.each(B, function(F, D, E) {
//             F.className = A
//         })
//     },
//     insertRow: function(D, F, C) {
//         if (typeof (D) == "string") {
//             D = $$(D)
//         }
//         F = F ? F : {};
//         var A = JFUI.data.Record.create([]);
//         var B = D.store;
//         var G = {};
//         var E;
//         E = new A(F);
//         C = C == "LAST" ? B.data.length : C ? parseInt(C) : 0;
//         C = C >= 0 ? C : 0;
//         if (C <= B.data.length) {
//             B.insert(C, E)
//         } else {
//             B.insert(B.data.length, E)
//         }
//     },
//     getDatas: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var C = B["store"]["data"]["items"];
//         var D = [];
//         for (var A = 0; A < C.length; A++) {
//             D[A] = C[A]["data"]
//         }
//         return D
//     },
//     removeRow: function(C, B) {
//         if (typeof (C) == "string") {
//             C = $$(C)
//         }
//         var A = C.store;
//         if (B >= 0 && B < A.getCount()) {
//             A.remove(A.getAt(B));
//             C.view.refresh()
//         }
//     },
//     removeAllRow: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         A.store.removeAll()
//     },
//     removeSelectedRow: function(D) {
//         if (typeof (D) == "string") {
//             D = $$(D)
//         }
//         var E = D.getSelectionModel();
//         var A = D.getView();
//         var B = D.getStore();
//         for (var C = A.getRows().length - 1; C >= 0; C--) {
//             if (E.isSelected(C)) {
//                 B.remove(B.getAt(C))
//             }
//         }
//         A.refresh()
//     },
//     getCurrentRowIndex: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = B.getSelectionModel().lastActive;
//         if (B.getSelectionModel().isSelected(A)) {
//             return A === false ? -1 : A
//         } else {
//             return -1
//         }
//     },
//     getCurrentRowData: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = GRID.getCurrentRowIndex(B);
//         if (A >= 0) {
//             var C = B.store.data.items[A];
//             if (C) {
//                 return C.data
//             }
//         }
//         return null
//     },
//     getCurrentRowCellData: function(B, A) {
//         if (A) {
//             var C = GRID.getCurrentRowData(B);
//             if (C) {
//                 return C[A]
//             }
//         }
//         return null
//     },
//     getCurrentRowsData: function(D) {
//         if (typeof (D) == "string") {
//             D = $$(D)
//         }
//         var H = [];
//         var E = D.getSelections();
//         var G = D.store;
//         var B;
//         for (var C = 0, A = E.length; C < A; C++) {
//             var F = E[C];
//             if ((B = G.indexOfId(F.id)) != -1) {
//                 H = H.concat(G.data.items[B].data)
//             }
//         }
//         return H
//     },
//     getCurrentRowsIndex: function(D) {
//         if (typeof (D) == "string") {
//             D = $$(D)
//         }
//         var H = [];
//         var E = D.getSelections();
//         var G = D.store;
//         var B;
//         for (var C = 0, A = E.length; C < A; C++) {
//             var F = E[C];
//             if ((B = G.indexOfId(F.id)) != -1) {
//                 H.push(B)
//             }
//         }
//         return H
//     },
//     getSelections: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         return A.getSelections()
//     },
//     getCurrentRowsCellData: function(B, F, A) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var E = [];
//         var C = B.getSelections();
//         if (F >= C.length) {
//             return undefined
//         }
//         C = C[F];
//         var D = B.store;
//         return D.data.items[D.indexOfId(C.id)].data[A]
//     },
//     getRowData: function(A, C) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         var B = A.store.data.items[C];
//         if (B) {
//             return B.data
//         }
//         return null
//     },
//     selectAll: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = B.getSelectionModel();
//         A.selectAll()
//     },
//     selectFirstRow: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = B.getSelectionModel();
//         A.selectFirstRow()
//     },
//     selectLastRow: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = B.getSelectionModel();
//         A.selectLastRow()
//     },
//     selectNext: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = B.getSelectionModel();
//         A.selectNext()
//     },
//     selectPrevious: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = B.getSelectionModel();
//         A.selectPrevious()
//     },
//     selectRange: function(C, B, D) {
//         if (typeof (C) == "string") {
//             C = $$(C)
//         }
//         if (D == null) {
//             D = B
//         }
//         var A = C.getSelectionModel();
//         A.selectRange(B, D)
//     },
//     selectRow: function(B, C) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = B.getSelectionModel();
//         A.selectRow(C)
//     },
//     selectRows: function(C, A) {
//         if (typeof (C) == "string") {
//             C = $$(C)
//         }
//         var B = C.getSelectionModel();
//         B.selectRows(A)
//     },
//     clearSelections: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = B.getSelectionModel();
//         A.clearSelections()
//     },
//     deselectRange: function(C, B, D) {
//         if (typeof (C) == "string") {
//             C = $$(C)
//         }
//         var A = C.getSelectionModel();
//         A.deselectRange(B, D)
//     },
//     deselectRow: function(B, C) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = B.getSelectionModel();
//         A.deselectRow(C)
//     },
//     setRowBackGroundColor: function(B, C, A) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         A = A ? A : "#FFFFFF";
//         B.getView().getRow(C).style.backgroundColor = A
//     },
//     setCellBackGroundColor: function(F, G, E, C) {
//         if (typeof (F) == "string") {
//             F = $$(F)
//         }
//         C = C ? C : "#FFFFFF";
//         var B = F.getView();
//         var A = F.getColumnModel();
//         var D = B.getCell(G, A.findColumnIndex(E));
//         D.style.backgroundColor = C
//     },
//     setColumnModel: function(D, B) {
//         if (typeof (D) == "string") {
//             D = $$(D)
//         }
//         if (B && B.length > 0) {
//             for (var C = 0; C < B.length; C++) {
//                 if (B[C] == "checkbox") {
//                     B[C] = new JFUI.grid.CheckboxSelectionModel({
//                         singleSelect: false
//                     })
//                 } else {
//                     if (B[C] == "number") {
//                         B[C] = new JFUI.grid.RowNumberer()
//                     }
//                 }
//             }
//             var A = new JFUI.grid.ColumnModel(B);
//             D.colModel = A;
//             D.reconfigure(D.getStore(), A)
//         }
//     },
//     insertColumn: function(D, C, E) {
//         if (typeof (D) == "string") {
//             D = $$(D)
//         }
//         var B = D.getColumnModel().config;
//         B.splice(C, 0, E);
//         var A = new JFUI.grid.ColumnModel(B);
//         D.colModel = A;
//         D.reconfigure(D.getStore(), A)
//     },
//     removeColumn: function(D, C) {
//         if (typeof (D) == "string") {
//             D = $$(D)
//         }
//         var B = D.getColumnModel().config;
//         B.splice(C, 1);
//         var A = new JFUI.grid.ColumnModel(B);
//         D.colModel = A;
//         D.reconfigure(D.getStore(), A)
//     }
// };
// FORM = {
//     setFieldDisabled: function(B, A) {
//         B = $$(B);
//         B.setDisabled(A)
//     },
//     setFieldVisible: function(B, A) {
//         B = $$(B);
//         B.setVisible(A);
//         var C = B.domContainer;
//         if (C && (C = C.firstChild)) {
//             C.style.display = A ? "" : "none"
//         }
//     },
//     addField: function(B, A, C) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         if (typeof (A) == "number") {
//             if (C.isFormField) {
//                 B.items.insert(A, C);
//                 B.doLayout()
//             }
//         } else {
//             if (C.isFormField) {
//                 B.items.add(C);
//                 B.doLayout()
//             }
//         }
//     },
//     removeField: function(A, B) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         if (B.isFormField) {
//             A.items.remove(B);
//             A.doLayout()
//         }
//     },
//     valid: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         if (A.xtype == "form") {
//             return A.form.isValid()
//         } else {
//             FORM.v = true;
//             A.items.each(function(B) {
//                 if (B.isFormField) {
//                     if (!B.validate()) {
//                         FORM.v = false;
//                         return false
//                     }
//                 } else {
//                     FORM.v = FORM.valid(B);
//                     return FORM.v
//                 }
//             });
//             return FORM.v
//         }
//     },
//     setCheckboxValue: function(D, E, B) {
//         if (typeof (D) == "string") {
//             D = $$(D)
//         }
//         if (!B) {
//             return
//         }
//         var C = {};
//         for (var A = 0; A < B.length; A++) {
//             C[B[A]] = true
//         }
//         D.items.each(function(F) {
//             if (F.isFormField && F.getName() == E) {
//                 if (C[F.value]) {
//                     F.setValue(true)
//                 } else {
//                     F.setValue(false)
//                 }
//             }
//         })
//     },
//     getCheckboxValue: function(D) {
//         var B = [];
//         var A = document.getElementsByName(D);
//         if (A) {
//             for (var C = 0; C < A.length; C++) {
//                 obj = $$(A[C].id);
//                 if (obj.getValue()) {
//                     B = B.concat(obj.value)
//                 }
//             }
//             return B
//         }
//         return null
//     },
//     getCheckboxText: function(D) {
//         var B = [];
//         var A = document.getElementsByName(D);
//         if (A) {
//             for (var C = 0; C < A.length; C++) {
//                 obj = $$(A[C].id);
//                 if (obj.getValue()) {
//                     B = B.concat(obj.boxLabel ? obj.boxLabel : obj.html)
//                 }
//             }
//             return B
//         }
//         return null
//     },
//     setRadioValue: function(A, C, B) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         A.items.each(function(D) {
//             if (D.isFormField && D.getName() == C && B == D.value) {
//                 D.setValue(true)
//             }
//         })
//     },
//     getComboText: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         if (A) {
//             return A.getRawValue()
//         } else {
//             return null
//         }
//     },
//     getRadioValue: function(C) {
//         var A = document.getElementsByName(C);
//         if (A) {
//             for (var B = 0; B < A.length; B++) {
//                 obj = $$(A[B].id);
//                 if (obj.getValue()) {
//                     return obj.value
//                 }
//             }
//         }
//         return null
//     },
//     getRadioText: function(C) {
//         var A = document.getElementsByName(C);
//         if (A) {
//             for (var B = 0; B < A.length; B++) {
//                 obj = $$(A[B].id);
//                 if (obj.getValue()) {
//                     return obj.boxLabel ? obj.boxLabel : obj.html
//                 }
//             }
//         }
//         return null
//     },
//     getDataMapping: function(B) {
//         for (var D in B) {
//             var C = $$(D);
//             if (!C) {
//                 B[D] = FORM.getFormValue(D);
//                 if (B[D] === undefined) {
//                     B[D] = null
//                 }
//             } else {
//                 if (C.vtype == "date") {
//                     var A = C.getValue();
//                     if (A instanceof Date) {
//                         B[D] = A
//                     } else {
//                         B[D] = new Date(Date.parse(A.replace(/-/g, "/")))
//                     }
//                 } else {
//                     B[D] = FORM.getFormValue(D)
//                 }
//             }
//         }
//         return B
//     },
//     getFormDataBean: function(C, D) {
//         if (typeof (C) == "string") {
//             C = $$(C)
//         }
//         var A = Seam.Component.newInstance(D);
//         if (!A) {
//             throw "当前页面没有引用实体:[" + D + "]"
//         }
//         var B = this.getFormDataMapping(C);
//         DAO.initData_Data(A, B);
//         return A
//     },
//     getFormDataMapping: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = {};
//         if (B.xtype == "form") {
//             B.items.each(function(C) {
//                 if (C.isFormField) {
//                     A[C.id] = ""
//                 }
//             })
//         }
//         return FORM.getDataMapping(A)
//     },
//     getFormDataMappingForQuery: function(B) {
//         if (typeof (B) == "string") {
//             B = $$(B)
//         }
//         var A = {};
//         if (B.xtype == "form") {
//             B.items.each(function(E) {
//                 if (E.isFormField) {
//                     var G = E.id;
//                     var C = $$(G);
//                     if (C && E.getValue()) {
//                         var D = FORM.getFormValue(G);
//                         if (C.queryLogic == "LT" && JFUI.isDate(D)) {
//                             D = new Date(86400000 + D.getTime());
//                             D = new Date(D.getFullYear(),D.getMonth(),D.getDate())
//                         }
//                         A["BASEQUERY_" + G] = {
//                             field: C.queryField ? C.queryField : G,
//                             logic: C.queryLogic ? C.queryLogic : "=",
//                             value: D,
//                             type: C.xtype
//                         }
//                     }
//                 }
//             })
//         }
//         return A
//     },
//     setDisabled: function(D, A, B) {
//         var C = $$(D);
//         if (C && C.form) {
//             C.form.items.each(function(E) {
//                 if (B && E.buttonGroupCtrl == false) {
//                     return
//                 }
//                 if (A) {
//                     E.disable()
//                 } else {
//                     E.enable()
//                 }
//             })
//         }
//     },
//     setFormValues: function(C, B) {
//         if (typeof (C) == "string") {
//             C = $$(C)
//         }
//         C.items.each(function(F) {
//             if (F.xtype == "fieldset") {
//                 FORM.setFormValues(F, B)
//             } else {
//                 var E = F.name || F.id;
//                 if (B[E] !== undefined) {
//                     FORM.setFormValue(E, B[E] == null ? "" : B[E], F.id)
//                 }
//             }
//         });
//         var D = C.findByType("combo");
//         D = D.concat(C.findByType("multicombo"));
//         D = D.concat(C.findByType("combotree"));
//         var A = 0;
//         for (A = 0; A < D.length; A++) {
//             if (D[A].id && B[D[A].id] != null) {
//                 FORM.setFormValue(D[A].id, B[D[A].id])
//             }
//         }
//         D = C.findByType("checkbox");
//         for (A = 0; A < D.length; A++) {
//             FORM.setCheckboxValue(C, D[A].name, B[D[A].name])
//         }
//         D = C.findByType("radio");
//         for (A = 0; A < D.length; A++) {
//             FORM.setRadioValue(C, D[A].name, B[D[A].name])
//         }
//     },
//     setFormValue: function(B, E, D) {
//         var F = document.getElementsByName(B)[0];
//         if (F) {
//             if (!D) {
//                 if (F.id) {
//                     D = F.id
//                 } else {
//                     D = B
//                 }
//             }
//             var C = $$(D);
//             if (C) {
//                 if (C.format) {
//                     if (E == "" || E == null || !E) {
//                         C.setValue(null)
//                     } else {
//                         if (typeof (E) == "object") {
//                             E = JFUI.util.Format.date(E, C.format)
//                         }
//                         var A = Date.parse(E.replace(/-/g, "/"));
//                         if (isNaN(A)) {
//                             C.setValue(E)
//                         } else {
//                             C.setValue(JFUI.util.Format.date(new Date(A), C.format))
//                         }
//                     }
//                 } else {
//                     C.setValue(E)
//                 }
//                 C.validate ? C.validate() : ""
//             }
//         } else {
//             var C = $$(B);
//             C.setValue(E, true);
//             C.validate ? C.validate() : ""
//         }
//     },
//     getFormValue: function(C) {
//         var G = document.getElementsByName(C);
//         if (G) {
//             if (G.length) {
//                 if (G[0].type == "checkbox") {
//                     return FORM.getCheckboxValue(C)
//                 } else {
//                     if (G[0].type == "radio") {
//                         return FORM.getRadioValue(C)
//                     } else {
//                         var F = $$(C);
//                         if (F && F.isFormField) {
//                             if (F.getJFUIValue) {
//                                 return F.getJFUIValue()
//                             } else {
//                                 return F.getValue()
//                             }
//                         } else {
//                             return G[0].value
//                         }
//                     }
//                 }
//             } else {
//                 var E = $$(C);
//                 if (E) {
//                     if (E.getJFUIValue) {
//                         return E.getJFUIValue()
//                     } else {
//                         return E.getValue()
//                     }
//                 } else {
//                     if (true) {
//                         var A = TOPWIN.document.getElementsByName(C);
//                         if (A) {
//                             var B = null;
//                             for (var D = 0; D < A.length; D++) {
//                                 obj = TOPWIN.$$(A[D].id);
//                                 if (obj.xtype == "radio") {
//                                     if (obj.getValue()) {
//                                         return obj.value
//                                     }
//                                 } else {
//                                     if (obj.xtype == "checkbox") {
//                                         if (B == null) {
//                                             B = []
//                                         }
//                                         if (obj.getValue()) {
//                                             B.push(A[D].value)
//                                         }
//                                     }
//                                 }
//                             }
//                             return B
//                         }
//                     } else {
//                         F = TOPWIN.$$(C + "_" + TOPBAR.getWindowId());
//                         if (F) {
//                             if (F.xtype == "radio") {
//                                 var A = TOPWIN.document.getElementsByName(C);
//                                 if (A) {
//                                     for (var D = 0; D < A.length; D++) {
//                                         obj = TOPWIN.$$(A[D].id);
//                                         if (obj.getValue()) {
//                                             return obj.value
//                                         }
//                                     }
//                                 }
//                                 return null
//                             } else {
//                                 if (F.xtype == "checkbox") {
//                                     var A = TOPWIN.document.getElementsByName(C);
//                                     if (A) {
//                                         var B = [];
//                                         for (var D = 0; D < A.length; D++) {
//                                             if (A[D].checked) {
//                                                 B.push(A[D].value)
//                                             }
//                                         }
//                                         return B
//                                     }
//                                 } else {
//                                     return F.getValue()
//                                 }
//                             }
//                         } else {
//                             return null
//                         }
//                     }
//                 }
//             }
//             return G.value
//         }
//         return null
//     },
//     reset: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         A.form.reset()
//     }
// };
// var DIALOG = {
//     showBrowserDialog: function(F) {
//         var D = F.width;
//         var A = F.height;
//         var C = true;
//         var E = JFUI.apply({
//             window: window,
//             url: F.url,
//             title: F.title
//         }, F.data);
//         url = "com/sunsheen/jfids/common/dialog/index.xhtml?_r=" + Math.random();
//         if (JFUI.isSafari) {
//             top.JFUI.MessageBox.show({
//                 title: "系统弹出页面",
//                 msg: "操作主页面前请先关闭弹出页面...",
//                 width: 220,
//                 closable: false
//             });
//             var B = window.showModalDialog(url, E, "dialogWidth:" + D + "px;dialogHeight:" + A + "px;center:yes;help:no;status:no;scroll:no;resizable:no");
//             if (F.callBack) {
//                 F.callBack(B)
//             }
//             top.JFUI.MessageBox.hide();
//             return B
//         } else {
//             if (C) {
//                 return window.showModalessDialog(url, E, "dialogWidth:" + D + "px;dialogHeight:" + A + "px;center:yes;help:no;status:no;scroll:no;resizable:no")
//             } else {
//                 top.JFUI.MessageBox.show({
//                     title: "系统弹出页面",
//                     msg: "操作主页面前请先关闭弹出页面...",
//                     width: 220,
//                     closable: false
//                 });
//                 var B = window.showModalDialog(url, E, "dialogWidth:" + D + "px;dialogHeight:" + A + "px;center:yes;help:no;status:no;scroll:no;resizable:no");
//                 top.JFUI.MessageBox.hide();
//                 return B
//             }
//         }
//     },
//     show: function(C) {
//         if (C.url.indexOf("?") > 0) {
//             C.url += "&_extdialog=true&_r=" + Math.random()
//         } else {
//             C.url += "?_extdialog=true&_r=" + Math.random()
//         }
//         var A = StringUtil.autoid20();
//         var B = new TOPWIN.JFUI.Window({
//             id: A,
//             parentWin: C.window,
//             data: C.data,
//             tbar: TOPWIN.Desktop ? TOPWIN.Desktop.defaultButton : [],
//             layout: "border",
//             width: C.width,
//             height: C.height,
//             minHeight: 100,
//             minWidth: 100,
//             closeAction: "close",
//             plain: true,
//             iconCls: C.iconCls ? C.iconCls : "m_msgwin",
//             title: C.title,
//             modal: true,
//             draggable: C.draggable == false ? false : true,
//             resizable: C.resizable ? true : false,
//             maximizable: C.maximizable ? true : false,
//             minimizable: C.minimizable ? true : false,
//             shim: false,
//             animCollapse: false,
//             constrainHeader: true,
//             minimize: function(F) {
//                 var D = this.viewData;
//                 if (D) {
//                     this.tbar.dom.style.display = "";
//                     this.setSize(D.width, D.height);
//                     this.setPosition(D.pos[0], D.pos[1]);
//                     delete this.viewData
//                 } else {
//                     this.tbar.dom.style.display = "none";
//                     var E = this.getSize();
//                     var G = this.getPosition();
//                     this.setWidth(255);
//                     this.setHeight(30);
//                     this.setPosition(0, 0);
//                     this.viewData = JFUI.apply({
//                         pos: G
//                     }, E)
//                 }
//             },
//             items: [{
//                 region: "center",
//                 border: false,
//                 html: "<iframe id='" + A + "_iframe' width='100%' height='100%' frameborder='0' src='" + C.url + "'></iframe>"
//             }],
//             listeners: {
//                 hide: function() {
//                     C.callBack ? C.callBack(this.closeParam) : ""
//                 },
//                 beforeclose: function() {
//                     return C.beforeClose ? C.beforeClose(this.closeParam) : true
//                 }
//             }
//         });
//         JFUI.applyIf(B, C);
//         JFUI.applyIf(B, C.param);
//         B.show()
//     },
//     getParentWindow: function() {
//         if (TOPWIN.ISBROWSERDIALOG) {
//             return TOPWIN.parentWin
//         } else {
//             var A = TOPBAR.getWindowId();
//             var B = TOPWIN.$$(A);
//             return B.parentWin
//         }
//     },
//     getParameter: function() {
//         if (TOPWIN.ISBROWSERDIALOG) {
//             return TOPWIN.dialogArguments
//         } else {
//             var A = TOPBAR.getWindowId();
//             var B = TOPWIN.$$(A);
//             return B.data
//         }
//     },
//     close: function(A) {
//         if (TOPWIN.ISBROWSERDIALOG) {
//             TOPWIN.returnValue = A;
//             TOPWIN.close()
//         } else {
//             var B = TOPBAR.getWindowId();
//             var C = TOPWIN.$$(B);
//             C.close(A)
//         }
//     }
// };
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
    uuid: function (A, B) {
        return Math.uuid(A, B)
    },
    //     convertToJson: function(str) {
    //         return eval("(" + str + ")")
    //     },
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
// var StringUtil = STRINGUTIL;
// TOPBAR = {
//     form: null,
//     buttonClick: new Function(),
//     afterButtonClick: new Function(),
//     close: function(A) {
//         if (!A) {
//             A = TOPBAR.getWindowId()
//         }
//         if (TOPWIN.Desktop) {
//             TOPWIN.$$(A).close()
//         } else {
//             TOPWIN.$$("mainPanel").remove(TOPWIN.$$(A), true)
//         }
//     },
//     getWindowId: function() {
//         if (window == TOPWIN) {
//             return TOPWIN.$$("mainPanel").activeTab.id + "_iframe"
//         }
//         try {
//             var A = window.frameElement;
//             if (A) {
//                 var D = A.id;
//                 var B = D.substring(0, D.lastIndexOf("_"));
//                 return B
//             }
//         } catch (C) {}
//         return null
//     },
//     addButton: function(E, C) {
//         if (!E) {
//             return
//         }
//         var D = TOPBAR.getWindowId();
//         var B = TOPBAR.getTopbar(D);
//         var A = B.items.items.length;
//         C = C < 0 ? "" : (C == null || C > A) ? A : C;
//         if (E == "-") {
//             B.insertButton(C, new TOPWIN.JFUI.Toolbar.Separator())
//         } else {
//             B.insertButton(C, E)
//         }
//     },
//     getTopbar: function(B) {
//         if (!B) {
//             return
//         }
//         var C;
//         if (parent.$$(B)) {
//             C = parent.$$(B)
//         } else {
//             C = TOPWIN.$$(B)
//         }
//         if (!C) {
//             return
//         }
//         var A = C.getTopToolbar();
//         return A
//     },
//     removeAll: function() {
//         var E = TOPBAR.getWindowId();
//         var B = TOPBAR.getTopbar(E);
//         if (!B) {
//             return
//         }
//         var A = 0;
//         if (TOPWIN.Desktop) {
//             A = TOPWIN.Desktop.defaultButton ? TOPWIN.Desktop.defaultButton.length : 0
//         }
//         var D = 0;
//         D = B.items.items.length;
//         for (var C = D - 1; C >= 0; C--) {
//             B.remove(C)
//         }
//     },
//     create: function(A, C) {
//         var E = TOPBAR.getWindowId();
//         var B = TOPBAR.getTopbar(E);
//         if (!B) {
//             return
//         }
//         if (A && A.length == 0) {
//             B.setVisible(false)
//         } else {
//             B.setVisible(true)
//         }
//         TOPBAR.removeAll();
//         if (C) {
//             for (var D = 0; D < C.length; D++) {
//                 if (C[D].form) {
//                     TOPBAR.form = C[D].form;
//                     FORM.setDisabled(TOPBAR.form, true, true)
//                 } else {
//                     if (C[D].group) {
//                         TOPBAR.group = C[D].group
//                     }
//                 }
//             }
//         }
//         if (A) {
//             for (var D = 0; D < A.length; D++) {
//                 if (A[D] == "-") {
//                     B.addSeparator()
//                 } else {
//                     if (A[D].id == "INSERTBTN") {
//                         A[D].disabled = typeof (window.insert) != "function";
//                         A[D].initDisabled = A[D].disabled
//                     } else {
//                         if (A[D].id == "UPDATEBTN") {
//                             A[D].disabled = typeof (window.update) != "function";
//                             A[D].initDisabled = A[D].disabled
//                         } else {
//                             if (A[D].id == "DELBTN") {
//                                 A[D].disabled = typeof (window.del) != "function";
//                                 A[D].initDisabled = A[D].disabled
//                             } else {
//                                 if (A[D].id == "PRINTBTN") {
//                                     A[D].disabled = typeof (window.doPrint) != "function";
//                                     A[D].initDisabled = A[D].disabled
//                                 }
//                             }
//                         }
//                     }
//                     if (A[D].xtype == "checkbox" || A[D].xtype == "radio") {
//                         if (!A[D].id) {
//                             A[D].id = StringUtil.autoid20()
//                         }
//                     } else {
//                         A[D].id += "_" + E
//                     }
//                     A[D].winId = E;
//                     B.add(A[D])
//                 }
//             }
//             if (TOPWIN.help && typeof (TOPWIN.help) == "function" && B) {
//                 B.addFill();
//                 B.addButton(TOPWIN.HELPBUTTON)
//             }
//         }
//         var G = TOPWIN.$$(E);
//         if (G) {
//             G.doLayout();
//             if (!TOPWIN.Desktop && !G.adjustHeight) {
//                 var F = G.getInnerHeight();
//                 G.setHeight(F);
//                 G.adjustHeight = true
//             }
//         }
//     },
//     setTopButtonDisabled: function(B, A) {
//         if (typeof (B) == "string") {
//             B = TOPWIN.$$(B + "_" + TOPBAR.getWindowId())
//         }
//         if (B) {
//             B.setDisabled(B.initDisabled || A)
//         }
//     },
//     setTopButtonTextBold: function(B, A) {
//         if (typeof (B) == "string") {
//             B = TOPWIN.$$(B + "_" + TOPBAR.getWindowId())
//         }
//         if (B) {
//             if (A) {
//                 B.setText(B.getText() + "●")
//             } else {
//                 B.setText(B.getText().replace("●", ""))
//             }
//         }
//     },
//     setTopButtonText: function(A, B) {
//         if (typeof (A) == "string") {
//             A = TOPWIN.$$(A + "_" + TOPBAR.getWindowId())
//         }
//         if (A) {
//             A.setText(B ? B : "")
//         }
//     },
//     setTopButtonIcon: function(B, A) {
//         if (typeof (B) == "string") {
//             B = TOPWIN.$$(B + "_" + TOPBAR.getWindowId())
//         }
//         if (B) {
//             B.setIconClass(A ? A : "app_fatcow_136_png")
//         }
//     },
//     insert: function(D, E, C) {
//         var B = D.winId;
//         if (TOPBAR.group == "base") {
//             var A = TOPBAR.buttonClick(D);
//             if (A === false) {
//                 return
//             }
//             TOPBAR.setTopButtonTextBold(TOPWIN.$$("INSERTBTN_" + B), true);
//             TOPBAR.setTopButtonDisabled(TOPWIN.$$("INSERTBTN_" + B), true);
//             TOPBAR.setTopButtonDisabled(TOPWIN.$$("UPDATEBTN_" + B), true);
//             TOPBAR.setTopButtonDisabled(TOPWIN.$$("SAVEBTN_" + B), false);
//             TOPBAR.setTopButtonDisabled(TOPWIN.$$("DELBTN_" + B), true);
//             TOPBAR.setTopButtonDisabled(TOPWIN.$$("CANCELBTN_" + B), false);
//             FORM.setDisabled(TOPBAR.form, false, true);
//             if (window.insert) {
//                 TOPBAR.saveFUNC = window.insert
//             }
//             TOPBAR.afterButtonClick(D)
//         } else {
//             if (TOPBAR.group == "normal") {
//                 if (window.insert) {
//                     window.insert()
//                 }
//             }
//         }
//     },
//     update: function(D, E, C) {
//         var B = D.winId;
//         if (TOPBAR.group == "base") {
//             var A = TOPBAR.buttonClick(D);
//             if (A === false) {
//                 return
//             }
//             TOPBAR.setTopButtonTextBold(TOPWIN.$$("UPDATEBTN_" + B), true);
//             TOPBAR.setTopButtonDisabled(TOPWIN.$$("INSERTBTN_" + B), true);
//             TOPBAR.setTopButtonDisabled(TOPWIN.$$("UPDATEBTN_" + B), true);
//             TOPBAR.setTopButtonDisabled(TOPWIN.$$("SAVEBTN_" + B), false);
//             TOPBAR.setTopButtonDisabled(TOPWIN.$$("CANCELBTN_" + B), false);
//             TOPBAR.setTopButtonDisabled(TOPWIN.$$("DELBTN_" + B), true);
//             FORM.setDisabled(TOPBAR.form, false, true);
//             if (window.update) {
//                 TOPBAR.saveFUNC = window.update
//             }
//             TOPBAR.afterButtonClick(D)
//         } else {
//             if (TOPBAR.group == "normal") {
//                 if (window.update) {
//                     window.update()
//                 }
//             }
//         }
//     },
//     save: function(B, C, A) {
//         TOPBAR.buttonClick(B);
//         if (TOPBAR.saveFUNC) {
//             TOPBAR.saveFUNC()
//         }
//         TOPBAR.afterButtonClick(B)
//     },
//     del: function(C, D, B) {
//         var A = TOPBAR.buttonClick(C);
//         if (A === false) {
//             return
//         }
//         if (window.del) {
//             window.del()
//         }
//         TOPBAR.afterButtonClick(C)
//     },
//     cancel: function(D, E, C) {
//         var A = TOPBAR.buttonClick(D);
//         if (A === false) {
//             return
//         }
//         var B = "";
//         if (D) {
//             B = D.winId
//         } else {
//             B = TOPBAR.getWindowId()
//         }
//         TOPBAR.setTopButtonTextBold(TOPWIN.$$("INSERTBTN_" + B), false);
//         TOPBAR.setTopButtonTextBold(TOPWIN.$$("UPDATEBTN_" + B), false);
//         TOPBAR.setTopButtonDisabled(TOPWIN.$$("INSERTBTN_" + B), false);
//         TOPBAR.setTopButtonDisabled(TOPWIN.$$("UPDATEBTN_" + B), false);
//         TOPBAR.setTopButtonDisabled(TOPWIN.$$("SAVEBTN_" + B), true);
//         TOPBAR.setTopButtonDisabled(TOPWIN.$$("CANCELBTN_" + B), true);
//         TOPBAR.setTopButtonDisabled(TOPWIN.$$("DELBTN_" + B), false);
//         FORM.setDisabled(TOPBAR.form, true, true);
//         TOPBAR.afterButtonClick(D)
//     },
//     refresh: function(C) {
//         var A = TOPBAR.buttonClick(C);
//         if (A === false) {
//             return
//         }
//         var B = "";
//         if (C) {
//             B = C.winId
//         } else {
//             B = TOPBAR.getWindowId()
//         }
//         TOPBAR.setTopButtonDisabled(TOPWIN.$$("REFRESHBTN_" + B), true);
//         window.location.reload()
//     },
//     print: function() {
//         if (window.doPrint) {
//             window.doPrint()
//         }
//     },
//     createModule: function(B) {
//         var A = this.activeTab;
//         B.closable = true;
//         B.parentIframeId = TOPBAR.getWindowId();
//         var C = $$(B.id);
//         var D = B.src;
//         var E = B.id;
//         if (D && E) {
//             if (D.indexOf("?") > 0) {
//                 B.src = D + "&_MODULE_ID=" + E
//             } else {
//                 B.src = D + "?_MODULE_ID=" + E
//             }
//             if (C) {
//                 C.show();
//                 return
//             }
//             if (B.iconCls) {
//                 B.iconCls = "x-tree-node-leaf-icon " + B.iconCls
//             } else {
//                 B.iconCls = "x-tree-node-leaf-icon"
//             }
//             var C = TOPWIN.$$("mainPanel").add(B);
//             C.show()
//         } else {
//             tip("打开模块时src及id均不能为空！")
//         }
//     },
//     getParentModuleWindowId: function() {
//         var B = TOPWIN.$$(TOPBAR.getWindowId()).parentIframeId;
//         if (B) {
//             var A = TOPWIN.$$(B);
//             if (A) {
//                 return TOPWIN.$$(B).iframeid
//             } else {
//                 return B
//             }
//         }
//         return null
//     },
//     getParentModuleWindow: function() {
//         var A = TOPBAR.getParentModuleWindowId();
//         if (A) {
//             return TOPWIN.$dom(A).contentWindow
//         }
//         return null
//     },
//     getCmpFromParentModule: function(B) {
//         var A = TOPBAR.getParentModuleWindow();
//         if (A) {
//             return A.$$(B)
//         }
//         return null
//     },
//     getFormValue: function(A) {
//         return TOPWIN.FORM.getFormValue(A + "_" + TOPBAR.getWindowId())
//     },
//     setActiveTab: function(A) {
//         if (A === null || A === undefined) {
//             return
//         }
//         var B = TOPWIN.$$("mainPanel");
//         if (typeof (A) == "string") {
//             if (B.items) {
//                 B.items.each(function(C) {
//                     if (C.getId() == A) {
//                         B.setActiveTab(C)
//                     }
//                 }, this)
//             }
//         } else {
//             B.setActiveTab(B.items.get(A))
//         }
//     }
// };
// SERVER = {
//     callProcedure: function(A, B, D) {
//         var C = {
//             data: B,
//             callBack: D
//         };
//         C.component = "AjaxControler";
//         C.method = "callProc";
//         if (A != null) {
//             C.data["sqlid"] = A;
//             SERVER.call(C)
//         } else {
//             alert("SERVER.callProcedure参数不正确")
//         }
//     },
//     callProcedure$: function(A, B, D) {
//         var C = {
//             data: B,
//             callBack: D
//         };
//         C.component = "AjaxControler";
//         C.method = "callProcA";
//         if (A != null) {
//             C.data["sqlid"] = A;
//             SERVER.call(C)
//         } else {
//             alert("SERVER.callProcedure参数不正确")
//         }
//     },
//     callProc: function(A) {
//         A.component = "AjaxControler";
//         A.method = "callProc";
//         return SERVER.call(A)
//     },
//     getListLogic: function(A, B, D) {
//         var C = {
//             data: B,
//             callBack: callBack
//         };
//         C.component = "AjaxControler";
//         C.method = "getList";
//         if (A != null) {
//             C.data["sqlid"] = A;
//             SERVER.call(C)
//         } else {
//             alert("SERVER.getListLogic参数不正确")
//         }
//         return SERVER.call(C)
//     },
//     getListLogic$: function(A, B, D) {
//         var C = {
//             data: B,
//             callBack: callBack
//         };
//         C.component = "AjaxControler";
//         C.method = "getListA";
//         if (A != null) {
//             C.data["sqlid"] = A;
//             SERVER.call(C)
//         } else {
//             alert("SERVER.getListLogic$参数不正确")
//         }
//         return SERVER.call(C)
//     },
//     getList: function(A) {
//         if (A.sqlid && A.data) {
//             A.data["sqlid"] = A.sqlid;
//             delete A.sqlid
//         }
//         A.component = "AjaxControler";
//         A.method = "getList";
//         return SERVER.call(A)
//     },
//     getMap: function(A) {
//         if (A.sqlid && A.data) {
//             A.data["sqlid"] = A.sqlid;
//             delete A.sqlid
//         }
//         A.component = "AjaxControler";
//         A.method = "getMap";
//         return SERVER.call(A)
//     },
//     getMapWithParam: function(A) {
//         A.component = "AjaxControler";
//         A.method = "getMapWithParam";
//         A.data = [A.sqlid, A.data];
//         return SERVER.call(A)
//     },
//     callProc$: function(A) {
//         A.component = "AjaxControler";
//         A.method = "callProcA";
//         return SERVER.call(A)
//     },
//     getList$: function(A) {
//         if (A.sqlid && A.data) {
//             A.data["sqlid"] = A.sqlid;
//             delete A.sqlid
//         }
//         A.component = "AjaxControler";
//         A.method = "getListA";
//         return SERVER.call(A)
//     },
//     getMap$: function(A) {
//         if (A.sqlid && A.data) {
//             A.data["sqlid"] = A.sqlid;
//             delete A.sqlid
//         }
//         A.component = "AjaxControler";
//         A.method = "getMapA";
//         return SERVER.call(A)
//     },
//     callService: function(A) {
//         A.data = A.data ? A.data : {};
//         A.data.component = A.component;
//         A.component = "AjaxControler";
//         A.method = "callService";
//         if (typeof (A.data) != "object") {
//             console.log("调用服务只能传入Json参数");
//             return
//         }
//         return SERVER.call(A)
//     },
//     call: function(D) {
//         var A = [];
//         if (!D.data) {
//             D.data = []
//         }
//         if (typeof (D.data) != "object") {
//             A = [D.data]
//         } else {
//             if (D.data != null && D.data != undefined) {
//                 if (!JFUI.isArray(D.data)) {
//                     if (D.data.beanName) {
//                         if (D.data.type == "data") {
//                             D.data = DAO.initData_Data(Seam.Component.newInstance(D.data.beanName), D.data.data)
//                         } else {
//                             D.data = DAO.initData_Form(Seam.Component.newInstance(D.data.beanName))
//                         }
//                     } else {
//                         if (JFUI.isArray(D.data)) {
//                             D.data = BASE.convertArrayToList(D.data)
//                         } else {
//                             if (!D.data.constructor.__name) {
//                                 D.data = BASE.convertJsonToMap(D.data)
//                             } else {}
//                         }
//                     }
//                     A = [D.data]
//                 } else {
//                     for (var B = 0; B < D.data.length; B++) {
//                         if (D.data[B].beanName) {
//                             if (D.data[B].type == "data") {
//                                 D.data[B] = DAO.initData_Data(Seam.Component.newInstance(D.data[B].beanName), D.data[B].data)
//                             } else {
//                                 D.data[B] = DAO.initData_Form(Seam.Component.newInstance(D.data[B].beanName))
//                             }
//                         } else {
//                             if (JFUI.isArray(D.data[B])) {
//                                 D.data[B] = BASE.convertArrayToList(D.data[B])
//                             } else {
//                                 if (D.data[B]instanceof Date) {
//                                     D.data[B] = D.data[B]
//                                 } else {
//                                     if (typeof (D.data[B]) == "object") {
//                                         if (!D.data[B].constructor.__name) {
//                                             D.data[B] = BASE.convertJsonToMap(D.data[B])
//                                         }
//                                     } else {
//                                         D.data[B] = D.data[B]
//                                     }
//                                 }
//                             }
//                         }
//                         A = D.data
//                     }
//                 }
//             }
//         }
//         if (D.async === false) {
//             A.push(function(E) {
//                 if (E == "WebRemote.NoSessionException") {
//                     SYSTEM.toLogin();
//                     return
//                 }
//                 if (D.callBack != null) {
//                     D.callBack(E)
//                 }
//             });
//             var C = Seam.Component.getInstance(D.component);
//             C.async = false;
//             return C[D.method].apply(C, A)
//         } else {
//             A.push(function(E) {
//                 if (E == "WebRemote.NoSessionException") {
//                     SYSTEM.toLogin();
//                     return
//                 }
//                 if (D.callBack != null) {
//                     D.callBack(E)
//                 }
//             });
//             var C = Seam.Component.getInstance(D.component);
//             C[D.method].apply(C, A)
//         }
//     }
// };
// DAO = {
//     createBean: function(A) {
//         return Seam.Component.newInstance(A)
//     },
//     initData: function(C) {
//         if (JFUI.isArray(C)) {
//             var A = [];
//             for (var B = 0; B < C.length; B++) {
//                 if (JFUI.isArray(C[B])) {
//                     A.push(DAO.initData(C[B]))
//                 } else {
//                     if (typeof (C[B]) == "object") {
//                         if (array[B]instanceof HashMap) {
//                             A.push(C[B])
//                         } else {
//                             A.push(DAO.initData(C[B]))
//                         }
//                     } else {
//                         A.push(array[B])
//                     }
//                 }
//             }
//             return A
//         } else {
//             if (typeof (C) == "object") {
//                 if (C instanceof HashMap) {
//                     return C
//                 } else {
//                     if (paramArr.type == "data") {
//                         beans[index] = DAO.initData_Data(Seam.Component.newInstance(C.beanName), C.data)
//                     } else {
//                         beans[index] = DAO.initData_Form(Seam.Component.newInstance(C.beanName))
//                     }
//                 }
//             } else {
//                 A.push(array[B])
//             }
//         }
//     },
//     initData_Form: function(A) {
//         if (typeof (A) == "string") {
//             A = DAO.createBean(A)
//         }
//         var D = Seam.Component.getMetadata(A);
//         for (var B in A) {
//             if (B.indexOf("set") == 0 && typeof (A[B]) == "function") {
//                 n = B.substring(3);
//                 n = n.substring(0, 1).toLowerCase() + n.substring(1);
//                 var E = "";
//                 for (var C = 0; C < D.length; C++) {
//                     if (n == D[C].field) {
//                         E = D[C].type;
//                         break
//                     }
//                 }
//                 var F = FORM.getFormValue(n);
//                 if (F == undefined) {
//                     continue
//                 }
//                 if (E == "date") {
//                     if (F != "") {
//                         if (F instanceof Date) {
//                             A[B](F)
//                         } else {
//                             A[B](new Date(F.replace(/-/ig, "/")))
//                         }
//                     }
//                 } else {
//                     if (E == "number") {
//                         if (F != "") {
//                             A[B](F)
//                         }
//                     } else {
//                         A[B](F)
//                     }
//                 }
//             }
//         }
//         return A
//     },
//     initData_Data: function(A, F) {
//         if (typeof (A) == "string") {
//             A = DAO.createBean(A)
//         }
//         if (!F) {
//             throw "初始化数据参数非法：[" + F + "]"
//         }
//         var D = Seam.Component.getMetadata(A);
//         for (var B in A) {
//             if (B.indexOf("set") == 0 && typeof (A[B]) == "function") {
//                 n = B.substring(3).toLowerCase();
//                 var E = "";
//                 for (var C = 0; C < D.length; C++) {
//                     if (n == D[C].field) {
//                         E = D[C].type;
//                         break
//                     }
//                 }
//                 if (F[n] && F[n].beanName) {
//                     if (F[n].type == "data") {
//                         A[B](DAO.initData_Data(Seam.Component.newInstance(F[n].beanName), F[n].data))
//                     } else {
//                         A[B](DAO.initData_Form(Seam.Component.newInstance(F[n].beanName)))
//                     }
//                 } else {
//                     if (F && F[n] != undefined && F[n] !== "") {
//                         if (E == "date" && typeof (F[n].getFullYear) !== "function") {
//                             if (F[n] != "") {
//                                 if (F[n]instanceof Date) {
//                                     A[B](F[n])
//                                 } else {
//                                     A[B](new Date(F[n].replace(/-/ig, "/")))
//                                 }
//                             }
//                         } else {
//                             A[B](F[n])
//                         }
//                     } else {
//                         A[B](null)
//                     }
//                 }
//             }
//         }
//         return A
//     },
//     init: function(H, D) {
//         var G = [];
//         var B = [];
//         if (Object.prototype.toString.apply(H) === "[object Array]") {
//             for (var C = 0; C < H.length; C++) {
//                 if (H[C].beanName) {
//                     var F = new Seam.Remoting.Map();
//                     F.put("mode", H[C].mode);
//                     F.put("ignoreFields", H[C].ignoreFields);
//                     F.put("includeFields", H[C].includeFields);
//                     G[C] = F;
//                     if (H[C].type == "data") {
//                         B[C] = DAO.initData_Data(Seam.Component.newInstance(H[C].beanName), H[C].data)
//                     } else {
//                         B[C] = DAO.initData_Form(Seam.Component.newInstance(H[C].beanName));
//                         if (H[C].dataCallBack) {
//                             B[C] = H[C].dataCallBack(B[C])
//                         }
//                     }
//                 } else {
//                     if (H[C].sqlid) {
//                         var E = Seam.Component.newInstance("MapEntity");
//                         var F = BASE.convertJsonToMap(H[C].data);
//                         F.put("SQLID", H[C].sqlid);
//                         E.setData(F);
//                         B[C] = E
//                     } else {
//                         tip("参数不全，程序未执行");
//                         return
//                     }
//                 }
//             }
//         } else {
//             var G = [];
//             var A = null;
//             if (H.beanName) {
//                 var F = new Seam.Remoting.Map();
//                 F.put("mode", H.mode);
//                 F.put("ignoreFields", H.ignoreFields);
//                 F.put("includeFields", H.includeFields);
//                 G[0] = F;
//                 if (H.type == "data") {
//                     B[0] = DAO.initData_Data(Seam.Component.newInstance(H.beanName), H.data)
//                 } else {
//                     if (H.sqlid) {
//                         var E = Seam.Component.newInstance("MapEntity");
//                         var F = BASE.convertJsonToMap(H.data);
//                         F.put("SQLID", H.sqlid);
//                         E.setData(F);
//                         B[0] = E
//                     } else {
//                         B[0] = DAO.initData_Form(Seam.Component.newInstance(H.beanName));
//                         if (H.dataCallBack) {
//                             B[0] = H.dataCallBack(B[0])
//                         }
//                     }
//                 }
//             } else {
//                 tip("参数不全，程序未执行");
//                 return
//             }
//         }
//         return [G, B]
//     },
//     save: function(C, B) {
//         var A = DAO.init(C, B);
//         if (A) {
//             Seam.Component.getInstance("CommonDao").save(A[0], A[1], function(D) {
//                 if (B) {
//                     B(D)
//                 }
//                 TOPBAR.cancel()
//             })
//         }
//     },
//     insert: function(C, B) {
//         var A = DAO.init(C, B);
//         if (A) {
//             Seam.Component.getInstance("CommonDao").insert(A[0], A[1], function(D) {
//                 if (B) {
//                     B(D)
//                 }
//                 TOPBAR.cancel()
//             })
//         }
//     },
//     update: function(C, B) {
//         var A = DAO.init(C, B);
//         if (A) {
//             Seam.Component.getInstance("CommonDao").update(A[0], A[1], function(D) {
//                 if (B) {
//                     B(D)
//                 }
//                 TOPBAR.cancel()
//             })
//         }
//     },
//     del: function(C, B) {
//         var A = DAO.init(C, B);
//         if (A) {
//             Seam.Component.getInstance("CommonDao").del(A[0], A[1], function(D) {
//                 if (B) {
//                     B(D)
//                 }
//                 TOPBAR.cancel()
//             })
//         }
//     },
//     saveJson$: function(B, A) {
//         DAO.doSaveJson("saveA", B, A)
//     },
//     saveJson: function(B, A) {
//         DAO.doSaveJson("save", B, A)
//     },
//     doSaveJson: function(I, F, D) {
//         var C = [];
//         if (Object.prototype.toString.apply(F) === "[object Array]") {
//             for (var G = 0; G < F.length; G++) {
//                 var H = F[G].data;
//                 if (Object.prototype.toString.apply(H) === "[object Array]") {
//                     for (var E = 0; E < H.length; E++) {
//                         var B = Seam.Component.newInstance("MapEntity");
//                         C.push(B);
//                         var A = BASE.convertJsonToMap(H[E]);
//                         A.put("SQLID", H.sqlid);
//                         B.setData(A)
//                     }
//                 } else {
//                     var B = Seam.Component.newInstance("MapEntity");
//                     C.push(B);
//                     var A = BASE.convertJsonToMap(H);
//                     A.put("SQLID", F[G].sqlid);
//                     B.setData(A)
//                 }
//             }
//         } else {
//             var H = F.data;
//             if (Object.prototype.toString.apply(H) === "[object Array]") {
//                 for (var E = 0; E < H.length; E++) {
//                     var B = Seam.Component.newInstance("MapEntity");
//                     var A = BASE.convertJsonToMap(H[E]);
//                     A.put("SQLID", F.sqlid);
//                     B.setData(A);
//                     C.push(B)
//                 }
//             } else {
//                 var B = Seam.Component.newInstance("MapEntity");
//                 C.push(B);
//                 var A = BASE.convertJsonToMap(F.data);
//                 A.put("SQLID", F.sqlid);
//                 B.setData(A)
//             }
//         }
//         Seam.Component.getInstance("CommonDao")[I]([], C, function(J) {
//             if (D) {
//                 D(J)
//             }
//             TOPBAR.cancel()
//         })
//     }
// };
// FILE = {
//     dialog: null,
//     button: null,
//     param: {},
//     createDialog: function(B) {
//         var A = new JFUI.ux.UploadDialog.Dialog({
//             id: "FILEUPLOADWINDOW",
//             url: "FileUpload.svt?r=" + Math.random(),
//             uploadedFiles: [],
//             permitted_extensions: B.fileType ? B.fileType : [],
//             maxCount: B.maxCount ? B.maxCount : -1,
//             currentCount: B.currentCount ? B.currentCount : 0,
//             saveType: B.saveType,
//             component: B.component ? B.component : undefined,
//             pathConfig: B.pathConfig ? B.pathConfig : "DemoConfig.demoPath",
//             reset_on_hide: false,
//             allow_close_on_upload: true,
//             upload_autostart: false,
//             post_var_name: "file",
//             modal: true,
//             base_params: {
//                 action: "uploadfile",
//                 resptype: "json",
//                 saveType: B.saveType,
//                 component: B.component ? B.component : undefined,
//                 pathConfig: B.pathConfig ? B.pathConfig : "DemoConfig.demoPath"
//             }
//         });
//         A.on("uploadcomplete", B.callBack);
//         A.on("uploadcanceled", function() {
//             console.log("cancel")
//         });
//         return A
//     },
//     getDialog: function() {
//         var A = FILE.dialog;
//         var B = FILE.param;
//         if (!A) {
//             JFUI.destroy(A)
//         }
//         A = FILE.createDialog(B);
//         FILE.dialog = A;
//         return A
//     },
//     onUploadSuccess: function(C, B, D, A) {
//         var E = B.split(/\/|\\/);
//         if (E.length == 1) {
//             B = E[0]
//         } else {
//             B = E.pop()
//         }
//         file_list_tpl.append("file-list", {
//             name: B
//         })
//     },
//     fileUpload: function(A) {
//         FILE.param = A;
//         FILE.getDialog().show(A.srcElement ? A.srcElement.getEl() : undefined)
//     },
//     fileDownload: function(C) {
//         if (!C.serverFileName) {
//             alert("param中没有设置serverFileName");
//             return
//         }
//         if (!C.localFileName) {
//             alert("param中没有设置localFileName");
//             return
//         }
//         if (!JFUI.fly("hiddenIframeFordownLoad")) {
//             JFUI.DomHelper.append(document.body, {
//                 tag: "iframe",
//                 id: "hiddenIframeFordownLoad",
//                 name: "hiddenIframeFordownLoad",
//                 style: "display:none"
//             })
//         }
//         var A = JFUI.DomHelper.append(document.body, {
//             tag: "form",
//             method: "post",
//             target: "hiddenIframeFordownLoad",
//             action: "FileDownServlet.svt",
//             style: "position: absolute; left: -100px; top: -100px; width: 100px; height: 100px"
//         });
//         if (C["data"] && typeof (C["data"]) == "object") {
//             C["data"] = encodeURIComponent(JSONUTIL.convertToString(C["data"]).replace(/\n/ig, ""))
//         }
//         for (var B in C) {
//             JFUI.DomHelper.append(A, {
//                 tag: "input",
//                 type: "hidden",
//                 name: B,
//                 value: C[B]
//             })
//         }
//         A.submit();
//         document.body.removeChild(A)
//     },
//     removeFile: function() {
//         alert(123)
//     }
// };
// JFUI.onReady(function() {
//     JFUI.getBody().on("mousedown", function() {
//         var D = window;
//         if (D === TOPWIN) {
//             return
//         }
//         while (true) {
//             if (D.parent === TOPWIN) {
//                 break
//             }
//             D = D.parent
//         }
//         var C = D.TOPBAR.getWindowId();
//         if (C) {
//             var B = TOPWIN.$$(C);
//             if (B && B.toFront) {
//                 B.toFront()
//             }
//         }
//     });
//     try {
//         window.tip = TOPWIN.tipCreator
//     } catch (A) {
//         window.tip = window.tipCreator
//     }
// });
// var URLFUN = {
//     getParameter: function(C) {
//         var B = location.href;
//         var E = B.substring(B.indexOf("?") + 1, B.length).split("&");
//         var A = {};
//         for (var D = 0; j = E[D]; D++) {
//             A[j.substring(0, j.indexOf("="))] = j.substring(j.indexOf("=") + 1, j.length)
//         }
//         var F = A[C];
//         if (typeof (F) == "undefined") {
//             return ""
//         } else {
//             return F
//         }
//         return F
//     },
//     paramToJson: function(B) {
//         var G = {};
//         var A = [];
//         var E = ""
//           , F = "";
//         var D = B.substring(B.indexOf("?") + 1, B.length).split("&");
//         for (var C = 0; C < D.length; C++) {
//             A = D[C].split("=");
//             E = A[0];
//             F = A[1];
//             G[E] = F
//         }
//         return G
//     }
// };
// var SCRIPT = {
//     js: {},
//     getHttpRequest: function() {
//         if (window.XMLHttpRequest) {
//             return new XMLHttpRequest()
//         } else {
//             if (window.ActiveXObject) {
//                 return new ActiveXObject("MsXml2.XmlHttp")
//             }
//         }
//     },
//     importJs: function(A) {
//         if (!this.js[A]) {
//             JFUI.Ajax.request({
//                 url: A,
//                 sync: true,
//                 success: function(C, B) {
//                     SCRIPT.loadJs(A, C.responseText)
//                 }
//             })
//         }
//     },
//     loadJs: function(A, D) {
//         if (D != null) {
//             var C = document.getElementsByTagName("HEAD").item(0);
//             var B = document.createElement("script");
//             B.language = "javascript";
//             B.type = "text/javascript";
//             B.defer = true;
//             B.text = D;
//             C.appendChild(B);
//             this.js[A] = true
//         }
//     }
// };
// var ARRAYUTIL = {
//     concat: function(B, A) {
//         return B.concat(A)
//     },
//     join: function(B, A) {
//         return B.join(A)
//     },
//     pop: function(A) {
//         return A.pop()
//     },
//     push: function(B, A) {
//         return B.push(A)
//     },
//     toString: function(A) {
//         return A.toString()
//     }
// };
// var PRINT = {
//     task: [],
//     printExcel: function(B) {
//         var A = new JFUI.data.Store({
//             proxy: new JFUI.data.ScriptTagProxy({
//                 url: "http://localhost:14560/printurlexcel|" + encodeURIComponent(document.getElementsByTagName("base")[0].href + B.path + "|" + B.paper + (B.orientation ? "|" + B.orientation : "") + "|")
//             })
//         });
//         A.load({})
//     },
//     printWord: function(B) {
//         var A = new JFUI.data.Store({
//             proxy: new JFUI.data.ScriptTagProxy({
//                 url: "http://localhost:14560/printurlword|" + encodeURIComponent(document.getElementsByTagName("base")[0].href + B.path + "|" + B.paper + (B.orientation ? "|" + B.orientation : "") + "|")
//             })
//         });
//         A.load({})
//     },
//     sendNextTask: function() {
//         if (this.task.length > 0) {
//             var A = new JFUI.data.Store({
//                 proxy: new JFUI.data.ScriptTagProxy({
//                     url: this.task[0]
//                 })
//             });
//             A.load({});
//             this.task.shift()
//         }
//     },
//     addPrintTask: function(B) {
//         var A = "";
//         if (B.type == "printurlexcel") {
//             A = "task-printurlexcel"
//         }
//         PRINT.task.push("http://localhost:14560/" + A + "|" + encodeURIComponent(document.getElementsByTagName("base")[0].href + B.path + "|" + B.paper + (B.orientation ? "|" + B.orientation : "") + "|"))
//     },
//     executeAllTask: function() {
//         PRINT.sendNextTask()
//     },
//     printPanel: function(B) {
//         PRINT.start = true;
//         if (!B) {
//             B = {}
//         }
//         var C = PRINTDIV.getPos(B.panelid);
//         var A = new JFUI.data.Store({
//             proxy: new JFUI.data.ScriptTagProxy({
//                 url: "http://localhost:14560/printdiv|" + encodeURIComponent(document.getElementsByTagName("base")[0].href + B.path + "|" + B.paper + (B.orientation ? "|" + B.orientation : "") + "|" + C + "|")
//             })
//         });
//         A.load({
//             callback: function(E, D, F) {
//                 if (PRINT.start) {
//                     tip("保存失败")
//                 } else {
//                     tip("保存成功")
//                 }
//             },
//             scope: this
//         });
//         setTimeout("if(PRINT.start){tip('保存失败');}else{tip('保存成功,成功保存至：'+PRINT.result)}", 1000)
//     }
// };
// var LOCALE = {
//     changeLocale: function(C, A) {
//         var B = {
//             component: "Locale",
//             method: "setLanguage",
//             data: [C],
//             async: false,
//             callBack: A === true ? function(D) {
//                 window.location.reload()
//             }
//             : null
//         };
//         SERVER.call(B)
//     },
//     get: function(B, A) {
//         var C = {
//             component: "Locale",
//             method: "get",
//             data: modelId,
//             callBack: r === true ? function(D) {
//                 window.location.reload()
//             }
//             : null
//         };
//         SERVER.call(C)
//     },
//     getWithJSON: function(A) {
//         var B = {
//             component: "Locale",
//             method: "get",
//             data: [modelId, textId],
//             callBack: r === true ? function(C) {
//                 window.location.reload()
//             }
//             : null
//         };
//         SERVER.call(B)
//     }
// };
// var PANEL = {
//     expand: function(A) {
//         A = $$(A);
//         A.expand()
//     },
//     collapse: function(A) {
//         if (typeof (A) == "string") {
//             A = $$(A)
//         }
//         A.collapse()
//     },
//     TOOLBAR: {
//         add: function(B, E, D) {
//             B = $$$(B);
//             if (!E) {
//                 return
//             }
//             var C = B.getTopToolbar();
//             var A = C.items.items.length;
//             D = D < 0 ? "" : (D == null || D > A) ? A : D;
//             if (E == "-") {
//                 C.add(D, new TOPWIN.JFUI.Toolbar.Separator())
//             } else {
//                 C.add(D, E)
//             }
//         }
//     },

//     BUTTON:{
//         setDisabled:(id,isdisabled)=>{
//             const button = $$(id);
//             button.setDisabled(isdisabled)
//         }
//     }
// };



// var TOPWIN = function() {
//     var A = null;
//     A = parent;
//     while (true) {
//         if (window == top) {
//             return window
//         }
//         if (parent.$$ && parent.$$(TOPBAR.getWindowId())) {
//             return parent
//         }
//         var C = A;
//         A = A.parent;
//         try {
//             if (A === top) {
//                 if (A.JFUI) {
//                     return A
//                 } else {
//                     return C
//                 }
//             }
//         } catch (B) {
//             return C
//         }
//     }
// }();
// document.addEventListener("drop", function(A) {
//     A.preventDefault()
// });
// document.addEventListener("dragleave", function(A) {
//     A.preventDefault()
// });
// document.addEventListener("dragenter", function(A) {
//     A.preventDefault()
// });
// document.addEventListener("dragover", function(A) {
//     A.preventDefault()
// })


//Create By JFUI Engine ver 3.0.1 2019-09-18 09:25:20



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
        const tree = _$(tree);
        tree.reload(id)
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
        window.Modal.info({ content: A, onOk: B });
    },
    error: function (A, B) {
        window.Modal.error({ content: A, onOk: B });
    },
    success: function (A, B) {
        window.Modal.success({ content: A, onOk: B });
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
}



var HKDAS = {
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
        grid.setState({ data: data },()=>{
            grid.props.onafteredit&&grid.props.onafteredit()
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
        grid.removeRow(rowIndex)
    },
    setRowData: function (gridId, rowIndex, data) {
        const grid = _$(gridId);
        let gridData = grid.state.data
        try {
            gridData[rowIndex] = data
        } catch (e) {

        }
        grid.setState({ data: gridData },()=>{
            grid.props.onafteredit&&grid.props.onafteredit()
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
    insertRow: function (gridId, data,index) {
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
        rowKey = rowKey?rowKey:'id'
        if(data&&data.length>0){
            grid.setState({selectedRowKeys:[data[0][rowKey]]})
        }
        
    },
    getCurrentRowsCellData: function (gridId,selectRowIndex,dataIndex) {
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        if(selectRowIndex<selectedRowKeys.length){
            let key = selectedRowKeys[selectRowIndex]
            let item = data.find(item=>item[rowKey]==key)
            return item[dataIndex]
        }else{
            return null
        }
    },
    getDatas: function (gridId) {
        const grid = _$(gridId);
       return grid.state.data
    },
    selectAll: function (gridId){
        const grid = _$(gridId);
        let { data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        if(data){
            let selectedRowKeys = data.map(item=>item[rowKey])
            grid.setState({selectedRowKeys})
        }
        
    },
    getSelections: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        let arr = []
        selectedRowKeys.forEach(key=>{
            let d = data.find(item=>item[rowKey]==key)
            d&&arr.push(d)
        })
        return arr
    },
    deselectRow: function (gridId,rowIndex) {
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        let arr = []
        let row = data[rowIndex]
        if(row){
            grid.setState({selectedRowKeys:selectedRowKeys.filter(item=>item!=row[rowKey])})
        }
    },
    removeSelectedRow: function(gridId){
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        selectedRowKeys.forEach(item=>{
            let index = data.findIndex(d=>d[rowKey]==item)
            if(index>=0){
                data.splice(index,1)
            }
        })
        grid.setState({data})

    },
    removeAllRow: function (gridId) {
        const grid = _$(gridId);
        grid.setState({data:[]})
    },
    removeRow: function (gridId, rowIndex) {
        const grid = _$(gridId);
        let data = grid.state.data
        data.splice(rowIndex,1)
        grid.setState({data})
    },
    getCurrentRowIndex: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        return data.findIndex(item=>item[rowKey]==selectedRowKeys[0])
    },
    getCurrentRowsIndex: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        return selectedRowKeys.map(key=>data.findIndex(item=>item[rowKey]==key))
    },
    selectNext: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        if(selectedRowKeys.length==1){
            let index = data.findIndex(item=>item[rowKey]==selectedRowKeys[0])
            let next = data[index+1]
            if(next){
                grid.setState({selectedRowKeys:[next[rowKey]]})
            }
        }else{
            let min = -1
            selectedRowKeys.forEach(key=>{

                let index = data.findIndex(item=>item[rowKey]==key)
                if(index>-1){
                    if(min==-1){
                        min = index
                    }
                }else if(index<min){
                    min = index
                }
            })
            if(min>-1){
                grid.setState({selectedRowKeys:[data[min+1][rowKey]]})
            }
        }
    },
    selectPrevious: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        if(selectedRowKeys.length==1){
            let index = data.findIndex(item=>item[rowKey]==selectedRowKeys[0])
            let next = data[index-1]
            if(next){
                grid.setState({selectedRowKeys:[next[rowKey]]})
            }
        }else{
            let min = -1
            selectedRowKeys.forEach(key=>{

                let index = data.findIndex(item=>item[rowKey]==key)
                if(index>-1){
                    if(min==-1){
                        min = index
                    }
                }else if(index<min){
                    min = index
                }
            })
            if(min>0){
                grid.setState({selectedRowKeys:[data[min-1][rowKey]]})
            }
        }
    },
    selectLastRow: function (gridId) {
        const grid = _$(gridId);
        let { data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        grid.setState({selectedRowKeys:[data[data.length-1][rowKey]]})
    },
    getCurrentRowData: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        return data.find(item=>item[rowKey]==selectedRowKeys[0])
    },
    getCurrentRowsData: function (gridId) {
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        return selectedRowKeys.map(key=>data.find(item=>item[rowKey]==key))
    },
    clearSelections: function (gridId) {
        const grid = _$(gridId);
        grid.setState({selectedRowKeys:[]})
    },
    getRowData: function (gridId, rowIndex) {
        const grid = _$(gridId);
        let data = grid.state.data
        return data[rowIndex]    
    },
    selectRange: function (gridId, startRowIndex, endRowIndex) {
        const grid = _$(gridId);
        let { data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        let selectedRowKeys = []
        for(let i=startRowIndex;i<=endRowIndex;i++){
            selectedRowKeys.push(data[i][rowKey])
        }
        grid.setState({selectedRowKeys})
    },
    getCurrentRowCellData:function(gridId, dataIndex) {
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        let key = selectedRowKeys[0]
        if(key){
            let row = data.find(item=>item[rowKey]==key)
            if(row){
                return row[dataIndex]
            }
        }
        return null
    },
    selectRows:function(gridId, indexArr){
        const grid = _$(gridId);
        let { data,rowKey} = grid.state
        let selectedRowKeys = []
        rowKey = rowKey?rowKey:'id'
        indexArr.forEach(index=>{
            let key = data[index][rowKey]
            selectedRowKeys.push(key)
        })
        grid.setState({selectedRowKeys})
    },
    selectRow:function(gridId, index){
        const grid = _$(gridId);
        let { data,rowKey} = grid.state
        let selectedRowKeys = []
        rowKey = rowKey?rowKey:'id'
        let key = data[index][rowKey]
        selectedRowKeys.push(key)
        grid.setState({selectedRowKeys})
    },
    deselectRange: function (gridId, startRowIndex, endRowIndex) {
        const grid = _$(gridId);
        let { selectedRowKeys,data,rowKey} = grid.state
        rowKey = rowKey?rowKey:'id'
        let keys = selectedRowKeys.filter(key=>{
            let index = data.findIndex(item=>item[rowKey]==key)
           return index!=-1&&(index<startRowIndex||index>endRowIndex)
        })
        grid.setState({selectedRowKeys:keys})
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
    setOption: (chartId,option) => {
        const echarts = _$(chartId);
        return echarts.setOption(option)
    },
    dispose: (chartId) => {
        const echarts = _$(chartId);
        return echarts.dispose()
    },
    reload: (chartId,url,data) => {
        const echarts = _$(chartId);
        return echarts.reload(url,data)
    },
}

var TRANSFER = {
    getTargetKeys:(transferId)=>{
        const transfer = _$(transferId);
        return transfer.state.targetKeys
    },
    getTargetDatas:(transferId)=>{
        const transfer = _$(transferId);
        let targetKeys = transfer.state.targetKeys
        const data = transfer.state.data?transfer.state.data:[]
        return targetKeys.map(key=>{
            let item = data.find(d=>d.key=key)
            return item
        })
    },
}