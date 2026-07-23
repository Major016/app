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
        path: '/task',
        name: '任务列表',
        component: '@/pages/task',
      },
      {
        path: '/task/detail/:taskId',
        name: '任务详情',
        component: '@/pages/task/components/taskDetails',
      },
      {
        path: '/task/report/detail/:taskId/:caseId/:caseType',
        name: '测试报告',
        component: '@/pages/task/components/taskDetails/testReport',
      },
      {
        path: '/task/report/detail/:taskId/:caseId/:caseType/:parentRunLogId',
        name: '测试报告',
        component: '@/pages/task/components/taskDetails/testReport',
      },
      {
        path: '/case',
        name: '用例列表',
        component: '@/pages/case',
      },
      {
        path: '/case/detail/:taskId/:caseId/:caseType/:entityType',
        name: '用例详情',
        component: '@/pages/case/components/testCase',
      },
      {
        path: '/case/detail/:taskId/:caseId/:caseType/:subCaseId/:entityType',
        name: '子用例详情',
        component: '@/pages/case/components/testCase',
      },
      {
        path: '/config/entry',
        name: '执行入口列表',
        component: '@/pages/config/components/confEntry',
      },
      {
        path: '/config/entry/detail/:entryId',
        name: '执行入口详情',
        component: '@/pages/config/components/confEntry/detail',
      },
      {
        path: '/config/datasource',
        name: '数据源列表',
        component: '@/pages/config/components/confDataSource',
      },
      {
        path: '/config/datasource/detail/:datasourceId',
        name: '数据源详情',
        component: '@/pages/config/components/confDataSource/detail',
      },
      {
        path: '/config/account',
        name: '账号列表',
        component: '@/pages/config/components/confAccount',
      },
      {
        path: '/config/account/detail/:accountId',
        name: '账号详情',
        component: '@/pages/config/components/confAccount/detail',
      },
      {
        path: '/config/variable',
        name: '变量列表',
        component: '@/pages/config/components/confVariable',
      },
      {
        path: '/config/module',
        name: '模块列表',
        component: '@/pages/config/components/confFunction',
      },
      {
        path: '/config/module/detail/:moduleId',
        name: '模块详情',
        component: '@/pages/config/components/confFunction/module/components/detail',
      },
      {
        path: '/config/function/detail/:moduleId/:functionId',
        name: '函数详情',
        component: '@/pages/config/components/confFunction/function/components/detail',
      },
      {
        path: '/config/function/detail/:functionId',
        name: '函数详情',
        component: '@/pages/config/components/confFunction/function/components/detail',
      },
      {
        path: '/config/keyword',
        name: '关键字列表',
        component: '@/pages/config/components/confKeyword',
      },
      {
        path: '/config/keyword/detail/:keywordId',
        name: '关键字详情',
        component: '@/pages/config/components/confKeyword/detail',
      },
      {
        path: '/htestcoverage/list',
        name: '增量覆盖率列表',
        component: '@/pages/htestcoverage/coverageList',
      },
      {
        path: '/config/execute',
        name: '执行集列表',
        component: '@/pages/config/components/confExecuteSet',
      },
      {
        path: '/config/execute/detail/:executeId',
        name: '执行集详情',
        component: '@/pages/config/components/confExecuteSet/baseDetail/detail',
      },
      {
        path: '/template/detail/:taskId/:templateId',
        name: '模板详情',
        component: '@/pages/template/components/details',
      },
      {
        path: '/assets/task/list',
        name: '资产查询-任务列表',
        component: '@/pages/assets/components/task',
      },
      {
        path: '/assets/template/list',
        name: '资产查询-模板列表',
        component: '@/pages/assets/components/template',
      },
      {
        path: '/assets/template/detail/:templateId',
        name: '资产查询-模板详情',
        component: '@/pages/assets/components/template/details',
      },
      {
        path: '/assets/case/list',
        name: '资产查询-用例列表',
        component: '@/pages/assets/components/case',
      },
      {
        path: '/assets/case/detail/:caseId/:caseType/:entityType',
        name: '资产查询-用例详情',
        component: '@/pages/assets/components/case/details',
      },
      {
        path: '/assets/case/detail/:caseId/:caseType/:subCaseId/:entityType',
        name: '资产查询-子用例详情',
        component: '@/pages/assets/components/case/details',
      },
      {
        path: '/standard/mock/application/list/sit',
        name: 'Mock管理-应用列表-SIT',
        component: '@/pages/mockApplication',
      },
      {
        path: '/standard/mock/application/list/dev',
        name: 'Mock管理-应用列表-DEV',
        component: '@/pages/mockApplication',
      },
      {
        path: '/standard/mock/interface/list/:appId',
        name: 'Mock管理-接口列表',
        component: '@/pages/mockInterface',
      },
      {
        path: '/standard/mock/scene/list/:appId/:interfaceId',
        name: 'Mock管理-场景列表',
        component: '@/pages/mockScene',
      },
      {
        path: '/standard/mock/scene/detail/:appId/:interfaceId/:sceneId/sit',
        name: 'Mock管理-场景详情-SIT',
        component: '@/pages/mockScene/components/detail',
      },
      {
        path: '/standard/mock/scene/detail/:appId/:interfaceId/:sceneId/dev',
        name: 'Mock管理-场景详情-DEV',
        component: '@/pages/mockScene/components/detail',
      },
      {
        path: '/*',
        name: '404',
        component: '@/pages/404',
      },
    ],
  },
];
