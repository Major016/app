/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-01-19 12:39:07
 */

import React, {useState, useEffect, useMemo} from 'react'
import {render as renderAmis} from '@dataseed/amis';
import {Authorized} from '@lattebank/antd-plus';
import {useSetState} from 'ahooks';
import {Tabs, Card, Spin, Button, message as Message} from 'antd';
import './index.less';
import {env} from '@/utils/amisEnv';
import NavTopTitle from '@/components/navTopTitle';
import {splicingTaskNumber} from "@/pages/task/utils";
import {BaseDetailFn} from "@/pages/task/components/taskDetails/amisJson/baseDetail";
import {caseDesign} from "@/pages/task/components/taskDetails/caseDesign";
import {ScopedContext} from '@dataseed/amis';
import {useParams, useLocation} from 'umi';
import {caseSetOtherTurnoff, getTaskDetailByAntd} from "@/service";
import Index from "@/pages/task/components/taskDetails/caseTesting";
import {PositionType} from "@/pages/case/type";
import {templateDev} from "@/pages/task/components/taskDetails/templateDev";
const TaskDetails: React.FC = () => {
  const location = useLocation();
  const queryString = location.search;
  const params = new URLSearchParams(queryString);
  const current = params.get('activeTab')
  const [activeTab, setActiveTab] = useState<string>('1');
  const [position, setPosition] = useState<PositionType[]>(['right']);

  // @ts-ignore
  const routeParams: { taskId: number } = useParams(); // 获取所有参数对象
  const taskId = routeParams?.taskId;
  const [titleInfo, setTitleInfo] = useSetState<any>({
    loading: false,
    taskId: '',
    taskName: '',
  });

  useEffect(() => {
    if (current) {
      window.history.replaceState(
        {},
        document.title,
        `${window.location.href.split('?')[0]}?activeTab=${current}`,
      );
      setActiveTab(current)
    }
    if (current !== '1') {
      getTaskDetailData(taskId)
    }
  }, [current]);

  const onClick = async () => {
    if (taskId) {
      setTitleInfo({loading: true})
      try {
        const { message, code} = await caseSetOtherTurnoff({taskId: taskId});
        if (Number(code) === 10000) {
          Message.info("任务已完成！")
          setTitleInfo({loading: false})
        } else if (Number(code) === 10001) {
          Message.warning(message)
          setTitleInfo({loading: false})
        }
      } catch (error) {
        setTitleInfo({loading: false})
      }
    }
  };

  const OperationsSlot: Record<PositionType, React.ReactNode> = {
    left: <Button className="tabs-extra-demo-button">Left Extra Action</Button>,
    // right: <Button type="primary" onClick={() => onClick()} loading={loading} >调试</Button>,
    right: <Button className="tabs-extra-demo-button" type="primary" onClick={onClick}>完成任务</Button>
  };

  const slot = useMemo(() => {
    if (position.length === 0) return null;
    return position.reduce(
      (acc, direction) => ({...acc, [direction]: OperationsSlot[direction]}),
      {},
    );
  }, [position]);



  // 任务的基本信息
  const getTaskDetailData = async (taskId: any) => {
    if (taskId) {
      setTitleInfo({loading: true})
      try {
        const {data, code} = await getTaskDetailByAntd({taskId: taskId});
        if (Number(code) === 10000) {
          setTitleInfo({
            loading: false,
            taskName: data?.name,
            taskId: data?.number,
          });
          console.log(data, "data===")
        }
      } catch (error) {
        setTitleInfo({loading: false})
      }
    }
  };

  const taskDetailItem = [
    {
      label: '基本信息', key: '1', children: <div key="1">
        {renderAmis(
          BaseDetailFn(setTitleInfo, taskId),
          {},
          env,
        )}
      </div>
    },
    {
      label: '模板开发', key: '4', children: <div key="4">
        {renderAmis(
          templateDev(taskId),
          {},
          env,
        )}
      </div>
    },
    {
      label: '用例设计', key: '2', children: <div key="2">
        {renderAmis(
          caseDesign(taskId),
          {},
          env,
        )}
      </div>
    },
    {
      label: '用例执行', key: '3', children: <div key="3">
        <Index taskId={taskId} activeTab={activeTab} />
      </div>
    },
  ];

  const onChange = (key: string) => {
    setActiveTab(key)
    window.history.replaceState(
      {},
      document.title,
      `${window.location.href.split('?')[0]}?activeTab=${key}`,
    )
    if (key === '3') {
      const scopedContext: any = ScopedContext;
      scopedContext?._currentValue
        ?.getComponentById('task_case_testing_service')
        ?.reload?.();
    }
  };

  return (
    <div className="task-detail">
      <NavTopTitle
        loading={titleInfo.loading}
        defaultUrl={`/htestautoui/#/task`}
        firstTitle={{
          label: '任务编号',
          value: splicingTaskNumber(titleInfo?.taskId),
        }}
        secondTitle={{
          label: '任务名称',
          value: titleInfo?.taskName,
        }}
      />
      <Spin spinning={titleInfo.loading}>
        <Card style={{marginTop: '10px'}}>
          <Tabs items={taskDetailItem} activeKey={activeTab} onChange={onChange} tabBarExtraContent={slot}/>
        </Card>
      </Spin>
    </div>
  );
};

// eslint-disable-next-line react-hooks/rules-of-hooks
export default Authorized.useAuthority('/htestautoui/#/task/detail')(
  TaskDetails,
);
