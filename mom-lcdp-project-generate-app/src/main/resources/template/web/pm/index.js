import React, { useState, useEffect } from 'react';
import styles from './todoPage.less'
import { Input, Tabs, message, Button, Spin, Space, Modal, Tree, Form, Table } from 'antd';
import {
    CheckOutlined, RollbackOutlined,
    PictureOutlined, StepBackwardOutlined,
    FastBackwardOutlined, LockOutlined,
    UnlockOutlined, TeamOutlined,
    FileOutlined, ReloadOutlined,
    CloseOutlined
} from '@ant-design/icons';
import {
    getToDoTree
} from '@/services/ip'
import axios from 'axios';
const { TreeNode } = Tree;
export default function TodoPage() {
    const [checkid, setcheckid] = useState('');
    const [checkdata, setcheckdata] = useState({});
    const [pageCode, setPageCode] = useState('');
    const [treeData, setTreeData] = useState([]);
    const [bizStateName, setbizStateName] = useState('');
    const [modalType, setModalType] = useState('');
    const [modalTree, setModalTree] = useState([]);
    const [modalTable, setModalTable] = useState([
       
    ]);
    const [selectedRowKeys, setSelectedRowKeys] = useState([]);

    useEffect(() => {
        getTodoTree();
    }, [])
    const items = [
        {
            key: '0',
            label: '待领取',
            children: null,
        },
        {
            key: '1',
            label: '进行中',
            children: null,
        },
        {
            key: '2',
            label: '已完成',
            children: null,
        },
        {
            key: '3',
            label: '委托任务',
            children: null,
        }
    ];
    const modalColumns = [
        {
            title: 'id',
            dataIndex: 'ID'
        },
        {
            title: '名称',
            dataIndex: 'name',
        },
        {
            title: '类型',
            dataIndex: 'type',
        },
    ];

    const getParams = (paramstr) => {
        let str = paramstr.substring(1)
        let strArr = str.split('&')
        let params = {}
        strArr.forEach(item => {
            let paramArr = item.split('=')

            params[paramArr[0]] = paramArr[1]
        })

        return params
    }
    const getTodoTree = () => {
        let params = getParams(window.location.search);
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
            let resData = res.data ? res.data : [];
            setTreeData(resData);
        }).catch(e => {
            // 处理错误
            console.error("请求失败:", e);
        });

    }
    const onChange = (key) => {
        if(key==1){
            getTodoTree()
        }else{
            setTreeData([])
        }
        console.log(key);
    };
    const flowchart = () => {
        if (checkid) {
            const httpAddress = `http://gateway.das.sunsheen.cn/das-pm/pm/image/instance/${checkid}/svg?menu=1`;
            Modal.info({
                title: '作业流',
                icon: null,
                width: 1200,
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
            message.error('请选择任务');
        }
    }
    const complete = () => {
        if (checkid) {
            let params = getParams(window.location.search);
            let sessionId = params.sessionId || '';
            let url = `http://gateway.das.sunsheen.cn/das-pm/workflow/job/finish/${checkdata.id}`

            // 发送跨域请求
            axios.post(url,{}, {
                headers: {
                    'Content-Type': 'application/json',
                    'Das-Access-Token': `${sessionId}`
                }
            }).then(res => {
                // 处理响应
                console.log(res.data);
                if (res.data.status == 1) {
                    message.success(res.data.msg);
                    getTodoTree();
                } else {
                    message.error(res.data.msg)
                }
            }).catch(e => {
                // 处理错误
                console.error("请求失败:", e);
            });

        } else {
            message.error('请选择任务');
        }
    }
    const getUrl = (id) => {
        if (id) {
            let params = getParams(window.location.search);
            let sessionId = params.sessionId || '';
            let url = `http://gateway.das.sunsheen.cn/das-pm/workflow/task/${id}/real-url`
            // 发送跨域请求
            axios.get(url, {
                headers: {
                    'Content-Type': 'application/json',
                    'Das-Access-Token': `${sessionId}`
                }
            }).then(res => {
                // 处理响应
                console.log(res.data);
                if (res.data.status == 1) {
                    setPageCode(res.data.data)
                } else {
                    message.error(res.data.msg)
                }
            }).catch(e => {
                // 处理错误
                console.error("请求失败:", e);
            });

        } else {
            message.error('请选择任务');
        }
    }
    const toStart = () => {
        if (checkid) {
            let params = getParams(window.location.search);
            let sessionId = params.sessionId || '';
            let url = `http://gateway.das.sunsheen.cn/das-pm/workflow/job/root/${checkdata.id}`

            // 发送跨域请求
            axios.post(url,{},{
                headers: {
                    'Content-Type': 'application/json',
                    'Das-Access-Token': `${sessionId}`
                }
            }).then(res => {
                // 处理响应
                console.log(res.data);
                if (res.data.status == 1) {
                    message.success(res.data.msg);
                    getTodoTree();
                } else {
                    message.error(res.data.msg)
                }
            }).catch(e => {
                // 处理错误
                console.error("请求失败:", e);
            });

        } else {
            message.error('请选择任务');
        }
    }
    const handleSelect = (selectedKeys, info) => {
        const { selected, node, nativeEvent } = info;
        console.log("Selected node's data:", node.data);
        let data = node.data ? node.data : {};
        if (data.id) {
            getUrl(data.id)
        }
        if (data.instanceId) {
            setcheckid(data.instanceId);
            setcheckdata(data);
        }
        if (data.bizStateName) {
            setbizStateName(data.bizStateName);
        }
        if (data.instanceId) {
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
    const showModal = () => {
        setModalType(true);
    }
    const handleOk = () => {
        setModalType(false);
    }
    const handleCancel = () => {
        setModalType(false);
    }
    const onSearch = (values) => {
        console.log(values);
    }
    const handleModalSelect = (values) => {
        console.log(values);
    }
    const rowSelection = {
        selectedRowKeys,
        onChange: (selectedRowKeys, selectedRows) => {
            setSelectedRowKeys(selectedRowKeys);
        },
        getCheckboxProps: (record) => ({
            disabled: record.name === 'Disabled User',
            // Column configuration not to be checked
            name: record.name,
        }),
    };
    return (
        <div className={styles.content}>
            <div className={styles.top}>
                <Space>
                    <Button icon={<PictureOutlined />} onClick={() => flowchart()}>查看流程图</Button>
                    {(bizStateName == '正常' || bizStateName == '回收' || bizStateName == '拒绝' || bizStateName == '待确认' || bizStateName == '待办') &&
                        <Button icon={<FastBackwardOutlined />} onClick={() => toStart()}>回退到发起人</Button>
                    }
                    {(bizStateName == '正常' || bizStateName == '回收' || bizStateName == '拒绝' || bizStateName == '待确认' || bizStateName == '待办') &&
                        <Button icon={<StepBackwardOutlined />}>回退到上一步</Button>
                    }
                    {(bizStateName == '正常' || bizStateName == '回收') &&
                        <Button icon={<LockOutlined />}>锁定</Button>
                    }
                    {(bizStateName == '正常' || bizStateName == '回收') &&
                        <Button icon={<UnlockOutlined />}>解锁</Button>
                    }
                    {(bizStateName == '正常' || bizStateName == '回收' || bizStateName == '拒绝' || bizStateName == '待确认' || bizStateName == '待办') &&
                        <Button icon={<CheckOutlined />} onClick={() => complete()}>完成</Button>
                    }
                    {(bizStateName == '正常' || bizStateName == '回收' || bizStateName == '拒绝') &&
                        <Button icon={<FileOutlined />} onClick={() => { showModal() }}>待办</Button>
                    }
                    {(bizStateName == '正常' || bizStateName == '回收' || bizStateName == '拒绝') &&
                        <Button icon={<TeamOutlined />} onClick={() => { showModal() }}>协办</Button>
                    }
                    {(bizStateName == '待确认' || bizStateName == '待确认') &&
                        <Button icon={<ReloadOutlined />}>重做</Button>
                    }
                    {(bizStateName == '待办') &&
                        <Button icon={<CloseOutlined />}>拒绝</Button>
                    }
                    {(bizStateName == '重做' || bizStateName == '协办') &&
                        <Button icon={<RollbackOutlined />}>转确认</Button>
                    }
                    {(bizStateName == '异常') &&
                        <Button icon={<ReloadOutlined />}>重新执行</Button>
                    }
                </Space>
            </div>
            <div className={styles.bottom}>
                <div className={styles.bottomleft}>
                    <Tabs defaultActiveKey="1" items={items} onChange={onChange} />
                    <div className={styles.treeBox}>
                        <Tree showLine defaultExpandedKeys={['1']} onSelect={handleSelect}>
                            {renderTreeNodes(treeData)}
                        </Tree>
                    </div>
                </div>
                <div className={styles.bottomRight}>
                    {pageCode ?
                        <iframe id="content" style={{ width: '100%', height: '100%', border: 'hidden' }} src={`/renderPage#CJ_${pageCode}`}></iframe>
                        : <div style={{ width: '100%', height: '100%', background: '#C0C0C0', color: '#FFFFFF' }}></div>
                    }
                </div>
            </div>
            {
                <Modal
                    title={'选择用户或角色'}
                    open={modalType}
                    onOk={handleOk}
                    onCancel={handleCancel}
                    maskClosable={false}
                    destroyOnClose={true}
                    width={900}
                >
                    <>
                        <Form
                            name="modalform"
                            layout="inline"
                            onFinish={onSearch}
                        >
                            <Form.Item name="name" label="名称">
                                <Input />
                            </Form.Item>
                            <Form.Item name="id" label="ID">
                                <Input />
                            </Form.Item>
                            <Form.Item>
                                <Button type="primary" htmlType="submit">
                                    查询
                                </Button>
                            </Form.Item>
                        </Form>
                        <div className={styles.modalBottom}>
                            <div className={styles.modalBottomLeft}>
                                <div className={styles.title}>参与者树</div>
                                <Tree showLine defaultExpandedKeys={['1']} onSelect={handleModalSelect}>
                                    {renderTreeNodes(modalTree)}
                                </Tree>
                            </div>
                            <div className={styles.modalBottomRight}>
                            <div className={styles.title}>数据列表</div>
                                <Table
                                    rowSelection={{
                                        type: 'radio',
                                        ...rowSelection,
                                    }}
                                    columns={modalColumns}
                                    dataSource={modalTable}
                                    size={'small'}
                                    pagination={{
                                        pageSize:5
                                    }}
                                />
                            </div>
                        </div>
                    </>
                </Modal>
            }

        </div>
    )

}
