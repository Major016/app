/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务-模板-复用模板
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-12-02 17:39:07
 */
import '../../../case/components/dialog/index.less'
import {message} from 'antd';
import {
  attachTestEntity,
  listOrgUsersPeople,
  queryAllTmplList, searchListApp,
} from "@/service";
import {
  ADD_ENTITY_EXEC_ENGINE_ENUM,
  TASK_ENTITY_STATUS_ENUM_REACT_AMIS
} from "@/pages/task/constant";
import {splicingTmpNumber} from "@/pages/task/utils";
import {CASE_ENTITY_TYPE_OBJ, ENTITY_TYPE_AMIS} from "@/pages/case/constant";

export default (taskId: any, sourceType: any, dialogTitle: any) => {
  return {
    id: 'attach-template-dialog',
    title: dialogTitle,
    showErrorMsg: false,
    showCloseButton: true,
    className: 'add-test-obj-dialog-class-name',
    size: 'xl',
    actions: [
      {
        label: '取消',
        type: 'button',
        close: true,
      },
      {
        primary: true,
        type: 'button',
        label: '确定',
        onEvent: {
          click: {
            actions: [
              {
                actionType: 'custom',
                script: (context: any, doAction: any, e: any) => {
                  const batchData = e?.context?.data?.selectedItem || [];
                  if (batchData.length > 0) {
                    const ids = batchData.map((item: any) => item?.id);
                    doAction({
                      actionType: 'ajax',
                      args: {
                        api: {
                          url: attachTestEntity,
                          method: 'post',
                          data: {
                            taskId: taskId,
                            entityIds: ids,
                            source: sourceType
                          },
                          adaptor(payload: any, res: any) {
                            const {code, message: msg} = res;
                            if (Number(code) === 10000) {
                              doAction({
                                actionType: 'reload',
                                componentId: `task_template_dev_service`,
                              });
                              doAction({
                                actionType: 'cancel',
                                componentId: 'attach-template-dialog',
                              });
                            } else message.error(msg || '操作失败');
                            return {
                              status: Number(code) === 10000 ? 0 : code,
                              message: msg,
                              data: payload,
                            };
                          },
                        },
                      },
                    });
                  } else {
                    message.success('请选择数据！');
                  }
                }
              }
            ],
          },
        },
      },
    ],
    body: {
      type: 'crud',
      name: 'addTestObjCrud',
      id: 'addTestObjCrud',
      syncLocation: false,
      pickerMode: true,
      multiple: true,
      api:
        {
          method: 'post',
          url: queryAllTmplList,
          data: {
            typeList: '${typeList?SPLIT(typeList,","):[]}',
            statusList: '${statusList?SPLIT(statusList,","):[]}',
            execEngineList: '${execEngineList?SPLIT(execEngineList,","):[]}',
            name: '${searchName}',
            owner: '${owner}',
            appName: '${appName}',
            scopeId: '${scopeId}',
            pageNum: '${page|default:1}',
            pageSize: '${perPage|default:10}',
          },
          tdata: {},
          adaptor: async (payload: any, res: any, api: any) => {
            const {list, total, pageNum} = payload;
            const {code} = res;
            let isHasInit = false;

            const newList = list?.map((item: any) => ({
              ...item,
              typeList: item?.type,
              statusList: item?.status,
              execEngineList: item?.execEngine,
              caseName: item?.name,
              caseId: splicingTmpNumber(item?.id)
            }));

            return {
              newList,
              total,
              page: pageNum,
              isHasInit,
            };
          },
        },
      data: {
        pageNum: '${page}',
        pageSize: '${perPage}',
      },
      // maxKeepItemSelectionLength: 1,
      headerToolbar: [],
      bulkActions: [],
      onEvent: {
        selectedChange: {
          actions: [
            {
              actionType: 'setValue',
              args: {
                value: {
                  selectedItem: '${selectedItems}'
                }
              }
            }
          ]
        }
      },
      filter: {
        title: '搜索',
        body: [
          {
            type: 'group',
            body: [
              {
                type: 'input-text',
                name: 'searchName',
                label: '名称',
                clearable: true,
                size: 'lg',
                placeholder: '请输入模板名称或ID，支持模糊查询'
              },
              {
                type: 'select',
                name: 'appName',
                label: '应用',
                searchable: true,
                size: 'lg',
                valuesNoWrap: true,
                source: {
                  url: searchListApp,
                  method: 'get',
                },
              },
              {
                type: 'select',
                name: 'owner',
                label: '负责人',
                placeholder: '请选择负责人',
                clearable: true,
                multiple: false,
                size: 'sm',
                source: {method: 'get', data: {}, url: listOrgUsersPeople},
                labelField: 'userName',
                valueField: 'userName',
                enableDefaultIcon: false,
                searchable: true,
              }
            ]
          }
        ],
        actions: [
          {
            type: 'reset',
            label: '重置'
          },
          {
            type: 'submit',
            level: 'primary',
            label: '查询'
          }
        ]
      },
      columns: [
        {
          name: 'caseId',
          label: '模板编号',
        },
        {
          name: 'name',
          label: '名称',
          type: 'tooltip-wrapper',
          // classNameExpr: 'tableClassNameExpr',
          width: '200px',
          innerStyle: {
            maxWidth: `${180}px`,
            textOverflow: 'ellipsis',
            display: 'inline-block',
            overflow: 'hidden',
            whiteSpace: 'nowrap',
            marginTop: '7px',
          },
          content: '${name || "-"}',
        },
        {
          name: 'appName',
          label: '应用名',
        },
        {
          name: 'typeList',
          label: '模板类型',
          type: 'mapping',
          width: '80px',
          headSearchable: {
            type: 'checkboxes',
            name: 'typeList',
            options: ENTITY_TYPE_AMIS,
            label: false,
            inline: false,
          },
          map: CASE_ENTITY_TYPE_OBJ,
        },
        {
          name: 'statusList',
          label: '状态',
          headSearchable: {
            type: 'checkboxes',
            name: 'statusList',
            options: TASK_ENTITY_STATUS_ENUM_REACT_AMIS,
            label: false,
            inline: false,
          },
        },
        {
          name: 'execEngine',
          label: '执行引擎',
          headSearchable: {
            type: 'checkboxes',
            name: 'execEngineList',
            options: ADD_ENTITY_EXEC_ENGINE_ENUM,
            label: false,
            inline: false,
          },
        },
        {
          name: 'scriptType',
          label: '脚本语言'
        },
        {
          name: 'owner',
          label: '负责人',
          width: '100px'
        },
      ],
      alwaysShowPagination: true,
      footerToolbar: [
        {
          type: 'tpl',
          tpl: '共${total || 0}条',
          style: {
            marginRight: 10,
          },
        },
        {
          type: 'pagination',
          layout: 'pager,perPage,go',
        },
        'bulkActions'
      ],
    }

  }
}
