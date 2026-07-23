// import { defineConfig } from 'umi';

const path = require('path');
import { defineConfig } from '@umijs/max';
import pkg from './package.json';
import { routes } from './src/routes';
const { modifyConfig } = require('./src/.qiankunsdk/building-config');
// import theme from './src/theme';

const proxyEnv = 'dev';

const {
  UI_RUNTIME_ENV = 'dev',
  NODE_ENV,
  TRACE_SWITCH = true,
  PRODUCT_VERSION = '00000',
} = process.env;
const UI_NAME = pkg.name;
const isDev = NODE_ENV === 'development';
const APP_VERSION = pkg.version || '0.0.0';
const BUILD_VERSION = `${APP_VERSION}_${PRODUCT_VERSION}`;
const publicPath = isDev ? '/' : `/${UI_NAME}/${BUILD_VERSION}/`;
const outputPath = `dist/${BUILD_VERSION}/`;
const faviconUrl = isDev ? `/favicon.ico` : `${publicPath}favicon.ico`;

process.env.PUBLIC_PATH = publicPath;

const originConfig = {
  outputPath,
  publicPath,
  title: '智能测试平台',
  favicons: [faviconUrl],
  styles: ['/staticui/omenus/antd-plus-umd-amis-antd@4.css'],
  proxy: {
    '/infraopr': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/mokamgr': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/idaasui': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/idaasopr': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/campaignopr': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/staticui': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    // '/idaasui': {
    //   target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
    //   changeOrigin: true,
    // },
    // '/htestautoui': {
    //   // target: `http://moka.dmz.${UI_RUNTIME_ENV}.caijj.net/`,
    //   target: `http://localhost:8080/`,
    //   changeOrigin: true,
    // },
    '/featurestoreopr': {
      // target: `http://192.168.115.99:8084/`,
      target: `http://featurestoreopr.apps01.ali-bj-sit03.shuheo.net`,
      // target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/htestconfig': {
      // target: `http://192.168.113.98:8089/`,
      // target: `http://htestai.apps01.ali-bj-sit03.shuheo.net`,
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    // '/htestai': {
    //   target: `http://127.0.0.1:8100/`,
    //   // target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
    //   changeOrigin: true,
    // },
    '/htestauto': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/midwareopr': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/registryopr': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    // '/htestautoui': {
    //   target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
    //   changeOrigin: true,
    //   pathRewrite: { '^/htestautoui': '/mainui' },
    // },
    '/htestaiui-sub': {
      target: `http://localhost:8000/`,
      changeOrigin: true,
      pathRewrite: {
        '/htestaiui-sub/1.0.0_00000': '',
        '/htestaiui-sub': '',
      },
    },
    '/productportalui': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
      pathRewrite: { '^/productportalui': '/mainui' },
    },
    '/mainui': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/htestcoverage': {
      // target: `http://localhost:8080/`,
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
  },
  // dynamicImport: {
  //   // 放开此行注释
  //   loading: '@/components/page-loading',
  // },
  define: {
    UI_RUNTIME_ENV: UI_RUNTIME_ENV,
    CONTEXT_PATH: '/',
    UI_NAME: UI_NAME,
    NODE_ENV: NODE_ENV || 'production',
  },
  antd: {},
  dva: {},
  access: {},
  model: {},
  history: {
    type: 'hash',
  },
  hash: true,
  initialState: {},
  request: {},
  routes,
  plugins: ['@shuhejs/umi-plugin-sentry'],
  // locale: {
  //   default: 'zh-CN',
  //   antd: false,
  //   title: false,
  //   baseNavigator: true,
  //   baseSeparator: '-',
  // },
  npmClient: 'npm',
  jsMinifier: 'terser',
};

export default defineConfig(
  modifyConfig(originConfig, {standalone: true}),
);
