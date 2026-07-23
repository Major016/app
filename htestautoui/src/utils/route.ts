/**
 * 非可靠的 previousRoute 实现。
 * history.block 的行为与 react-router 文档描述有明显差异，因而未采用它来在进行 previousRoute 更新。
 * 基本原理如下：
 * 1. 在路由变化后的早期更新 previousRoute;
 * 2. 在 onRouteChange 回调中记录当前的路由，作为下一次更新 previousRoute 的目标值。
 */

import { history } from 'umi';

let previousRoute: any = null;
let candidate: any = null;

export function initPreviousRoute() {
  history.listen(() => {
    previousRoute = candidate;
  });
}

/** 设置下次路由变化后的 previousRoute 值 */
export function setCandidate(matchedRoutes: any) {
  if (matchedRoutes?.length) {
    candidate = { ...matchedRoutes?.at?.(-1).route };
  }
}

export function getPreviousRoute() {
  return previousRoute;
}
