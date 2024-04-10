import React, { useState, useEffect } from 'react';
import './todoPage.css'
import { Input, Tabs, message, Button, Spin, Space, Modal, Tree, Form, Table } from 'antd';
import {
	CheckOutlined, RollbackOutlined,
	PictureOutlined, StepBackwardOutlined,
	FastBackwardOutlined, LockOutlined,
	UnlockOutlined, TeamOutlined,
	FileOutlined, ReloadOutlined,
	CloseOutlined
} from '@ant-design/icons';

import axios from 'axios';
const { TreeNode } = Tree;
const { TextArea } = Input;
export default function TodoPage() {
	const [checkid, setcheckid] = useState('');
	const [checkdata, setcheckdata] = useState({});
	const [pageCode, setPageCode] = useState('');
	const [treeData, setTreeData] = useState([]);
	const [bizStateName, setbizStateName] = useState('');
	const [modalType, setModalType] = useState('');
	const [modalTree, setModalTree] = useState([]);
	const [modalTable, setModalTable] = useState([]);
	const [buttonType, setButtonType] = useState('')
	const [selectedRowKeys, setSelectedRowKeys] = useState([]);
	const [expandedKeys, setExpandedKeys] = useState([]);
	//审批意见
	const [approvalVisible, setApprovalVisible] = useState(false);
	const [approvalText, setApprovalText] = useState('');

	const [tabActiveKey, setTabActiveKey] = useState('running');
	useEffect(() => {
		getTree();
	}, [])
	const items = [
		{
			key: 'unclaimed',
			label: '待领取',
			children: null,
		},
		{
			key: 'running',
			label: '进行中',
			children: null,
		},
		{
			key: 'finish',
			label: '已完成',
			children: null,
		},
		{
			key: 'entrust',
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

	const handleExpand = (expandedKeys) => {
		setExpandedKeys(expandedKeys);
	};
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
	//进行中
	const getTree = (key) => {
		let params = getParams(window.location.search);
		let sessionId = params.sessionId || '';
		let activeType = key ? key : tabActiveKey;
		let url = `${gateway.das.sunsheen.cn}/workflow/task/tree/${activeType}`
		// if(activeType == 'unclaimed'){
		//     url =  `${gateway.das.sunsheen.cn}/workflow/task/${activeType}`
		// }
		// 发送跨域请求
		axios.get(url, {
			headers: {
				'Content-Type': 'application/json',
				// 'Das-Access-Token': `${sessionId}`
			}
		}).then(res => {
			// 处理响应
			console.log(res.data);
			let resData = res.data ? res.data : [];
			setTreeData(resData);
		}).catch(e => {
			// 处理错误
			console.error("请求失败:", e);
			setTreeData([]);
		});

	}
	const tabOnChange = (key) => {
		setTabActiveKey(key);
		getTree(key)
		console.log(key);
	};
	const flowchart = () => {
		if (checkid) {
			const httpAddress = `${gateway.das.sunsheen.cn}/pm/image/instance/${checkid}/svg?menu=1`;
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
			let url = `${gateway.das.sunsheen.cn}/workflow/job/finish/${checkdata.id}`

			// 发送跨域请求
			axios.post(url, {
				comment: approvalText
			}, {
				headers: {
					'Content-Type': 'application/json',
					// 'Das-Access-Token': `${sessionId}`
				}
			}).then(res => {
				// 处理响应
				console.log(res.data);
				if (res.data.status == 1) {
					message.success(res.data.msg);
					getTree();
				} else {
					message.error(res.data.msg)
				}
				setApprovalText('')
			}).catch(e => {
				// 处理错误
				console.error("请求失败:", e);
				setApprovalText('')
			});

		} else {
			message.error('请选择任务');
		}
	}
	const getUrl = (id) => {
		if (id) {
			let params = getParams(window.location.search);
			let sessionId = params.sessionId || '';
			let url = `${gateway.das.sunsheen.cn}/workflow/task/${id}/real-url`
			// 发送跨域请求
			axios.get(url, {
				headers: {
					'Content-Type': 'application/json',
					// 'Das-Access-Token': `${sessionId}`
				}
			}).then(res => {
				// 处理响应
				console.log(res.data);
				if (res.data.status == 1) {
					setPageCode("")
					setPageCode(res.data.data)
				} else {
					setPageCode('')
					message.error(res.data.msg)
				}
			}).catch(e => {
				// 处理错误
				setPageCode('')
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
			let url = `${gateway.das.sunsheen.cn}/workflow/job/root/${checkdata.id}`

			// 发送跨域请求
			axios.post(url, {}, {
				headers: {
					'Content-Type': 'application/json',
					// 'Das-Access-Token': `${sessionId}`
				}
			}).then(res => {
				// 处理响应
				console.log(res.data);
				if (res.data.status == 1) {
					message.success(res.data.msg);
					getTree();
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
	const toPre = () => {
		if (checkid) {
			let params = getParams(window.location.search);
			let sessionId = params.sessionId || '';
			let url = `${gateway.das.sunsheen.cn}/workflow/job/back/${checkdata.id}`

			// 发送跨域请求
			axios.post(url, {}, {
				headers: {
					'Content-Type': 'application/json',
					// 'Das-Access-Token': `${sessionId}`
				}
			}).then(res => {
				// 处理响应
				console.log(res.data);
				if (res.data.status == 1) {
					message.success(res.data.msg);
					getTree();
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
		if (node.children && node.children.length > 0) {
			const key = selectedKeys[0];
			const index = expandedKeys.indexOf(key);
			if (index > -1) {
				setExpandedKeys(expandedKeys.filter(k => k !== key));
			} else {
				setExpandedKeys([...expandedKeys, key]);
			}
		} else {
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
			// selectable={!node.children}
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

	const handleApprovalOk = () => {
		console.log('Approval Text:', approvalText);
		if (buttonType == 'complete') {
			complete()
		}
		setApprovalVisible(false);
	};

	const handleApprovalCancel = () => {
		setApprovalVisible(false);
		setApprovalText('')
	};

	const handleOpenApprovalModal = () => {
		setApprovalVisible(true);
		setButtonType('complete')
	};

	return (
		<div className={'content'}>
			<div className={'top'}>
				<Space>
					<Button icon={<PictureOutlined />} onClick={() => flowchart()}>查看流程图</Button>
					{(bizStateName == '正常' || bizStateName == '回收' || bizStateName == '拒绝' || bizStateName == '待确认' || bizStateName == '待办') &&
						<Button icon={<FastBackwardOutlined />} onClick={() => toStart()}>回退到发起人</Button>
					}
					{(bizStateName == '正常' || bizStateName == '回收' || bizStateName == '拒绝' || bizStateName == '待确认' || bizStateName == '待办') &&
						<Button icon={<StepBackwardOutlined />} onClick={() => toPre()}>回退到上一步</Button>
					}
					{(bizStateName == '正常' || bizStateName == '回收') &&
						<Button icon={<LockOutlined />}>锁定</Button>
					}
					{(bizStateName == '正常' || bizStateName == '回收') &&
						<Button icon={<UnlockOutlined />}>解锁</Button>
					}
					{(bizStateName == '正常' || bizStateName == '回收' || bizStateName == '拒绝' || bizStateName == '待确认' || bizStateName == '待办') &&
						<Button icon={<CheckOutlined />} onClick={() => handleOpenApprovalModal()}>完成</Button>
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
			<div className={'bottom'}>
				<div className={'bottomleft'}>
					<Tabs defaultActiveKey="running" activeKey={tabActiveKey} items={items} onChange={tabOnChange} />
					<div className={'treeBox'}>
						<Tree showLine defaultExpandedKeys={['1']} onSelect={handleSelect} expandedKeys={expandedKeys} onExpand={handleExpand}>
							{renderTreeNodes(treeData)}
						</Tree>
					</div>
				</div>
				<div className={'bottomRight'}>
					{pageCode ?
						<iframe id="content" style={{ width: '100%', height: '100%', border: 'hidden' }} src={`/renderPage#${pageCode}`}></iframe>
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
						<div className={'modalBottom'}>
							<div className={'modalBottomLeft'}>
								<div className={'title'}>参与者树</div>
								<Tree showLine defaultExpandedKeys={['1']} onSelect={handleModalSelect}>
									{renderTreeNodes(modalTree)}
								</Tree>
							</div>
							<div className={'modalBottomRight'}>
								<div className={'title'}>数据列表</div>
								<Table
									rowSelection={{
										type: 'radio',
										...rowSelection,
									}}
									columns={modalColumns}
									dataSource={modalTable}
									size={'small'}
									pagination={{
										pageSize: 5
									}}
								/>
							</div>
						</div>
					</>
				</Modal>
			}
			<Modal
				title="审批意见"
				open={approvalVisible}
				onOk={handleApprovalOk}
				onCancel={handleApprovalCancel}
			>
				<TextArea
					value={approvalText}
					onChange={e => setApprovalText(e.target.value)}
					placeholder="请填写你的审批意见"
					autoSize={{ minRows: 3, maxRows: 6 }}
				/>
			</Modal>
		</div>
	)

}
