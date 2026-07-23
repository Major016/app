/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-用例执行-执行Dialog
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-27 17:39:07
 */
import './index.less';

import {TASK_CASE_RUN_MODE_ENUM, TASK_CASE_RUN_TYPE_ENUM} from "@/pages/task/constant";
import {taskCaseRun} from "@/service";
import {getSelectedItem} from "@/pages/task/utils";

export default (taskId: any, selectType: string) => {
  return {
    title: '执行选项',
    showErrorMsg: false,
    showCloseButton: false,
    className: 'white-space-pre',
    actions: [
      {
        label: '取消',
        type: 'button',
        close: true,
      },
      {
        // actionType: 'submit',
        primary: true,
        type: 'button',
        label: '确定',
        onEvent: {
          click: {
            actions: [
              {
                actionType: 'custom',
                script: (context: any, doAction: any, e: any) => {
                  let selectedItem: any | any[] = []
                  if (selectType) {
                    const batchData = e?.context?.data || {};
                    selectedItem = getSelectedItem('id', batchData?.__super?.__super?.__super?.selectedItems)
                  } else {
                    const {scope} = context?.props;
                    selectedItem = [scope?.id];
                  }
                  if (selectedItem.length > 0) {
                    doAction({
                      actionType: 'setValue',
                      componentId: 'batch_form_id',
                      args: {
                        value: {
                          runAll: false,
                          runIds: selectedItem,
                        },
                      },
                    });
                  } else {
                    doAction({
                      actionType: 'setValue',
                      componentId: 'batch_form_id',
                      args: {
                        value: {
                          runIds: [],
                          runAll: true,
                        },
                      },
                    });
                  }
                  doAction({
                    actionType: 'submit',
                    componentId: 'batch_form_id',
                  });
                },
              },
            ],
          },
        },
      },
    ],
    body: {
      type: 'form',
      id: 'batch_form_id',
      data: {
        runMode: 1,
        flowCaseMode: 2,
      },
      api: {
        method: 'post',
        url: taskCaseRun,
        data: {
          taskId: taskId,
          runIds: '${runIds}',
          runMode: '${runMode}',
          flowCaseMode: '${flowCaseMode}',
          all: '${runAll}',
        },
        adaptor(payload: any, res: any) {
          return {
            code: res?.code,
            msg: res?.message,
          };
        },
      },
      body: [
        {
          type: 'select',
          name: 'runMode',
          label: '执行模式',
          required: 'true',
          options: TASK_CASE_RUN_MODE_ENUM,
          description: '<pre>并行（并发执行选择的单用例/流程用例）\n串行（顺序执行选择的单用例/流程用例）'
        },
        {
          type: 'select',
          name: 'flowCaseMode',
          label: '流程用例',
          required: 'true',
          options: TASK_CASE_RUN_TYPE_ENUM,
          description: '<pre>重新执行（重新创建轮次并从首个子用例开始执行）\n断点续跑（从“失败、未执行”的子用例继续执行）</pre>',
        },
      ],
    }
  }
}
