/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  模板管理-新增模板
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-16 17:39:07
 */
import '../../index.less';
import {attachTestEntity, searchListApp} from "@/service";
import {ADD_ENTITY_EXEC_ENGINE_ENUM, ADD_ENTITY_LIST_ENUM, ADD_ENTITY_SCRIPT_TYPE_ENUM} from "@/pages/task/constant";

export default (taskId: any) => {
  return {
    title: '新增',
    showCloseButton: false,
    showErrorMsg: false,
    size: 'md',
    body: {
      type: 'form',
      id: 'add_pre_action_form',
      mode: 'horizontal',
      canAccessSuperData: false,
      data: {
        appList: '${appList}',
        execEngine: 'selenium',
        scriptType: 'python',
        type: 2
      },
      initApi: {
        url: searchListApp,
        method: 'get',
        data: {},
        adaptor(payload: any[]) {
          return {
            data: {appList: payload},
          };
        },
      },
      api: {
        method: 'post',
        url: attachTestEntity,
        data: {
          taskId: taskId,
          name: '${name}',
          type: '${type}',
          appName: '${appName.name}',
          execEngine: '${execEngine}',
          description: '${description}',
          scriptType: '${scriptType}',
          // source: '1'，默认为1，新增
        },
        adaptor(payload: any, res: any, apis: any) {
          const {code, message: msg1} = res;
          const msg = code === 10000 ? '操作成功' : msg1;
          return {
            status: code === 10000 ? 0 : code,
            msg,
            data: {
              message: msg,
            },
          };
        },
      },
      body: [
        {
          type: 'input-text',
          name: 'name',
          label: '模板名称',
          required: true,
          placeholder: '模板名称',
          clearable: true,
          maxLength: 100,
        },
        {
          type: 'select',
          name: 'appName',
          label: '所属应用',
          id: 'form_appName',
          required: true,
          placeholder: '请选择所属应用',
          labelField: 'name',
          valueField: 'name',
          joinValues: false,
          extractValue: false,
          searchable: true,
          clearable: true,
          itemHeight: 64,
          valuesNoWrap: true,
          source: '${appList}',
          onEvent: {
            change: {
              actions: [
                {
                  actionType: 'setValue',
                  componentId: 'form_appName',
                  args: {
                    value: '${appName}',
                  },
                },
              ],
            },
          },
        },
        {
          type: 'select',
          name: 'type',
          label: '模板类型',
          required: true,
          options: ADD_ENTITY_LIST_ENUM
        },
        {
          type: 'select',
          name: 'execEngine',
          label: '执行引擎',
          required: true,
          options: ADD_ENTITY_EXEC_ENGINE_ENUM
        },
        {
          type: 'select',
          name: 'scriptType',
          label: '脚本语言',
          required: true,
          options: ADD_ENTITY_SCRIPT_TYPE_ENUM
        },
        {
          type: 'textarea',
          name: 'description',
          label: '描述',
          placeholder: '请输入描述',
          clearable: true,
          maxLength: 256,
        },
      ],
    },
  }
}
