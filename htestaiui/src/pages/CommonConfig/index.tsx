/* eslint-disable no-template-curly-in-string */
/*
 * @Description: 通用配置管理页面
 * @Author: system
 * @Date: 2024-12-19
 */

import { render as renderAmis } from '@dataseed/amis';
import React from 'react';
import { env } from '@/utils/amisEnv';
import { message as Message } from 'antd';
import { reloadComponent } from '@/utils/common';
import { DATE_FORMAT_S } from '@/common';
import $http from '@lattebank/webadmin-http';
import './index.less';

const CommonConfigPage = () => {
  const amisJson = {
    type: 'page',
    id: 'commonConfig_page',
    className: 'common-config-page',
    body: [
      {
        type: 'crud',
        id: 'commonConfig_crud',
        api: {
          method: 'post',
          url: '/htestconfig/common/config/list',
          adaptor: (payload: any, res: any) => {
            const { code } = res;
            // PageInfo 结构：{ list: [], total: 0, pageNum: 1, pageSize: 10, ... }
            const pageInfo = payload || {};
            return {
              status: code === 10000 ? 0 : code,
              msg: res.message,
              data: {
                items: pageInfo.list || pageInfo.items || [],
                total: pageInfo.total || 0,
              },
            };
          },
        },
        headerToolbar: [
          {
            type: 'button',
            label: '新增配置',
            level: 'primary',
            actionType: 'dialog',
            dialog: {
              title: '新增配置',
              size: 'lg',
              body: {
                type: 'form',
                api: {
                  method: 'post',
                  url: '/htestconfig/common/config/add',
                  adaptor: (payload: any, res: any) => {
                    const { code, message: msg } = res;
                    if (Number(code) === 10000) {
                      Message.success(msg || '新增成功');
                      reloadComponent('commonConfig_crud');
                    } else {
                      Message.error(msg || '新增失败');
                    }
                    return {
                      status: Number(code) === 10000 ? 0 : code,
                      msg,
                      data: payload,
                    };
                  },
                },
                body: [
                  {
                    type: 'input-text',
                    name: 'configKey',
                    label: '配置键',
                    required: true,
                    placeholder: '请输入配置键（唯一标识）',
                    validations: {
                      maxLength: 128,
                    },
                    validationErrors: {
                      maxLength: '配置键长度不能超过128个字符',
                    },
                  },
                  {
                    type: 'textarea',
                    name: 'description',
                    label: '描述',
                    placeholder: '请输入配置描述',
                    minRows: 2,
                    maxRows: 5,
                  },
                  {
                    type: 'textarea',
                    name: 'configValue',
                    label: '配置值',
                    placeholder: '请输入配置值',
                    minRows: 3,
                    maxRows: 10,
                  },
                  {
                    type: 'switch',
                    name: 'isEnabled',
                    label: '是否启用',
                    value: 1,
                    trueValue: 1,
                    falseValue: 0,
                    onText: '启用',
                    offText: '禁用',
                  },
                ],
              },
            },
          }
        ],
        footerToolbar: ['statistics', 'pagination'],
        perPage: 10,
        defaultParams: {
          isDel: 0,
        },
        filter: false,
        columns: [
          {
            name: 'id',
            label: 'ID',
            width: 80,
            type: 'tpl',
            tpl: '${id}',
          },
          {
            name: 'configKey',
            label: '配置键',
            width: 200,
            searchable: true,
            type: 'tpl',
            tpl: '<span class="text-primary">${configKey}</span>',
          },
          {
            name: 'configValue',
            label: '配置值',
            width: 300,
            type: 'tpl',
            tpl: '${configValue | truncate:50}',
            popOver: {
              trigger: 'hover',
              body: {
                type: 'tpl',
                tpl: '${configValue}',
              },
            },
          },
          {
            name: 'description',
            label: '描述',
            width: 200,
            type: 'tpl',
            tpl: '${description || "-"}',
            popOver: {
              trigger: 'hover',
              body: {
                type: 'tpl',
                tpl: '${description}',
              },
            },
          },
          {
            name: 'isEnabled',
            label: '启用状态',
            width: 100,
            type: 'tpl',
            tpl: '<span class="label label-${isEnabled == 1 ? "success" : "danger"}">${isEnabled == 1 ? "启用" : "禁用"}</span>',
          },
          {
            name: 'createdBy',
            label: '创建人',
            width: 120,
            type: 'tpl',
            tpl: '${createdBy || "-"}',
          },
          {
            name: 'updatedBy',
            label: '更新人',
            width: 120,
            type: 'tpl',
            tpl: '${updatedBy || "-"}',
          },
          {
            type: 'static-date',
            name: 'createdAt',
            label: '创建时间',
            width: 180,
            valueFormat: 'x',
            format: DATE_FORMAT_S,
          },
          {
            type: 'static-date',
            name: 'updatedAt',
            label: '更新时间',
            width: 180,
            valueFormat: 'x',
            format: DATE_FORMAT_S,
          },
          {
            type: 'operation',
            label: '操作',
            width: 200,
            fixed: 'right',
            buttons: [
              {
                type: 'button',
                label: '编辑',
                level: 'link',
                actionType: 'dialog',
                dialog: {
                  title: '编辑配置',
                  size: 'lg',
                  body: {
                    type: 'form',
                    initApi: {
                      method: 'get',
                      url: '/htestconfig/common/config/${id}',
                      adaptor: (payload: any, res: any) => {
                        const { code } = res;
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: res.message,
                          data: payload || {},
                        };
                      },
                    },
                    api: {
                      method: 'put',
                      url: '/htestconfig/common/config/update',
                      adaptor: (payload: any, res: any) => {
                        const { code, message: msg } = res;
                        if (Number(code) === 10000) {
                          Message.success(msg || '修改成功');
                          reloadComponent('commonConfig_crud');
                        } else {
                          Message.error(msg || '修改失败');
                        }
                        return {
                          status: Number(code) === 10000 ? 0 : code,
                          msg,
                          data: payload,
                        };
                      },
                    },
                    body: [
                      {
                        type: 'input-text',
                        name: 'id',
                        hidden: true,
                      },
                      {
                        type: 'input-text',
                        name: 'configKey',
                        label: '配置键',
                        required: true,
                        disabled: true,
                        placeholder: '配置键不可修改',
                      },
                      {
                        type: 'textarea',
                        name: 'configValue',
                        label: '配置值',
                        placeholder: '请输入配置值',
                        minRows: 3,
                        maxRows: 10,
                      },
                      {
                        type: 'textarea',
                        name: 'description',
                        label: '描述',
                        placeholder: '请输入配置描述',
                        minRows: 2,
                        maxRows: 5,
                      },
                      {
                        type: 'switch',
                        name: 'isEnabled',
                        label: '是否启用',
                        trueValue: 1,
                        falseValue: 0,
                        onText: '启用',
                        offText: '禁用',
                      },
                    ],
                  },
                },
              },
              {
                type: 'button',
                label: '${isEnabled == 1 ? "禁用" : "启用"}',
                level: 'link',
                actionType: 'ajax',
                api: {
                  method: 'put',
                  url: '/htestconfig/common/config/update',
                  data: {
                    id: '${id}',
                    isEnabled: '${isEnabled == 1 ? 0 : 1}',
                  },
                  adaptor: (payload: any, res: any) => {
                    const { code, message: msg } = res;
                    if (Number(code) === 10000) {
                      Message.success(msg || '操作成功');
                      reloadComponent('commonConfig_crud');
                    } else {
                      Message.error(msg || '操作失败');
                    }
                    return {
                      status: Number(code) === 10000 ? 0 : code,
                      msg,
                      data: payload,
                    };
                  },
                },
                confirmText: '确定要${isEnabled == 1 ? "禁用" : "启用"}该配置吗？',
              }
            ],
          },
        ],
        bulkActions: [
          {
            type: 'button',
            label: '批量删除',
            level: 'danger',
            actionType: 'custom',
            script: (context: any, doAction: any, e: any) => {
              // amis CRUD 的批量操作会自动传递选中的 ids
              const ids = context?.ids || e?.context?.ids || [];
              if (!ids || ids.length === 0) {
                Message.warning('请先选择要删除的配置');
                return;
              }

              // 循环调用删除接口
              const deletePromises = ids.map((id: any) => {
                return $http.delete(`/htestconfig/common/config/${id}`)
                  .then((res: any) => {
                    if (Number(res?.code) === 10000) {
                      return Promise.resolve();
                    } else {
                      return Promise.reject(res?.message || '删除失败');
                    }
                  })
                  .catch((err: any) => {
                    return Promise.reject(err?.message || '删除失败');
                  });
              });

              Promise.all(deletePromises)
                .then(() => {
                  Message.success('批量删除成功');
                  reloadComponent('commonConfig_crud');
                })
                .catch((err) => {
                  Message.error(err || '批量删除失败');
                  reloadComponent('commonConfig_crud');
                });
            },
            confirmText: '确定要删除选中的配置吗？删除后不可恢复！',
          },
        ],
      },
    ],
  };

  return (
    <div style={{ height: '100%' }}>
      {renderAmis(amisJson, {}, env)}
    </div>
  );
};

export default CommonConfigPage;

