import {useState} from 'react';
import {useModel} from 'umi';
import { message } from 'antd';
import '../index.less';
import {batchEditCaseStatus, getMockInterfaceSceneLogList} from "@/service";
import {MOCK_LOG_IS_CURRENT_ENUM, MOCK_LOG_IS_CURRENT_OBJ} from "@/pages/mockScene/constant";
import StandardMockSceneLogListModel from "@/pages/mockScene/components/amisJson/model/StandardMockSceneLogListModel";
import {TASK_CASE_TYPE_ENUM} from "@/pages/task/constant";

export const MockSceneReqListDetailAmis = (sceneId: any, interfaceId: any) => {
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
        id: 'mockSceneReqListDetail',
        className: 'crudCss',
        syncLocation: true,
        columnsTogglable: false,
        copyable: true,
        multiple: false,
        pickerMode: false,
        silentPolling: true,
        perPage:
          searchData['/htestautoui/#/standard/mock/interface/log/scene/list']?.perPage || 10,
        api: {
          method: 'post',
          url: getMockInterfaceSceneLogList,
          data: {
            sceneId: sceneId,
            isCurScene: '${isCurScene}',
            interfaceId: interfaceId,
            pageNum: isFirst
              ? searchData['/htestautoui/#/standard/mock/interface/log/scene/list']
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
                        componentId: `mockSceneReqListDetail`,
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
            name: 'appName',
            label: '调用应用',
          },
          {
            name: 'createdAt',
            label: '调用时间',
            type: 'date',
            valueFormat: 'x',
            format: 'YYYY-MM-DD HH:mm:ss',
          },
          {
            name: 'isCurScene',
            label: '是否当前场景',
            type: 'mapping',
            itemSchema: {
              type: "tag",
              label: "${label}",
              color: "${color}"
            },
            headSearchable: {
              type: 'checkboxes',
              name: 'isCurScene',
              options: MOCK_LOG_IS_CURRENT_ENUM,
              label: false,
              inline: false,
            },
            map: MOCK_LOG_IS_CURRENT_OBJ,
          },
          {
            name: 'sceneName',
            label: '场景名称',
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
                dialog: StandardMockSceneLogListModel(),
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
