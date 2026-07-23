import { AlertComponent, ToastComponent } from '@dataseed/amis';
import { createENV } from '@dataseed/amis-utils';
import { pathToRegexp } from 'path-to-regexp';
import * as React from 'react';
import { connect, history, Outlet } from 'umi';

import $http from '@lattebank/webadmin-http';

import Forbbiden from '../pages/403';

// const { Layout } = window['@lattebank/antd-plus-umd'];

// amis配置信息
const env = {
  ...createENV({
    axiosInstance: $http,
    history,
  }),
  enableAMISDebug: NODE_ENV === 'development',
  theme: 'antd',
};

function AppLayout(props) {
  const {
    dispatch,
    layoutData,
    userInfo,
    menus,
    authorizedPathnameList = [],
  } = props;
  React.useEffect(() => {
    if (window.mainuiLayoutData) {
      dispatch({
        type: 'app/applyData', // 此处注意原来的model的namespace
        payload: {
          layoutData: window.mainuiLayoutData,
          userInfo: window.mainuiLayoutData.userInfo || {},
          menus: window.mainuiLayoutData.menus || [],
          permitMenuPathData: window.mainuiLayoutData.permitMenuPath || [], // 注意检查layout中判断权限的代码字段是否是permitMenuPathData
        },
      });
    } else {
      dispatch({
        type: 'app/loadLayoutData',
      });
    }
  }, [dispatch]);

  const { location } = window;
  /*
    本地开发环境可以看到所有路由
    layout菜单自动在hash上挂在了查询参数，直接使用匹配不到权限路由
  */
  let hasAccess = NODE_ENV === 'development';

  if (!hasAccess) {
    for (let i = 0; i < authorizedPathnameList.length; i++) {
      const item = authorizedPathnameList[i];
      const contextPath = item.split('#')?.[0] || '';
      const menuPath = item.split('#')?.[1]?.split('?')?.[0] || '';
      const hashes = location.hash?.slice(1)?.split('?')?.[0] || '';
      const match = pathToRegexp(menuPath).exec(hashes);

      if (
        match &&
        match.length > 0 &&
        contextPath === window.location.pathname
      ) {
        hasAccess = true;
        break;
      }
    }
  }

  return (
    <div className="qiankun-sub-app-wrapper">
      <div style={{ margin: '0 24px' }}>
        <Outlet context={{ env, userInfo }} />
      </div>
      <ToastComponent key="toast" position={'top-center'} theme="antd" />
      <AlertComponent key="alert" theme="antd" />
    </div>
  );
}

export default connect(({ app, loading }) => ({ ...app, loading }))(AppLayout);
