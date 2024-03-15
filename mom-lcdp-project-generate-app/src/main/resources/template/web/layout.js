import React, { Fragment, useEffect, useState } from 'react';
import { Shell, ConfigProvider } from '@alifd/next';
import { Avatar, Dropdown } from 'antd';
import { UserOutlined } from '@ant-design/icons';
import PageNav from './components/PageNav';
import Logo from './components/Logo';
import Footer from './components/Footer';
import { sysName } from './menuConfig';

localStorage.setItem("projectKey", sysName);

const handleLogout = () => {
  localStorage.removeItem("das-access-token");
  window.location.href = "./#/login";
}

const items = [
  {
    key: 'logout',
    label: (
      <a onClick={handleLogout}>
        注销登录
      </a>
    ),
  }
];

(function () {
  const throttle = function (type, name, obj = window) {
    let running = false;

    const func = () => {
      if (running) {
        return;
      }

      running = true;
      requestAnimationFrame(() => {
        obj.dispatchEvent(new CustomEvent(name));
        running = false;
      });
    };

    obj.addEventListener(type, func);
  };

  throttle('resize', 'optimizedResize');
})();
const getParams = (paramstr) => {
  let str = paramstr.split('?')[1]
  // let str = paramstr.substring(1)
  let params = {}
  if (str) {
    let strArr = str.split('&')
    strArr.forEach(item => {
      let paramArr = item.split('=')

      params[paramArr[0]] = paramArr[1]
    })
  }

  return params
}
export default function BasicLayout({ children }) {
  let params = getParams(window.location.href);
  let isEmbed = false;
  try {
    isEmbed = params.isEmbed
  } catch (error) {

  }
  const getDevice = (width) => {
    const isPhone =
      typeof navigator !== 'undefined' &&
      navigator &&
      navigator.userAgent.match(/phone/gi);

    if (width < 680 || isPhone) {
      return 'phone';
    }
    if (width < 1280 && width > 680) {
      return 'tablet';
    }
    return 'desktop';
  };

  const [device, setDevice] = useState(getDevice(NaN));
  const [user, setUser] = useState({});

  window.addEventListener('optimizedResize', (e) => {
    setDevice(getDevice(e && e.target && e.target.innerWidth));
  });

  if (isEmbed) {
    return (
      <>
        <div style={{ height: 'auto' }}>{children}</div>
      </>
    )
  } else {
    return (
      <ConfigProvider device={device}>
        <div style={{ height: '100%' }}>
          <Shell
            className={'iframe-hack'}
            style={{ border: '1px solid #eee', height: '100%' }}
          >
            <Shell.Branding>
              <div className='rectangular'></div>
              <span style={{ marginLeft: 10 }}>
                {sysName}
              </span>
            </Shell.Branding>
            <Shell.Navigation direction='hoz'></Shell.Navigation>
            <Shell.Action style={{ cursor: 'pointer' }}>
              <Dropdown menu={{ items }} placement="bottom">
                <div>
                  <Avatar size="large" >{user.account || ''}</Avatar>
                  <span style={{ marginLeft: 10 }}>{user.name || '未登录'}</span>
                </div>
              </Dropdown>
            </Shell.Action>

            <Shell.Navigation>
              <PageNav setUser={setUser} />
            </Shell.Navigation>

            <Shell.Content><div style={{ height: 'auto' }}>{children}</div></Shell.Content>
          </Shell>
        </div>
      </ConfigProvider>
    );
  }

}