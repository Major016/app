import React, {useState} from 'react';
import {useModel} from 'umi';
import {splicingTaskNumber} from "@/pages/task/utils";
import {addConfModuleFunction, getModuleFunList} from "@/service";
import {
  CONF_ENTRY_STATUS_STYLE_OBJ,
} from "@/pages/config/constant";
import {getPreviousRoute} from "@/utils/route";
import {ScopedContext} from '@dataseed/amis';

export const ConfFunctionFunListAmis = (moduleId: any) => {
  const [isFirst, setIsFirst] = useState(true);
  const { searchData, setSearchData } = useModel('useSearchParams', (model) => {
    const fromBackPages = [
      '/dataSetTaskManagement/taskDetail',
    ];
    const path = getPreviousRoute()?.path;
    console.log(path, "path=====")
    /**
     * 监听路由变化，如果是从详情页返回，不清空搜索条件
     */
    return {
      searchData: fromBackPages.indexOf(path) !== -1 ? model?.searchData : {},
      setSearchData: model?.setSearchData,
    };
  });

  return {
    type: 'container',
    body: [
      {
        label: "新增",
        type: "button",
        actionType: "dialog",
        level: "primary",
        closeOnEsc: true,
        size: "sm",
        dialog: {
          title: "新增函数",
          size: "lg",
          data: {
            inputCodeDetail: "import time\nimport htest_xxx\n \ndef func_example(param_a, param_b, param_c):\n    \"\"\"\n    函数功能描述...\n    :param param_a: 参数描述...\n    :param param_b: 参数描述...\n    :param param_c: 参数描述...\n    :return: 返回描述...\n    \"\"\"\n    # 开始你的逻辑代码...^_^"
          },
          body: {
            type: "form",
            // api: "post:/htestauto/module/sub/func/add",
            api: {
              method: 'post',
              url: addConfModuleFunction,
              data: {
                parentId: moduleId,
                name: '${inputName}',
                codeDetail: '${inputCodeDetail}'
              },
              adaptor(payload: any, res: any) {
                const {code, message: msg} = res;
                if (Number(code) === 10000) {
                  const scopedContext: any = ScopedContext;
                  scopedContext?._currentValue
                    ?.getComponentById('conf_module_function_list_service')
                    ?.reload?.();
                }
                return {
                  status: Number(code) === 10000 ? 0 : code,
                  message: msg,
                  data: payload,
                };
              },
            },
            data: {
              parentId: moduleId,
            },
            body: [
              {
                type: "input-text",
                name: "inputName",
                label: "功能",
                required: true,
                placeholder: "请输入功能"
              },
              {
                type: 'editor',
                name: 'inputCodeDetail',
                label: "逻辑",
                required: true,
                editorTheme: 'vs-dark',
                language: 'python',
                size: 'lg',
                placeholder: "function() {\n  console.log('hello world')\n}"
              },
            ]
          }
        }
      },
      {
        type: 'crud',
        name: 'subCaseList',
        id: 'conf_module_function_list_service',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        silentPolling: true,
        perPage:
          searchData[`/htestautoui/#/module/sub/func/list`]?.perPage || 10,
        saveOrderApi: {},
        headerToolbar: [
          {
            type: 'search-box',
            name: 'caseName',
            className: 'searchWidth',
            clearable: true,
            placeholder: '请输入函数名或功能，模糊搜索',
            onEvent: {
              search: {
                actions: [
                  {
                    actionType: 'custom',
                    script(context: any, doAction: any, e: any) {
                      const {caseName} = e.data;
                      const {page, perPage} = e.data.__super.__super.__super;
                      setSearchData({
                        '/htestautoui/#/module/sub/func/list': {
                          caseName,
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
        api: {
          method: 'post',
          url: getModuleFunList,
          data: {
            search: '${caseName}',
            moduleId: moduleId,
            pageNum: isFirst
              ? searchData[`/htestautoui/#/module/sub/func/list`]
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

            const newList = list?.map((item: any, index: number) => ({
              ...item,
              taskNumber: splicingTaskNumber(item?.taskId),
              serialNumber: index + 1,
              statusList: item?.status,
              typeList: item?.type,
              totalCase: item?.total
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
        filter: false,
        columns: [
          {
            name: 'serialNumber',
            label: '编号',
            width: '30px',
          },
          {
            name: 'functionName',
            label: '函数',
            type: 'tooltip-wrapper',
            innerStyle: {
              textOverflow: 'ellipsis',
              display: 'inline-block',
              overflow: 'hidden',
              whiteSpace: 'nowrap',
              marginTop: '7px',
            },
            body: {
              type: 'tpl',
              tpl: `<a href="${window.location.origin}/htestautoui/#/config/function/detail/\${parentId}/\${id}?activeTab=1">\${functionName}</a>`,
            },
            content: '${functionName || "-"}',
          },
          {
            name: 'name',
            label: '功能',
          },
          {
            name: 'statusList',
            label: '状态',
            type: 'mapping',
            itemSchema: {
              type: "tag",
              label: "${label}",
              color: "${color}"
            },
            map: CONF_ENTRY_STATUS_STYLE_OBJ,
          },
          {
            name: 'owner',
            label: '负责人',
          },
          {
            name: 'updatedAt',
            label: '更新时间',
            type: 'date',
            valueFormat: 'x',
            format: 'YYYY-MM-DD HH:mm:ss',
          }
        ],
        alwaysShowPagination: false,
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
