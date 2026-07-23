// IVR自动化测试平台 - 主应用入口
import Vue from 'https://cdn.jsdelivr.net/npm/vue@2.7.14/dist/vue.esm.browser.js';
import ElementUI from 'https://cdn.jsdelivr.net/npm/element-ui@2.15.13/lib/index.js';
import { api } from './api.js';

// 导入组件
import LoginComponent from './components/login.js';
import DashboardComponent from './components/dashboard.js';
import TestCasesComponent from './components/test-cases.js';
import ExecutionSetsComponent from './components/execution-sets.js';
import UserManagementComponent from './components/user-management.js';
import ProfileComponent from './components/profile.js';

// 使用ElementUI
Vue.use(ElementUI);

// 路由配置
const routes = {
  '/login': LoginComponent,
  '/dashboard': DashboardComponent,
  '/test-cases': TestCasesComponent,
  '/execution-sets': ExecutionSetsComponent,
  '/users': UserManagementComponent,
  '/profile': ProfileComponent,
  '/': DashboardComponent
};

// 全局状态管理
const store = {
  debug: false,
  state: {
    user: JSON.parse(localStorage.getItem('user')) || null,
    token: localStorage.getItem('token') || null,
    isAdmin: localStorage.getItem('isAdmin') === 'true' || false
  },
  setUserAction(user) {
    if (this.debug) console.log('setUserAction triggered with', user);
    this.state.user = user;
    this.state.isAdmin = user && user.role === 'admin';
    localStorage.setItem('user', JSON.stringify(user));
    localStorage.setItem('isAdmin', this.state.isAdmin);
  },
  setTokenAction(token) {
    if (this.debug) console.log('setTokenAction triggered');
    this.state.token = token;
    localStorage.setItem('token', token);
  },
  clearAuthAction() {
    if (this.debug) console.log('clearAuthAction triggered');
    this.state.user = null;
    this.state.token = null;
    this.state.isAdmin = false;
    localStorage.removeItem('user');
    localStorage.removeItem('token');
    localStorage.removeItem('isAdmin');
  }
};

// 全局混入 - API访问
Vue.mixin({
  data() {
    return {
      api: api
    };
  }
});

// 简单路由系统
const SimpleRouter = {
  data: {
    currentRoute: window.location.hash.slice(1) || '/'
  },
  init() {
    window.addEventListener('hashchange', () => {
      this.data.currentRoute = window.location.hash.slice(1) || '/';
      app.currentRoute = this.data.currentRoute;
    });
  }
};

// 初始化路由
SimpleRouter.init();

// 创建Vue实例
const app = new Vue({
  el: '#app',
  data: {
    currentRoute: SimpleRouter.data.currentRoute,
    store: store.state
  },
  computed: {
    ViewComponent() {
      const matchingView = routes[this.currentRoute] || routes['/'];
      return matchingView;
    },
    isAuthenticated() {
      return !!this.store.token;
    }
  },
  methods: {
    logout() {
      store.clearAuthAction();
      window.location.hash = '#/login';
    },
    checkAuth() {
      if (!this.isAuthenticated && this.currentRoute !== '/login') {
        window.location.hash = '#/login';
      }
    }
  },
  watch: {
    currentRoute() {
      this.checkAuth();
    }
  },
  mounted() {
    this.checkAuth();
  },
  render(h) {
    return h(this.ViewComponent);
  }
});

// 导出全局状态供组件使用
export const globalStore = store;