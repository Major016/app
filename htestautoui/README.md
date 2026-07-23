# README

> 本项目使用是基于 umi 框架，在 react 技术栈中集成了百度的 amis 低代码平台

> 项目提供了 403 页面、404 页面、默认页，基于 ui-layout 接口做了权限过滤，默认开发环境可以看到所有路由

> umijs 的特性在本项目中都可以使用，在仅仅使用 amis 的场景下，可以忽略 unijs 相关内容

> AmisList 提供了使用 amis 的 demo，其目录结构如下

```js
/*
    AmisList
        |
        |_ index.jsx：页面容器，用于渲染amis组件
        |
        |_ config.js：json schema方案，主要是amis的json配置数据
        |
        |_ 其他文件：按需添加
*/
```

## 环境要求

> - `node@14.x以上`

## 开始

```shell
# 安装依赖
npm  install
# 启动项目
npm run dev
# 访问http://localhost:8000/#/amislist
```

`@umijs/max` 模板项目，更多功能参考 [Umi Max 简介](https://umijs.org/docs/max/introduce)

## 依赖变动
> 不再依赖amis和amis-ui，统一依赖内部组件库
```shell
npm install @dataseed/amis
```
## react版本选定为：17.0.2
> 扁平结构中安装的已经是17.0.2
>
> antd@4.24.8的dependencies是17.0.0, peerDependencies
> - react >= 16.9.0
> - react-dom >= 16.9.0
> @dataseed/*的dependencies是18.2.0, peerDependencies
> - react >= 16.8.6
> - react-dom >= 16.8.6

## 分支
 项目已`master`分支为主分支，开发分支为feature-xx，开发测试完成，请合并至主分支。
