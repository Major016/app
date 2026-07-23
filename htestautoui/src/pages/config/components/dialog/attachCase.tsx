/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置-执行集-关联用例
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-05-22 17:39:07
 */
import '../../../case/components/dialog/index.less'
import {message} from 'antd';
import {
  confExecuteAdd,
  listOrgUsersPeople,
  listTestScope,
  queryAllCaseList, queryAllCaseSetCaseList,
} from "@/service";
import {
  CASE_RELATED_SET_ENUM,
  TASK_CASE_NATURE_ENUM,
  TASK_CASE_NATURE_OBJ, TASK_CASE_PRIORITY_ENUM,
  TASK_CASE_PRIORITY_OBJ, TASK_CASE_STATUS_ENUM,
  TASK_CASE_STATUS_OBJ,
  TASK_CASE_TYPE_ENUM, TASK_CASE_TYPE_OBJ
} from "@/pages/task/constant";
import {splicingCaseNumber} from "@/pages/task/utils";

export default (caseId: any) => {
  return {
    id: 'add-test-obj-dialog',
    title: '添加用例',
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
                  console.log(batchData, "batttt")
                  if (batchData.length > 0) {
                    const ids = batchData.map((item: any) => item?.id);
                    doAction({
                      actionType: 'ajax',
                      args: {
                        api: {
                          url: confExecuteAdd(caseId),
                          method: 'post',
                          data: ids,
                          adaptor(payload: any, res: any) {
                            const {code, message: msg} = res;
                            if (Number(code) === 10000) {
                              doAction({
                                actionType: 'reload',
                                componentId: `execute_sub_case_list_service`,
                              });
                              doAction({
                                actionType: 'cancel',
                                componentId: 'add-test-obj-dialog',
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
          url: queryAllCaseSetCaseList,
          data: {
            typeList: '${typeList?SPLIT(typeList,","):[]}',
            statusList: '${statusList?SPLIT(statusList,","):[]}',
            natureList: '${natureList?SPLIT(natureList,","):[]}',
            priorityList: '${priorityList?SPLIT(priorityList,","):[]}',
            name: '${searchName}',
            owner: '${owner}',
            scopeId: '${scopeId}',
            isRelatedCaseSet: '${isRelatedCaseSet}',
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
              natureList: item?.nature,
              priorityList: item?.priority,
              caseName: item?.name,
              caseId: splicingCaseNumber(item?.id)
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
                size: 'sm',
                placeholder: '请输入用例名称或ID，支持模糊查询'
              },
              {
                type: 'select',
                name: 'scopeId',
                label: '测试模块',
                placeholder: '请选择测试模块',
                clearable: true,
                multiple: false,
                labelField: 'name',
                valueField: 'scopeId',
                enableDefaultIcon: false,
                searchable: true,
                size: 'sm',
                autoComplete: {
                  url: listTestScope,
                  method: 'get',
                  data: {
                    pageNum: 1,
                    pageSize: 20,
                    name: '${term}',
                  },
                  adaptor: (payload: any) => {
                    console.log(payload, 'payload')
                    return {
                      status: 0,
                      data: payload || [],
                      message: '',
                    };
                  },
                }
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
              },
              {
                type: 'select',
                name: 'isRelatedCaseSet',
                label: '是否关联执行集',
                clearable: true,
                size: 'sm',
                options: CASE_RELATED_SET_ENUM,
              },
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
          label: '用例编号',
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
          name: 'typeList',
          label: '类型',
          type: 'mapping',
          width: '80px',
          headSearchable: {
            type: 'checkboxes',
            name: 'typeList',
            options: TASK_CASE_TYPE_ENUM,
            label: false,
            inline: false,
          },
          map: TASK_CASE_TYPE_OBJ,
        },
        {
          name: 'statusList',
          label: '状态',
          type: 'mapping',
          headSearchable: {
            type: 'checkboxes',
            name: 'statusList',
            options: TASK_CASE_STATUS_ENUM,
            label: false,
            inline: false,
          },
          map: TASK_CASE_STATUS_OBJ,
        },
        {
          name: 'natureList',
          label: '性质',
          type: 'mapping',
          headSearchable: {
            type: 'checkboxes',
            name: 'natureList',
            options: TASK_CASE_NATURE_ENUM,
            label: false,
            inline: false,
          },
          map: TASK_CASE_NATURE_OBJ
        },
        {
          name: 'priorityList',
          label: '用例等级',
          type: 'mapping',
          headSearchable: {
            type: 'checkboxes',
            name: 'priorityList',
            options: TASK_CASE_PRIORITY_ENUM,
            label: false,
            inline: false,
          },
          map: TASK_CASE_PRIORITY_OBJ
        },
        {
          name: 'scopeName',
          label: '模块',
          width: '150px',
          type: 'tooltip-wrapper',
          innerStyle: {
            maxWidth: `${140}px`,
            textOverflow: 'ellipsis',
            display: 'inline-block',
            overflow: 'hidden',
            whiteSpace: 'nowrap',
            marginTop: '7px',
          },
          body: '${scopeName || "-"}',
          content: '${scopeName || "-"}',
        },
        {
          name: 'caseSetNames',
          label: '关联执行集名',
          width: '150px',
          type: 'tooltip-wrapper',
          innerStyle: {
            maxWidth: `${140}px`,
            textOverflow: 'ellipsis',
            display: 'inline-block',
            overflow: 'hidden',
            whiteSpace: 'nowrap',
            marginTop: '7px',
          },
          body: '${caseSetNames || "-"}',
          content: '${caseSetNames || "-"}',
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
