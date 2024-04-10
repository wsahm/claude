import React, { useEffect, useState } from 'react';
import PropTypes from 'prop-types';
import { Link, withRouter } from 'ice';
import { Nav } from '@alifd/next';
import { asideMenuConfig } from '../../menuConfig';
import { getIamJwtpayload, getIamGroupTree } from '../../../../server';

const { SubNav } = Nav;
const NavItem = Nav.Item;

// function getNavMenuItems(menusData) {
//   if (!menusData) {
//     return [];
//   }

//   return menusData
//     .filter(item => item.name && !item.hideInMenu)
//     .map((item, index) => getSubMenuOrItem(item, index));
// }

// function getSubMenuOrItem(item, index) {
//   if (item.children && item.children.some(child => child.name)) {
//     const childrenItems = getNavMenuItems(item.children);

//     if (childrenItems && childrenItems.length > 0) {
//       const subNav = (
//         <SubNav key={index} icon={item.icon} label={item.name}>
//           {childrenItems}
//         </SubNav>
//       );
//       return subNav;
//     }

//     return null;
//   }

//   const navItem = (
//     <NavItem key={item.key} icon={item.icon}>
//       <Link to={item.link}>{item.name}</Link>
//     </NavItem>
//   );
//   return navItem;
// }

const Navigation = (props, context) => {
	const { location } = props;
	const { pathname } = location;
	const { isCollapse } = context;

	const [menuData, setMenuData] = useState([]);

	/**
		 * 从iam获取当前工程左侧菜单树
		 */
	const getMenuSyncData = () => {
		getIamJwtpayload().then((res) => {
			if (res.status === 200 && res?.data?.data) {
				let data = res.data.data;
				if (props.setUser && data.user) {
					props.setUser(data.user);
				} else {
					let user = {};
					user.account = data.account;
					user.name = data.name;
					user.sourceId = data.sourceId;
					props.setUser(user);
				}
				getIamGroupTree({ account: data.account, sourceId: data.sourceId, projectKey: localStorage.getItem("projectKey") }).then((res) => {
					if (res.status === 200 && res.data && res.data.data) {
						let data = res.data.data;
						let tmpData = getPm();
						data.push(tmpData);
						setMenuData(data);
					} else {
						setMenuData([])
					}
				})
			} else {
				setMenuData([])
			}
		})
	}

	/**
	 * 增加PM相关
	 */
	const getPm = () => {
		let tmpData = {};
		tmpData.id = "pm";
		tmpData.name = "业务流程";
		tmpData.code = "pm";
		tmpData.permissions = [];
		let tmpPermissions = {};
		tmpPermissions.id = "todo";
		tmpPermissions.resource = "todo";
		tmpPermissions.code = "todo";
		tmpPermissions.name = "任务待办";
		tmpData.permissions.push(tmpPermissions);
		return tmpData;
	}


	useEffect(() => {
		getMenuSyncData();
	}, [])

	const getNavMenuItems = (menuData) => {
		if (!menuData) {
			return [];
		}
		// 获取iam当前工程的菜单权限配置
		return menuData.map((item, index) => getSubMenuOrItem(item, index));
	}

	const getSubMenuOrItem = (item, index) => {
		if (item.permissions && item.permissions.some(child => child.name)) {
			const childrenItems = getNavMenuItems(item.permissions);

			if (childrenItems && childrenItems.length > 0) {
				const subNav = (
					<SubNav key={item.id} icon={item.icon} label={item.name}>
						{childrenItems}
					</SubNav>
				);
				return subNav;
			}

			return null;
		}

		const navItem = (
			<NavItem key={item.id} icon={item.icon}>
				<Link to={item.resource}>{item.name}</Link>
			</NavItem>
		);
		return navItem;
	}

	return (
		<Nav
			selectedKeys={[pathname]}
			defaultSelectedKeys={[pathname]}
			embeddable
			openMode="single"
			iconOnly={isCollapse}
			hasArrow={false}
			mode={isCollapse ? 'popup' : 'inline'}
		>
			{getNavMenuItems(menuData)}
		</Nav>
	);
};

Navigation.contextTypes = {
	isCollapse: PropTypes.bool,
};
const PageNav = withRouter(Navigation);
export default PageNav;
