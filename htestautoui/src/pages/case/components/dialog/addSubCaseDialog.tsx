/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-用例列表-复制子用例
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-06-19 10:39:07
 */
import './index.less'
import {message as Message} from 'antd';
import {getSingleOrSubCaseList, queryAllCaseList, subCaseCopy, updateCaseDetail} from "@/service";
import {TASK_CASE_TYPE_ENUM} from "@/pages/task/constant";
import {splicingCaseNumber} from "@/pages/task/utils";
import {CASE_ENTITY_TYPE_OBJ} from "@/pages/case/constant";
import {buildSubCaseIds} from "@/pages/case/utils";

export default (caseId: any) => {

  return {
    id: 'copy-sub-case-dialog',
    title: '复制子用例',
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
                    const subCaseIds = buildSubCaseIds(batchData);
                    doAction({
                      actionType: 'ajax',
                      args: {
                        api: {
                          url: subCaseCopy,
                          method: 'post',
                          data: {
                            id: caseId,
                            subCaseIds: subCaseIds,
                          },
                          adaptor(payload: any, res: any) {
                            const {code, message: msg} = res;
                            if (Number(code) === 10000) {
                              doAction({
                                actionType: 'reload',
                                componentId: `sub_case_list_service`,
                              });
                              doAction({
                                actionType: 'cancel',
                                componentId: 'copy-sub-case-dialog',
                              });
                            } else Message.error(msg || '操作失败');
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
                    Message.success('请选择数据！');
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
      id: 'copySubCaseCrud',
      syncLocation: false,
      pickerMode: true,
      multiple: true,
      api: {
        method: 'post',
        url: getSingleOrSubCaseList,
        data: {
          id: '${id}',
          pageNum: '${page|default:1}',
          pageSize: '${perPage|default:10}',
        },
        adaptor: async (payload: any, res: any, api: any) => {
          const {list, total, pageNum} = payload;
          const {code} = res;
          let isHasInit = false;
          const newList = list?.map((item: any, index: any) => ({
            ...item,
            serialNumber: index + 1,
            singleId: splicingCaseNumber(item?.id),
            entityType: CASE_ENTITY_TYPE_OBJ[item?.entityType]
          }));
          return {
            newList,
            total,
            page: pageNum,
            isHasInit,
          };
        }
      },
      data: {
        id: '${singleId|default:undefined}',
        type: '${entryType|default:1}',
        pageNum: '${page}',
        pageSize: '${perPage}',
      },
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
                type: 'select',
                name: 'type',
                label: '类型',
                size: 'md',
                options: TASK_CASE_TYPE_ENUM,
              },
              {
                type: 'select',
                name: 'id',
                label: '用例',
                size: 'lg',
                placeholder: '请选择用例',
                clearable: true,
                labelField: 'name',
                valueField: 'id',
                searchable: true,
                autoComplete: {
                  method: 'post',
                  url: queryAllCaseList,
                  data: {
                    pageNum: 1,
                    pageSize: 20,
                    name: '${term}',
                    typeList: ['${type}'],
                  },
                  adaptor: (payload: any) => {
                    const newList = payload?.list?.map((item: any) => ({
                      ...item,
                      name: item?.name,
                      id: item?.id,
                    }));
                    return {
                      status: 0,
                      data: newList || [],
                      message: '',
                    };
                  },
                },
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
          name: 'serialNumber',
          label: '序号',
          width: '50px',
        },
        {
          name: 'singleId',
          label: '编号',
        },
        {
          name: 'name',
          label: '名称'
        },
        {
          name: 'entityType',
          label: '测试对象',
          // width: '300px',
          type: 'mapping',
          map: {
            'API': "<div><span class=\"EntityAppExpr\">${entityApp}</span><span class=\"EntityTypeExpr\">" +
              "${entityType}</span><span class=\"EntityVersionExpr\">${entityVersion}</span>${entityName}</div>",
            '*': "<div><span class=\"EntityAppExpr\">${entityApp}</span><span class=\"EntityTypeExpr\">" +
              "${entityType}</span>${entityName}</div>"
          }
        }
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
