import {
  addConfAccountMac,
  deleteConfAccountMac,
  getConfAccountInfo,
  updateConfAccountInfo,
  updateConfAccountMac
} from "@/service";
import {formatRes} from "@/pages/task/utils";
import {reloadComponent} from "@/utils";
import {DATE_FORMAT_S} from "@/common";
import {message as Message} from 'antd';
import '../index.less'
import {getAlert, replacePassword, transformPassword} from "@/pages/config/utils";


export const ConfAccountDetailAmis = (accountId: any, setTitleInfo: any) => {

  return {
    type: 'page',
    id: 'confAccountInfoDetail_page',
    className: 'conf-datasource-details',
    data: {
      isLoad: true,
    },
    initApi: {
      method: 'get',
      url: getConfAccountInfo(accountId),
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
          account: payload?.account,
        });
        const { macList } = payload;
        const newMacList = macList.map((item: any) => {
          return {
            ...item,
            oldMacName: item?.macName
          }
        })
        return formatRes(
          {
            newMacList,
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
        body: [
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '账号',
                name: 'account',
                className: 'formItemTextInitStyle',
              },
              {
                type: 'static',
                label: '姓名',
                name: 'owner',
                className: 'formItemTextInitStyle',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static-password',
                label: '密码',
                name: 'password',
                className: 'formItemTextInitStyle',
                quickEdit: {
                  type: 'input-password',
                  label: '密码',
                  name: 'password',
                  revealPassword: false,
                  required: true,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfAccountInfo(accountId),
                      data: {
                        password: '${password}',
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑密码成功');
                        }
                        const {name} = apis.data;
                        setTitleInfo({
                          loading: false,
                          name: name,
                        });
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {},
                        };
                      },
                    },
                  },
                },
              },
              {
                type: 'static-password',
                label: '密钥',
                name: 'key',
                className: 'formItemTextInitStyle',
                quickEdit: {
                  type: 'input-password',
                  label: '密钥',
                  name: 'key',
                  revealPassword: false,
                  required: true,
                  maxLength: 120,
                  saveImmediately: {
                    api: {
                      method: 'put',
                      url: updateConfAccountInfo(accountId),
                      data: {
                        key: '${key}',
                      },
                      adaptor: (_: any, res: any, apis: any) => {
                        const {code, message} = res;
                        if (code === 10000) {
                          Message.success('编辑名称成功');
                        }
                        const {name} = apis.data;
                        setTitleInfo({
                          loading: false,
                          name: name,
                        });
                        return {
                          status: code === 10000 ? 0 : code,
                          msg: message,
                          data: {},
                        };
                      },
                    },
                  },
                },
              },
            ],
          },
          {
            ...getAlert('INFO'),
            style: {
              marginBottom: 0,
              marginLeft: 146,
              flex: 1,
              color: 'red'
            },
            body: '考虑账号安全，请慎重添加授权其他用户设备的MAC地址！',
          },
          {
            type: 'input-table',
            name: 'newMacList',
            id: 'new-params-id',
            label: 'MAC授权列表',
            editable: true,
            addable: true,
            removable: true,
            columnsTogglable: false,
            showTableAddBtn: false,
            columns: [
              {
                label: '设备名称',
                name: 'macName',
                required: true,
                quickEdit: {
                  required: true,
                },
                width: '50%',
              },
              {
                label: 'MAC地址',
                name: 'macAddr',
                required: true,
                quickEdit: {
                  required: true,
                  type: 'input-password',
                  revealPassword: false,
                },
                width: '50%',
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
                            url: addConfAccountMac(accountId),
                            method: 'post',
                            data: {...e?.context?.data?.item},
                            adaptor(payload: any, res: any) {
                              const { code, message: msg } = res;
                              if (Number(code) === 10000) {
                                Message.success(msg || '操作成功');
                                reloadComponent('confAccountInfoDetail_page');
                              } else {
                                Message.error(msg || '操作失败')
                                reloadComponent('confAccountInfoDetail_page');
                              }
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
                ]
              },
              editConfirm: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      if (e?.context?.data?.item?.macName) {
                        doAction({
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: updateConfAccountMac(accountId),
                              method: 'put',
                              data: {...e?.context?.data?.item},
                              adaptor(payload: any, res: any) {
                                const { code, message: msg } = res;
                                if (Number(code) === 10000) {
                                  Message.success(msg || '操作成功');
                                  reloadComponent('confAccountInfoDetail_page');
                                } else {
                                  Message.error(msg || '操作失败');
                                  reloadComponent('confAccountInfoDetail_page');
                                }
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
                    }
                  }
                ]
              },
              delete: {
                actions: [
                  {
                    actionType: 'custom',
                    script: (context: any, doAction: any, e: any) => {
                      if (e?.context?.data?.item?.macName) {
                        doAction({
                          actionType: 'ajax',
                          args: {
                            api: {
                              url: deleteConfAccountMac(accountId),
                              method: 'post',
                              data: {...e?.context?.data?.item},
                              adaptor(payload: any, res: any) {
                                const { code, message: msg } = res;
                                if (Number(code) === 10000) {
                                  Message.success(msg || '操作成功');
                                } else {
                                  Message.error(msg || '操作失败');
                                  reloadComponent('confAccountInfoDetail_page');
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
                    }
                  }
                ]
              },
            }
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '创建人',
                name: 'createdBy',
              },
              {
                type: 'static-date',
                label: '创建时间',
                name: 'createdAt',
                valueFormat: 'x',
                format: DATE_FORMAT_S,
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '更新人',
                name: 'updatedBy',
              },
              {
                type: 'static-date',
                label: '更新时间',
                name: 'updatedAt',
                valueFormat: 'x',
                format: DATE_FORMAT_S,
              },
            ],
          }
        ],
      },
    ],
  };
}
