import {useState} from 'react';
import {useModel} from 'umi';
import '../../index.less'
import TaskCenterRunLogModel from "@/pages/TaskCenter/components/model/TaskCenterRunLogModel";
import {getTaskExecutionLogList} from "@/service/taskCenter";
import {
  PROCESS_TYPE_OBJ,
  PROCESS_RESULT_STYLE_OBJ
} from "@/pages/TaskCenter/constant";


export const taskCenterRunLog = (taskId: any) => {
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
        id: 'taskCenterRunLogListDetail',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        multiple: false,
        pickerMode: false,
        silentPolling: true,
        perPage:
          searchData['/htestconfig/#/task/execution/log/list']?.perPage || 10,
        api: {
          method: 'post',
          url: getTaskExecutionLogList,
          data: {
            taskId: taskId,
            isCurScene: '${isCurScene}',
            pageNum: isFirst
              ? searchData['/htestconfig/#/task/execution/log/list']
              ?.page || 1
              : '${page}',
            pageSize: '${perPage}',
          },
          tdata: {},
          adaptor: async (payload: any, res: any, api: any) => {
            setIsFirst(false);
            const {list, total, pageNum} = payload;
            let isHasInit = false;
            return {
              list,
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
            type: 'button',
            className: 'searchWidth',
            rightIcon: 'fa fa-refresh',
            level: 'link',
            tooltip: {
              content: '刷新',
              placement: 'top',
              tooltipTheme: 'dark',
            },
            onEvent: {
              click: {
                actions: [
                  {
                    actionType: 'custom',
                    script(_: any, doAction: any, e: any) {
                      doAction({
                        actionType: 'reload',
                        componentId: `taskCenterRunLogListDetail`,
                      });
                    }
                  },
                ],
              },
            },
          },
        ],
        columns: [
          {
            name: 'processType',
            label: '处理类型',
            type: 'mapping',
            map: PROCESS_TYPE_OBJ,
            width: '150px',
          },
          {
            name: 'processResult',
            label: '处理结果',
            type: 'mapping',
            itemSchema: {
              type: "tag",
              label: "${label}",
              color: "${color}",
            },
            map: PROCESS_RESULT_STYLE_OBJ,
          },
          {
            name: 'resultDetail',
            label: '结果详情',
            type: 'tpl',
            tpl: '${resultDetail || "-"}',
          },
          {
            name: 'startTime',
            label: '开始时间',
            type: 'datetime',
            valueFormat: 'YYYY-MM-DDTHH:mm:ss',
            format: 'YYYY-MM-DD HH:mm:ss',
          },
          {
            name: 'endTime',
            label: '结束时间',
            type: 'datetime',
            valueFormat: 'YYYY-MM-DDTHH:mm:ss',
            format: 'YYYY-MM-DD HH:mm:ss',
          },
          {
            type: 'operation',
            label: '操作',
            buttons: [
              {
                type: 'button',
                label: '详情',
                level: 'link',
                actionType: 'dialog',
                tooltip: {
                  content: '详情',
                  placement: 'top',
                  tooltipTheme: 'dark',
                },
                dialog: TaskCenterRunLogModel(),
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
