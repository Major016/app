// https://umijs.org/zh-CN/docs/config
/*
  UMI路由有两种生成方式：
  1、约定式：文件系统，其中layouts/index.js是布局，会自动生成
  2、配置式：就是当前配置文件

  问题：UMI@4如果存在约定是目录，就会多生成一个layout
  解决方案：https://github.com/umijs/umi/issues/10392
    1、不要写layouts/index.js，改名字，例如pages/CustomLayout
    2、配置文件中，为顶级路由增加layout: false参数
    path: '/',
    component: '@/pages/CustomLayout',
    layout: false
*/

export const routes = [
  {
    path: '/',
    component: '@/appLayout',
    routes: [
      { path: '/', redirect: '/default' },
      { path: '/amislist', name: 'amis实现页', component: '@/pages/AmisList' }, // amis-statistic-ignore amis模版示例
      { path: '/default', name: '默认页', component: '@/pages/Default' },
      {
        path: '/*',
        name: '404',
        component: '@/pages/404',
      },
      {
        path: '/test/assistant',
        name: '测试助手',
        component: '@/pages/aiassistant',
      },
      {
        path: '/test/knowledgebase',
        name: '知识库模块',
        component: '@/pages/KnowledgeBase',
      },
      {
        path: '/test/task/center',
        name: '任务中心',
        component: '@/pages/TaskCenter',
      },
      {
        path: '/test/task/center/detail/:id',
        name: '任务详情',
        component: '@/pages/TaskCenter/components/detail',
      },
      {
        path: '/config/common',
        name: '通用配置管理',
        component: '@/pages/CommonConfig',
      },
    ],
  },
];
