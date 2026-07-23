/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  用例模块-前后置动作-添加前置动作弹窗
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-02-27 17:39:07
 */
import '../index.less';
import {addCaseAction, getDataSourceAllList, parseSql, taskCaseRun} from "@/service";
import {message} from 'antd'
import {quickEditIcon} from "@/components/searchIcon";
import addTestObjDialog from "@/pages/case/components/dialog/addTestObjDialog";

export default (caseId: any, addType: any) => {
  return {
    title: '新增',
    showCloseButton: false,
    showErrorMsg: false,
    size: 'lg',
    body: {
      type: 'form',
      id: 'add_pre_action_form',
      mode: 'horizontal',
      canAccessSuperData: false,
      data: {
        dataSourceList: '${dataSourceList}',
        inputParam: '${inputParam}',
        outputParam: '${outputParam}'
      },
      initApi: {
        url: getDataSourceAllList,
        method: 'post',
        data: {},
        adaptor(payload: any[]) {
          console.log(payload, "ppppppppp")
          return {
            data: {dataSourceList: payload},
          };
        },
      },
      api: {
        method: 'post',
        url: addCaseAction,
        data: {
          caseId: caseId,
          name: '${name}',
          type:  1,
          category: addType,
          datasourceId: 1,
          content: '${content}',
          executeTime: '${executeTime}',
          inputParam: '${inputParam}',
          outputParam: '${outputParam}',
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
          label: '标题',
          required: true,
          placeholder: '请输入标题',
          clearable: true,
          maxLength: 100,
        },
        {
          type: 'select',
          name: 'datasourceId',
          label: '数据源',
          id: 'form_datasourceId',
          required: true,
          placeholder: '请选择数据源',
          labelField: 'name',
          valueField: 'id',
          joinValues: false,
          extractValue: false,
          searchable: true,
          clearable: true,
          menuTpl:
            "<div class='menuTpl'>${name}</div>",
          itemHeight: 64,
          valuesNoWrap: true,
          source: '${dataSourceList}',
          onEvent: {
            change: {
              actions: [
                {
                  actionType: 'setValue',
                  componentId: 'form_datasourceId',
                  args: {
                    value: '${datasourceId}',
                  },
                },
              ],
            },
          },
        },
        {
          type: 'editor',
          name: 'content',
          label: 'SQL脚本',
          editorTheme: 'vs-dark',
          language: 'sql',
          className: 'editor_group_logic',
          inputClassName: 'editor_custom',
          id: 'editor_group_logic',
          size: 'lg',
          required: true,
          value: '${content}',
          allowFullscreen: false,
          validateOnChange: true,
          validations: {
            isRequired: true,
          },
          validationErrors: {
            isRequired: '请输入SQL',
          },
        },
        {
          type: 'static-wrapper',
          className: 'staticWrapperName',
          label: '',
          body: [
            {
              type: 'tpl',
              tpl: '*请点击',
              className: 'staticAnalysisClassName',
            },
            {
              type: 'button',
              label: '解析',
              size: 'xs',
              level: 'warning',
              // type: 'action',
              onEvent: {
                click: {
                  actions: [
                    {
                      actionType: 'custom',
                      script: (context: any, doAction: any, event: any) => {
                        // console.log()
                        doAction({
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: parseSql,
                              method: 'post',
                              data: {
                                sql: '${content}'
                              },
                              adaptor: (payload: any, res: any) => {
                                const status = Number(res?.code);
                                if (status === 10000) {
                                  console.log(payload, "pppppppppp")
                                  // message.success('解析成功！');
                                  doAction({
                                    componentId: 'add_pre_action_form',
                                    actionType: 'setValue',
                                    args: {
                                      value: {
                                        inputParam: payload?.inputParam,
                                        outputParam: payload?.outputParam
                                      }
                                    },
                                  })
                                } else {
                                  // message.error(
                                  //   res?.message || '服务端错误，请稍后再试',
                                  // );
                                }
                                return {
                                  status: status === 10000 ? 0 : status,
                                  msg: res?.message || '服务端错误，请稍后再试',
                                };
                              },
                            },
                          },
                        });
                      },
                    },
                  ],
                },
              },
            },
            {
              type: 'tpl',
              tpl: '完成对SQL的解析,(其中符合',
              className: 'staticAnalysisClassName',
            },
            {
              type: 'tpl',
              tpl: '#{参数名}',
              className: 'staticVarClassName'
            },
            {
              type: 'tpl',
              tpl: '格式的字符串会被解析为输入参数，而SELECT字段会被解析为输出参数)',
              className: 'staticAnalysisClassName',
            },
          ]
        },
        {
          type: 'static-wrapper',
          className: 'staticWrapperName',
          label: '输入参数',
          id: 'input_param_table',
          body: [
            {
              type: 'table',
              source: '$inputParam',
              itemAction: {
                type: 'button',
                actionType: 'dialog',
                dialog: {
                  title: '详情',
                  body: '当前行的数据 browser: ${browser}, version: ${version}'
                }
              },
              columns: [
                {
                  name: 'index',
                  label: '序号',
                  type: 'tpl',
                  tpl: '${index+1}',
                },
                {
                  name: 'paramName',
                  label: '参数名'
                },
                {
                  name: 'paramValue',
                  label: '参数值'
                }
              ]
            }
          ]
        },
        {
          type: 'static-wrapper',
          className: 'staticWrapperName',
          label: '输出参数',
          id: 'output_param_table',
          body: [
            {
              type: 'table',
              source: '$outputParam',
              columns: [
                {
                  name: 'index',
                  label: '序号',
                  type: 'tpl',
                  tpl: '${index+1}',
                },
                {
                  name: 'paramName',
                  label: '参数名'
                }
              ]
            }
          ]
        },
        {
          type: 'input-number',
          name: 'executeTime',
          label: '执行次数',
          required: true,
          min: '1',
          placeholder: '请输入执行次数',
          clearable: true,
          maxLength: 100,
          validateOnChange: true,
        },
      ],
    },
  }
}
