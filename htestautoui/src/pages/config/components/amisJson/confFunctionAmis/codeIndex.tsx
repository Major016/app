/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  配置模块-函数-详情-Amis
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-04-19 11:39:07
 */

import {
  getConfFunction, saveConfFunctionCode, testConfModuleFunctionCode,
  updateConfFunction
} from "@/service";
import {formatRes} from "@/pages/task/utils";
import {message as Message} from 'antd';
import '../index.less'
import {buildDebugParam} from "@/pages/config/utils";
import {reloadComponent} from "@/utils";
import {DATE_FORMAT_S} from "@/common";


export const ConfFunctionCodeAmis = (functionId: any, setTitleInfo: any) => {

  return {
    type: 'page',
    id: 'confFunctionCodeDetail_page',
    className: 'conf-datasource-details',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getConfFunction(functionId),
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
                body: [
                  {
                    type: 'group',
                    // label: '实现代码',
                    required: 'true',
                    direction: 'vertical',
                    body: [
                      // {
                      //   type: 'button',
                      //   label: '测试',
                      //   size: 'sm',
                      //   level: 'primary',
                      //   className: 'downloadClassName',
                      //   actionType: 'ajax',
                      //   api: {
                      //     url: testConfModuleFunctionCode(functionId),
                      //     method: 'put',
                      //     data: {
                      //       codeDetail: '${codeDetail | raw}'
                      //     },
                      //     adaptor: (payload: any, res: any) => {
                      //       const {code, message} = res;
                      //       if (code === 10000) {
                      //         Message.success('实现代码测试成功！');
                      //         reloadComponent('confFunctionCodeDetail_page');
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
                        type: 'button',
                        label: '保存',
                        size: 'sm',
                        level: 'primary',
                        className: 'downloadClassName',
                        actionType: 'ajax',
                        api: {
                          url: saveConfFunctionCode(functionId),
                          method: 'put',
                          data: {
                            codeDetail: '${codeDetail | raw}'
                          },
                          adaptor: (payload: any, res: any) => {
                            const {code, message} = res;
                            if (code === 10000) {
                              Message.success('实现代码保存成功！');
                              reloadComponent('confFunctionCodeDetail_page');
                            }
                            return {
                              status: code === 10000 ? 0 : code,
                              msg: message,
                              data: {
                                // type,
                              },
                            };
                          },
                        },
                      },
                      {
                        type: 'editor',
                        name: 'codeDetail',
                        label: false,
                        required: true,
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
          }
        ],
      },
    ],
  };
}
