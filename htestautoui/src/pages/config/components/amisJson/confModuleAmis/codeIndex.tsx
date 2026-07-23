/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-模块-代码-Amis
 * @Author: chenjincheng@lattebank.com
 * @Date: 2025-03-19 11:39:07
 */

import {
  downloadConfFunctionModuleCodeDetail, getConfModule,
} from "@/service";
import {formatRes} from "@/pages/task/utils";
import '../index.less'
import $http from "@/utils/request";


export const ConfFunctionModuleCodeAmis = (moduleId: any, setTitleInfo: any) => {

  return {
    type: 'page',
    id: 'confFunctionModuleCodeDetail_page',
    className: 'conf-datasource-details',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getConfModule(moduleId),
      data: {},
      tdata: {
        isLoad: '${isLoad}',
      },
      requestAdaptor(payload: any) {
        payload?.tdata?.isLoad && setTitleInfo({loading: true});
        return payload;
      },
      adaptor: async (payload: any, res: any, apis: any) => {
        apis?.tdata?.isLoad &&
        setTitleInfo({
          loading: false,
          name: payload?.functionName,
        });
        return formatRes(
          {
            ...payload,
            isLoad: false,
          },
          res,
        );
      },
    },
    body: [
      {
        type: 'form',
        id: 'baseDetailForm',
        wrapWithPanel: false,
        className: 'task-static-form',
        mode: 'horizontal',
        labelWidth: 130,
        data: {
          functionNameList: '${children}'
        },
        body: [
          {
            type: 'group',
            body: [
              {
                type: 'group',
                // label: '实现代码',
                required: 'true',
                direction: 'vertical',
                body: [
                  // {
                  //   type: 'button',
                  //   label: '下载',
                  //   size: 'sm',
                  //   level: 'primary',
                  //   className: 'downloadClassName',
                  //   actionType: 'ajax',
                  //   api: {
                  //     url: downloadConfFunctionModuleCodeDetail(moduleId),
                  //     method: 'get',
                  //     data: {
                  //       // codeDetail: '${codeDetail | raw}'
                  //     },
                  //     adaptor: (payload: any, res: any) => {
                  //       const {code, message} = res;
                  //       if (code === 10000) {
                  //         Message.success('代码下载成功成功！');
                  //       } else {
                  //         Message.warning(message);
                  //       }
                  //       return {
                  //         status: code === 10000 ? 0 : code,
                  //         msg: message,
                  //         data: {
                  //           // type,
                  //         },
                  //       };
                  //     },
                  //   },
                  // },
                  {
                    type: "button",
                    label: "下载",
                    size: 'sm',
                    level: 'primary',
                    className: 'downloadClassName',
                    onEvent: {
                      click: {
                        actions: [
                          {
                            actionType: "custom",
                            script: () => {
                              $http.download(
                                `/htestauto/conf/function/module/download/${moduleId}`
                              );
                            },
                          },
                        ],
                      },
                    },
                  },
                  {
                    type: 'editor',
                    name: 'codeDetail',
                    label: false,
                    required: true,
                    disabled: true,
                    editorTheme: 'vs-dark',
                    placeholder: '请输入',
                    language: 'python',
                    size: 'xl'
                  }
                ]
              }
            ],
          }
        ],
      },
    ],
  };
}
