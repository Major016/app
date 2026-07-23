// amis-statistic-ignore amis模版示例

import { render as amisRender } from '@dataseed/amis';
import * as React from 'react';
import { useOutletContext } from 'umi';

import amisJson from './config';

function PlanList(props) {
  const { env } = useOutletContext();
  return <div>{amisRender(amisJson, {}, env)}</div>;
}
export default PlanList;
