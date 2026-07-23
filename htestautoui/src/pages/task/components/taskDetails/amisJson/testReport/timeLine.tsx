import { SmileOutlined } from '@ant-design/icons';
import { Timeline } from 'antd';
import React from 'react';
import '../../testReport/index.less'
import {RUN_STATUS_LEFT_TREE_ICON} from "@/pages/task/constant";
const timeLine = (props: any) => {
  const {stepsInfo} = props;
  const getTimeLineItems = (items: any) => {
    if (items && items.length >0) {
      return items.map((item: any) => {
        return item?.runStatus ? {
          dot: RUN_STATUS_LEFT_TREE_ICON[item?.runStatus],
          children: (
            <>
              <p>{item?.typeName}</p>
              <p>开始：{item?.runStart}</p>
              <p>结束：{item?.runStart}</p>
              <p>耗时(ms)：{item?.runDuration}</p>
              <p>描述：{item?.runResult}</p>
            </>
          ),
        } : ''
      })
    }
  }

  return (
    <>
    <Timeline items={getTimeLineItems(stepsInfo)} />
    </>
  )
}
export default timeLine;
