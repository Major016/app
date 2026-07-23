import * as infraopr from '../service/infraopr';

export default {
  namespace: 'app',
  state: {
    menus: [], // 直接layout组件使用
    authorizedPathnameList: [], // 打平的数据，用于鉴权
    userInfo: {},
    layoutData: {},
  },
  subscriptions: {},
  effects: {
    *loadLayoutData({ payload }, { call, put }) {
      const result = yield call(infraopr.getLayoutData);
      const { data = {} } = result;
      yield put({
        type: 'applyData',
        payload: {
          layoutData: data,
          userInfo: data.userInfo || {},
          menus: data.menus || [],
        },
      });
      return Promise.resolve(data?.menus);
    },
  },
  reducers: {
    applyData(state, action) {
      const { menus } = action.payload || {};
      const flappedMenuList = [...menus];
      const authorizedPathnameList = [];
      let menu = flappedMenuList.shift();
      while (menu) {
        if (menu.children.length > 0) {
          flappedMenuList.push(...menu.children);
        }
        const { attributes = {} } = menu;
        const { pathname } = attributes;
        if (pathname) {
          authorizedPathnameList.push(pathname);
        }
        menu = flappedMenuList.shift();
      }

      return { ...state, ...action.payload, authorizedPathnameList };
    },
  },
};
