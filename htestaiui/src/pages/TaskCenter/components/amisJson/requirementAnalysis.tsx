/* eslint-disable no-template-curly-in-string */
/*
 * @Description: 任务中心-详情-需求分析-Amis
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-17 10:00:00
 */

import { message as Message } from 'antd';
import { reloadComponent } from '@/utils/common';
import './index.less';
import {DATE_FORMAT_S} from "@/common";

export const TaskCenterRequirementAnalysisAmis = (taskId: any) => {
  return {
    type: 'page',
    id: 'taskCenterRequirementAnalysis_page',
    className: 'requirement-analysis-page',
    initApi: {
      method: 'get',
      url: `/htestconfig/task/requirement/analysis/detail/${taskId}`,
      adaptor: (payload: any, res: any) => {
        const { code } = res;
        return {
          status: code === 10000 ? 0 : code,
          msg: res.message,
          data: payload || {},
        };
      },
    },
    body: [
      {
        type: 'form',
        id: 'requirementAnalysisForm',
        wrapWithPanel: false,
        className: 'task-static-form',
        mode: 'horizontal',
        labelWidth: 130,
        visibleOn: '${id}',
        body: [
          // 需求概述
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '需求概述',
                name: 'requirementOverview',
              },
            ],
          },
          // 综合评分和质量评级
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '综合评分',
                name: 'totalScore',
              },
              {
                type: 'static',
                label: '质量评级',
                name: 'qualityRating',
                labelRemark: {
                  type: 'remark',
                  content:
                    '<div class="remark-body">质量评级具体规则可查看：<br /><a href="http://wiki.caijj.net/pages/viewpage.action?pageId=392692120" target="_blank">需求质量评价体系</a></div>',
                }
              }
            ],
          },
          // 核心建议
          {
            type: 'group',
            body: [
              {
                type: 'textarea',
                label: '核心建议',
                name: 'coreSuggestion',
              },
            ],
          },
          // 评分依据表格
          {
            type: 'input-table',
            name: 'scoreDetailList',
            label: '评分依据',
            editable: false,
            addable: false,
            removable: false,
            columnsTogglable: false,
            showTableAddBtn: false,
            columns: [
              {
                name: 'dimension',
                label: '评价维度',
                quickEdit: false,
              },
              {
                name: 'weight',
                label: '权重(%)',
                quickEdit: false,
              },
              {
                name: 'score',
                label: '得分(1~10)',
                quickEdit: false,
              },
              {
                name: 'scoreReason',
                label: '评价依据（AI自动生成）',
                quickEdit: false,
              },
            ],
          },
          // 需求亮点表格
          {
            type: 'input-table',
            name: 'highlightList',
            id: 'highlights_table',
            label: '需求亮点',
            resizable: true,
            editable: true,
            addable: true,
            removable: true,
            columnsTogglable: false,
            showTableAddBtn: false,
            columns: [
              {
                name: 'category',
                label: '亮点类别',
                required: true,
                fixed: 'left',
                quickEdit: {
                  required: true,
                },
              },
              {
                name: 'description',
                label: '亮点描述',
                width: '30%',
                required: true,
                quickEdit: {
                  required: true,
                },
              },
              {
                name: 'sourceQuote',
                label: '来源（PRD原文引用）',
                required: true,
                quickEdit: {
                  required: true,
                },
              },
              {
                name: 'createdBy',
                label: '创建人',
                quickEdit: {
                  required: false,
                },
              },
              {
                name: 'updatedBy',
                label: '更新人',
                quickEdit: {
                  required: false,
                },
              },
              {
                type: 'static-date',
                name: 'createdAt',
                label: '创建时间',
                valueFormat: 'x',
                format: DATE_FORMAT_S,
                quickEdit: {
                  required: false,
                },
              },
              {
                type: 'static-date',
                name: 'updatedAt',
                label: '更新时间',
                valueFormat: 'x',
                format: DATE_FORMAT_S,
                quickEdit: {
                  required: false,
                },
              },
            ],
            needConfirm: true,
            onEvent: {
              addConfirm: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      doAction({
                        actionType: 'ajax',
                        args: {
                          api: {
                            url: `/htestconfig/task/requirement/highlight-risk/add`,
                            method: 'post',
                            data: {
                              ...e?.context?.data?.item,
                              analysisId: '${id}',
                              type: 1
                            },
                            adaptor(payload: any, res: any) {
                              const { code, message: msg } = res;
                              if (Number(code) === 10000) {
                                Message.success(msg || '新增成功');
                                reloadComponent('taskCenterRequirementAnalysis_page');
                              } else {
                                Message.error(msg || '新增失败');
                                reloadComponent('taskCenterRequirementAnalysis_page');
                              }
                              return {
                                status: Number(code) === 10000 ? 0 : code,
                                data: payload,
                              };
                            },
                          },
                        },
                      });
                    },
                  },
                ],
              },
              editConfirm: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      if (e?.context?.data?.item?.id) {
                        doAction({
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: `/htestconfig/task/requirement/highlight-risk/update`,
                              method: 'put',
                              data: {
                                ...e?.context?.data?.item,
                                analysisId: '${id}',
                                type: 1
                              },
                              adaptor(payload: any, res: any) {
                                const { code, message: msg } = res;
                                if (Number(code) === 10000) {
                                  Message.success(msg || '修改成功');
                                  reloadComponent('taskCenterRequirementAnalysis_page');
                                } else {
                                  Message.error(msg || '修改失败');
                                  reloadComponent('taskCenterRequirementAnalysis_page');
                                }
                                return {
                                  status: Number(code) === 10000 ? 0 : code,
                                  data: payload,
                                };
                              },
                            },
                          },
                        });
                      }
                    },
                  },
                ],
              },
              delete: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      if (e?.context?.data?.item?.id) {
                        doAction({
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: `/htestconfig/task/requirement/highlight-risk/delete`,
                              method: 'post',
                              data: { ...e?.context?.data?.item },
                              adaptor(payload: any, res: any) {
                                const { code, message: msg } = res;
                                if (Number(code) === 10000) {
                                  Message.success(msg || '删除成功');
                                } else {
                                  Message.error(msg || '删除失败');
                                  reloadComponent('taskCenterRequirementAnalysis_page');
                                }
                                return {
                                  status: Number(code) === 10000 ? 0 : code,
                                  message: msg,
                                  data: payload,
                                };
                              },
                            },
                          },
                        });
                      }
                    },
                  },
                ],
              },
            },
          },
          // 潜在风险表格
          {
            type: 'group',
            body: [
              {
                type: 'group',
                label: '潜在风险',
                required: 'true',
                direction: 'vertical',
                body: [
                  {
                    type: 'button',
                    label: '批量提报',
                    // icon: 'fa fa-plus',
                    size: 'xs',
                    level: 'success',
                    className: 'batchSubmitClass',
                    actionType: 'ajax',
                    // api: {
                    //   url: "updateConfFunction(functionId)",
                    //   method: 'put',
                    //   data: {
                    //     codeDetail: '${codeDetail | raw}'
                    //   },
                    //   adaptor: (payload: any, res: any) => {
                    //     const {code, message} = res;
                    //     if (code === 10000) {
                    //       Message.success('实现代码保存成功！');
                    //     }
                    //     return {
                    //       status: code === 10000 ? 0 : code,
                    //       msg: message,
                    //       data: {
                    //         // type,
                    //       },
                    //     };
                    //   },
                    // },
                  },
                  {
                    type: 'input-table',
                    resizable: true,
                    name: 'riskList',
                    id: 'risks_table',
                    label: false,
                    editable: true,
                    addable: true,
                    removable: true,
                    selectable: true,
                    multiple: true,
                    columnsTogglable: false,
                    showTableAddBtn: false,
                    columns: [
                      {
                        name: 'category',
                        label: '风险大类',
                        required: true,
                        fixed: 'left',
                        width: '120px',
                        quickEdit: {
                          required: true,
                        },
                      },
                      {
                        name: 'subCategory',
                        label: '风险子类',
                        required: true,
                        width: '120px',
                        quickEdit: {
                          required: true,
                        },
                      },
                      {
                        name: 'severityLevel',
                        label: '严重等级',
                        width: '80px',
                        required: true,
                        quickEdit: {
                          required: true,
                        },
                      },
                      {
                        name: 'description',
                        label: '风险描述',
                        width: '320px',
                        required: true,
                        quickEdit: {
                          required: true,
                        },
                      },
                      {
                        name: 'sourceQuote',
                        label: '来源（PRD原文引用）',
                        width: '220px',
                        quickEdit: {
                          required: false,
                        },
                      },
                      {
                        name: 'improvementSuggestion',
                        label: '改进建议',
                        width: '320px',
                        quickEdit: {
                          required: false,
                        },
                      },
                      {
                        name: 'createdBy',
                        label: '创建人',
                        width: '5%',
                        quickEdit: {
                          required: false,
                        },
                      },
                      {
                        name: 'updatedBy',
                        label: '更新人',
                        width: '5%',
                        quickEdit: {
                          required: false,
                        },
                      },
                      {
                        type: 'static-date',
                        name: 'createdAt',
                        label: '创建时间',
                        valueFormat: 'x',
                        format: DATE_FORMAT_S,
                        quickEdit: {
                          required: false,
                        },
                      },
                      {
                        type: 'static-date',
                        name: 'updatedAt',
                        label: '更新时间',
                        valueFormat: 'x',
                        format: DATE_FORMAT_S,
                        quickEdit: {
                          required: false,
                        },
                      },
                    ],
                    needConfirm: true,
                    onEvent: {
                      addConfirm: {
                        actions: [
                          {
                            actionType: 'custom',
                            script: (context: any, doAction: any, e: any) => {
                              doAction({
                                actionType: 'ajax',
                                args: {
                                  api: {
                                    url: `/htestconfig/task/requirement/highlight-risk/add`,
                                    method: 'post',
                                    data: {
                                      ...e?.context?.data?.item,
                                      analysisId: '${id}',
                                      type: 2
                                    },
                                    adaptor(payload: any, res: any) {
                                      const { code, message: msg } = res;
                                      if (Number(code) === 10000) {
                                        Message.success(msg || '新增成功');
                                        reloadComponent('taskCenterRequirementAnalysis_page');
                                      } else {
                                        Message.error(msg || '新增失败');
                                        reloadComponent('taskCenterRequirementAnalysis_page');
                                      }
                                      return {
                                        status: Number(code) === 10000 ? 0 : code,
                                        data: payload,
                                      };
                                    },
                                  },
                                },
                              });
                            },
                          },
                        ],
                      },
                      editConfirm: {
                        actions: [
                          {
                            actionType: 'custom',
                            script: (context: any, doAction: any, e: any) => {
                              if (e?.context?.data?.item?.id) {
                                doAction({
                                  actionType: 'ajax',
                                  args: {
                                    api: {
                                      url: `/htestconfig/task/requirement/highlight-risk/update`,
                                      method: 'put',
                                      data: {
                                        ...e?.context?.data?.item,
                                        analysisId: '${id}',
                                        type: 2
                                      },
                                      adaptor(payload: any, res: any) {
                                        const { code, message: msg } = res;
                                        if (Number(code) === 10000) {
                                          Message.success(msg || '修改成功');
                                          reloadComponent('taskCenterRequirementAnalysis_page');
                                        } else {
                                          Message.error(msg || '修改失败');
                                          reloadComponent('taskCenterRequirementAnalysis_page');
                                        }
                                        return {
                                          status: Number(code) === 10000 ? 0 : code,
                                          data: payload,
                                        };
                                      },
                                    },
                                  },
                                });
                              }
                            },
                          },
                        ],
                      },
                      delete: {
                        actions: [
                          {
                            actionType: 'custom',
                            script: (context: any, doAction: any, e: any) => {
                              if (e?.context?.data?.item?.id) {
                                doAction({
                                  actionType: 'ajax',
                                  args: {
                                    api: {
                                      url: `/htestconfig/task/requirement/highlight-risk/delete`,
                                      method: 'post',
                                      data: { ...e?.context?.data?.item },
                                      adaptor(payload: any, res: any) {
                                        const { code, message: msg } = res;
                                        if (Number(code) === 10000) {
                                          Message.success(msg || '删除成功');
                                        } else {
                                          Message.error(msg || '删除失败');
                                          reloadComponent('taskCenterRequirementAnalysis_page');
                                        }
                                        return {
                                          status: Number(code) === 10000 ? 0 : code,
                                          message: msg,
                                          data: payload,
                                        };
                                      },
                                    },
                                  },
                                });
                              }
                            },
                          },
                        ],
                      },
                    },
                  }
                ]
              }
            ],
          },
        ],
      },
      {
        type: 'page',
        visibleOn: '${!id}',
        body: '暂无数据',
        className: 'task-default-page',
      }
    ],
  };
};
