/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  任务模块-模板开发
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-08-16 11:39:07
 */
import {useState} from 'react';
import {message} from 'antd';
import {useModel} from 'umi';
import '../caseDesign/index.less';
import {getTaskTemplateDevList, unAttachTestEntity} from "@/service/task";
import {TASK_ENTITY_SOURCE_TYPE_OBJ} from "@/pages/task/constant";
import {splicingTmpNumber} from "@/pages/task/utils";
import {CASE_ENTITY_TYPE_OBJ} from "@/pages/case/constant";
import AddTmplDialog from "@/pages/task/components/dialog/addTmplDialog";
import attachTmpl from "@/pages/task/components/dialog/attachTmpl";

export const templateDev = (taskId: any) => {
  const [isFirst, setIsFirst] = useState(true);

  const {searchData, setSearchData} = useModel(
    'useSearchParams',
    (model) => ({
      searchData: model.searchData,
      setSearchData: model.setSearchData,
    }),
  );

  return {
    type: 'container',
    body: [
      {
        type: 'crud',
        name: 'templateDev',
        id: 'task_template_dev_service',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        multiple: true,
        pickerMode: true,
        silentPolling: true,
        perPage:
          searchData['/htestautoui/#/task/entity/list']?.perPage || 10,
        api: {
          method: 'post',
          url: getTaskTemplateDevList,
          data: {
            taskId: taskId,
            name: '${tmplName}',
            pageNum: isFirst
              ? searchData['/htestautoui/#/task/entity/list']
              ?.page || 1
              : '${page}',
            pageSize: '${perPage}',
          },
          tdata: {},
          adaptor: async (payload: any, res: any, api: any) => {
            setIsFirst(false);
            const {list, total, pageNum} = payload;
            const {code} = res;
            let isHasInit = false;
            const newList = list?.map((item: any) => ({
              ...item,
              typeList: item?.type,
              statusList: item?.status,
              natureList: item?.nature,
              priorityList: item?.priority,
              tmplName: item?.name,
              tmplId: splicingTmpNumber(item?.entityId)
            }));

            return {
              newList,
              total,
              page: pageNum,
              isHasInit,
            };
          },
        },
        messages: {
          failed: '获取数据失败',
        },
        headerToolbar: [
          {
            type: 'dropdown-button',
            label: '添加',
            level: 'primary',
            actionType: 'dialog',
            trigger: 'hover',
            buttons: [
              {
                type: 'button',
                label: '新增',
                actionType: 'dialog',
                dialog: AddTmplDialog(taskId),
              },
              {
                type: 'button',
                label: '复用',
                actionType: 'dialog',
                dialog: attachTmpl(taskId, 2, '复用模板'),
              },
              {
                type: 'button',
                label: '复制',
                actionType: 'dialog',
                dialog: attachTmpl(taskId, 3, '复制模板'),
              },
            ]
          },
          {
            type: 'search-box',
            name: 'tmplName',
            className: 'searchWidth',
            clearable: true,
            placeholder: '请输入ID或标题，模糊搜索',
            onEvent: {
              search: {
                actions: [
                  {
                    actionType: 'custom',
                    script(context: any, doAction: any, e: any) {
                      const {tmplName} = e.data;
                      const {page, perPage} = e.data.__super.__super.__super;
                      setSearchData({
                        '/htestautoui/#/task/entity/list': {
                          tmplName,
                          page: page ?? 1,
                          perPage: perPage ?? 10,
                        },
                      });
                    },
                  },
                ],
              },
            },
          },
        ],
        columns: [
          {
            name: 'tmplId',
            label: '编号',
            width: '130px',
            fixed: 'left'
          },
          {
            name: 'tmplName',
            label: '名称',
            type: 'tooltip-wrapper',
            // classNameExpr: 'tableClassNameExpr',
            width: '250px',
            // innerStyle: {
            //   maxWidth: `${180}px`,
            //   textOverflow: 'ellipsis',
            //   display: 'inline-block',
            //   overflow: 'hidden',
            //   whiteSpace: 'nowrap',
            //   marginTop: '7px',
            // },
            body: {
              type: 'tpl',
              tpl: `<a href="${window.location.origin}/htestautoui/#/template/detail/\${taskId}/\${entityId}">\${name}</a>`,
            },
            content: '${tmplName || "-"}',
          },
          {
            name: 'appName',
            label: '应用名',
          },
          {
            name: 'typeList',
            label: '模板类型',
            type: 'mapping',
            map: CASE_ENTITY_TYPE_OBJ,
          },
          {
            name: 'execEngine',
            label: '执行引擎',
          },
          {
            name: 'scriptType',
            label: '脚本语言',
          },
          {
            name: 'owner',
            label: '负责人',
            width: '100px'
          },
          {
            name: 'statusList',
            label: '状态',
            // type: 'mapping',
            // map: TASK_ENTITY_STATUS_OBJ,
          },
          {
            name: 'source',
            label: '模板来源',
            type: 'mapping',
            map: TASK_ENTITY_SOURCE_TYPE_OBJ,
          },
          {
            name: 'updatedAt',
            label: '更新时间',
            type: 'date',
            valueFormat: 'x',
            format: 'YYYY-MM-DD HH:mm:ss',
            width: '150px'
          },
          {
            type: 'operation',
            label: '操作',
            width: '60px',
            fixed: 'right',
            buttons: [
              {
                type: 'button',
                icon: 'fa fa-trash-o',
                level: 'link',
                actionType: 'dialog',
                tooltip: {
                  content: '删除',
                  placement: 'top',
                  tooltipTheme: 'dark',
                },
                dialog: {
                  title: '提示',
                  showCloseButton: false,
                  body: '确认删除该条数据吗？\r 请慎重操作，系统不支持恢复！',
                  onEvent: {
                    confirm: {
                      actions: [
                        {
                          actionType: 'custom',
                          script(_: any, doAction: any, e: any) {
                            console.log( e?.data?.id, " e?.data?.i====")
                            doAction({
                              actionType: 'ajax',
                              args: {
                                api: {
                                  url: unAttachTestEntity(taskId),
                                  method: 'get',
                                  data: {
                                    entityId: e?.data?.entityId,
                                  },
                                  adaptor(payload: any, res: any) {
                                    const { code, message: msg } = res;
                                    if (Number(code) === 10000) {
                                      doAction({
                                        actionType: 'reload',
                                        componentId: 'task_template_dev_service',
                                      });
                                      message.success(msg || '删除成功');
                                    } else message.error(msg || '删除失败');
                                    return {
                                      status: Number(code) === 10000 ? 0 : code,
                                      // message: msg,
                                      data: payload,
                                    };
                                  },
                                },
                              },
                            });
                          }
                        },
                      ],
                    },
                  },
                }
              },
            ],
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
        ],
        source: '${list}',
      },
    ],
  };
};
