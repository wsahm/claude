const temp = `
import React, { useState } from 'react';
import { Shell, ConfigProvider } from '@alifd/next';
import PageNav from './components/PageNav';
import Logo from './components/Logo';
import Footer from './components/Footer';
import { sysName } from './menuConfig';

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

export default function BasicLayout({ children }) {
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
  window.addEventListener('optimizedResize', (e) => {
    setDevice(getDevice(e && e.target && e.target.innerWidth));
  });
  return (
    <ConfigProvider device={device}>
      <div style={{height:'100%'}}>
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
        <Shell.Action>
          <img src='' className='avatar' alt='用户头像' />
          <span style={{ marginLeft: 10 }}>用户</span>
        </Shell.Action>

        <Shell.Navigation>
          <PageNav />
        </Shell.Navigation>

        <Shell.Content>{children}</Shell.Content>
      </Shell>
      </div>
    </ConfigProvider>
  );
}
`

export default temp