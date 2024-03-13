import React, { useState, useEffect } from 'react';
import styles from './todoPage.less'
import { Input, Tabs, message, Button, Spin, Space, Modal, Tree } from 'antd';
import { CheckOutlined, RollbackOutlined, PictureOutlined } from '@ant-design/icons';
import {
    getToDoTree
} from '@/services/ip'
import axios from 'axios';
const { TreeNode } = Tree;
export default function TodoPage() {
    const [checkid, setcheckid] = useState('');
    const [pageCode, setPageCode] = useState('');
    const [treeData, setTreeData] = useState(
        [
            {
                "name": "正常",
                "checkbox": false,
                "checked": false,
                "cls": "forum",
                "expanded": false,
                "iconCls": "app_folder_png",
                "id": "root0",
                "leaf": false,
                "text": "正常 <span class='hkwf_todo_count' style='color:#f00'>[1]</span>",
                "uiProvider": "",
                "pageTotal": null,
                "itemTotal": null,
                "data": null,
                "children": [
                    {
                        "name": "11.06测试20240312153046",
                        "checkbox": false,
                        "checked": false,
                        "cls": "forum",
                        "expanded": false,
                        "iconCls": "office_table_edit_png",
                        "id": "root0[c49b66c259a74fbd9d57886017ab17e5]",
                        "leaf": true,
                        "text": "<span class='hkwf_running_text'>11.06测试20240312153046</span> [node_9]",
                        "uiProvider": "",
                        "pageTotal": 0,
                        "itemTotal": null,
                        "data": {
                            "id": "c49b66c259a74fbd9d57886017ab17e5",
                            "instanceId": "8e517a1ca0e64a9882d867742eb54798",
                            "jobId": "d0df2fb9b7924db99deb7fdebd5133a5",
                            "jobKey": "HKFlow_node_9",
                            "jobName": "node_9",
                            "jobDesc": "11.06测试20240312153046",
                            "creator": "10001",
                            "creatorName": "管理员",
                            "assignee": "10001",
                            "assigneeName": "管理员",
                            "actionUrl": "PG_XQMC",
                            "startTime": "2024-03-12 15:30:46",
                            "endTime": null,
                            "memo": null,
                            "type": 0,
                            "typeName": null,
                            "currentState": 2,
                            "bizState": 0,
                            "priority": null,
                            "assistant": null,
                            "assistantName": null,
                            "allowAgent": 1,
                            "decisionResult": 0,
                            "extend": null,
                            "parent": null,
                            "participants": null,
                            "parameters": null,
                            "comment": null,
                            "currentStateName": "正在运行",
                            "bizStateName": "正常"
                        },
                        "children": null
                    }
                ]
            },
            {
                "name": "异常",
                "checkbox": false,
                "checked": false,
                "cls": "forum",
                "expanded": false,
                "iconCls": "app_folder_png",
                "id": "root1",
                "leaf": true,
                "text": "异常 <span class='hkwf_todo_count' style='color:#f00'>[0]</span>",
                "uiProvider": "",
                "pageTotal": null,
                "itemTotal": null,
                "data": null,
                "children": null
            },
            {
                "name": "回收",
                "checkbox": false,
                "checked": false,
                "cls": "forum",
                "expanded": false,
                "iconCls": "app_folder_png",
                "id": "root2",
                "leaf": true,
                "text": "回收 <span class='hkwf_todo_count' style='color:#f00'>[0]</span>",
                "uiProvider": "",
                "pageTotal": null,
                "itemTotal": null,
                "data": null,
                "children": null
            },
            {
                "name": "拒绝",
                "checkbox": false,
                "checked": false,
                "cls": "forum",
                "expanded": false,
                "iconCls": "app_folder_png",
                "id": "root3",
                "leaf": true,
                "text": "拒绝 <span class='hkwf_todo_count' style='color:#f00'>[0]</span>",
                "uiProvider": "",
                "pageTotal": null,
                "itemTotal": null,
                "data": null,
                "children": null
            },
            {
                "name": "待确认",
                "checkbox": false,
                "checked": false,
                "cls": "forum",
                "expanded": false,
                "iconCls": "app_folder_png",
                "id": "root4",
                "leaf": true,
                "text": "待确认 <span class='hkwf_todo_count' style='color:#f00'>[0]</span>",
                "uiProvider": "",
                "pageTotal": null,
                "itemTotal": null,
                "data": null,
                "children": null
            },
            {
                "name": "代办",
                "checkbox": false,
                "checked": false,
                "cls": "forum",
                "expanded": false,
                "iconCls": "app_folder_png",
                "id": "root5",
                "leaf": true,
                "text": "代办 <span class='hkwf_todo_count' style='color:#f00'>[0]</span>",
                "uiProvider": "",
                "pageTotal": null,
                "itemTotal": null,
                "data": null,
                "children": null
            }

        ]
    )
    useEffect(() => {
        getTodoTree();
    }, [])
    const items = [
        {
            key: '1',
            label: '正在进行',
            children: null,
        },
        {
            key: '2',
            label: '待领取',
            children: null,
        },
        {
            key: '3',
            label: '已完成',
            children: null,
        }
    ];
    const getParams = (paramstr) => {
        let str = paramstr.split('?')[1]
        let strArr = str.split('&')
        let params = {}
        strArr.forEach(item => {
            let paramArr = item.split('=')

            params[paramArr[0]] = paramArr[1]
        })

        return params
    }
    const getTodoTree = () => {
        let params = getParams(window.location.href);
        let sessionId = params.sessionId || '';
        let url = getToDoTree ? getToDoTree : 'http://gateway.das.sunsheen.cn/das-pm/workflow/task/tree/running'
        // 发送跨域请求
        axios.get(url, {
            headers: {
                'Content-Type': 'application/json',
                'Das-Access-Token': `${sessionId}`
            }
        }).then(res => {
            // 处理响应
            console.log(res.data);
            setTreeData(res.data.data);
        }).catch(e => {
            // 处理错误
            console.error("请求失败:", e);
        });

    }
    const onChange = (key) => {
        console.log(key);
    };
    const flowchart = () => {
        if (checkid) {
            const httpAddress = `http://gateway.das.sunsheen.cn/das-pm/pm/image/${checkid}/svg?menu=1`;
            Modal.info({
                title: '作业流',
                icon: null,
                width: 800,
                content: (
                    <iframe
                        title={'作业流'}
                        width="100%"
                        height={"500px"}
                        src={httpAddress}
                        frameBorder={0}
                    />
                )
            });
        } else {
            message.error('请选择流程');
        }
    }
    const handleSelect = (selectedKeys, info) => {
        const { selected, node, nativeEvent } = info;
        console.log("Selected node's data:", node.data);
        let data = node.data?node.data:{};
        if(data.actionUrl){
            setPageCode(data.actionUrl)
        }
        if(data.instanceId){
            setcheckid(data.instanceId);
        }
      };
    const CustomNode = ({ name }) => {
        return (
            <div dangerouslySetInnerHTML={{ __html: name }} />
        );
    };
    const renderTreeNodes = (data) =>
        data.map((node) => (
            <TreeNode 
                title={<CustomNode name={node.text} />} 
                key={node.id}
                data={node.data}
                selectable={!node.children}
            >
                {node.children && renderTreeNodes(node.children)}
            </TreeNode>
        ));
    return (
        <div className={styles.content}>
            <div className={styles.top}>
                <Space>
                    {/* <Button icon={<CheckOutlined />}>完成</Button>
                    <Button icon={<RollbackOutlined />}>回退</Button> */}
                    <Button icon={<PictureOutlined />} onClick={() => flowchart()}>查看流程图</Button>
                </Space>
            </div>
            <div className={styles.bottom}>
                <div className={styles.bottomleft}>
                    <Tabs defaultActiveKey="1" items={items} onChange={onChange} />
                    <Tree showLine defaultExpandedKeys={['1']} onSelect={handleSelect}>
                        {renderTreeNodes(treeData)}
                    </Tree>
                </div>
                <div className={styles.bottomRight}>
                    {pageCode?
                    <iframe id="content" style={{ width: '100%', height: '100%', border: 'hidden' }} src={`./#/${pageCode}?isEmbed=true`}></iframe>
                        :<div style={{width:'100%',height:'100%',background:'#C0C0C0',color:'#FFFFFF'}}></div>
                }
                </div>
            </div>

        </div>
    )

}
