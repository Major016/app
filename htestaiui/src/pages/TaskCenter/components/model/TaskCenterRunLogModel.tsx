/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  场景模块-场景-接口调用日志
 * @Author: chenjincheng@lattebank.com
 * @Date: 2025-05-27 17:39:07
 */
import '../../index.less';
export default () => {
  return {
    title: '调用日志',
    showErrorMsg: false,
    showCloseButton: true,
    size: 'lg',
    actions: [
      {
        label: '取消',
        type: 'button',
        close: true,
      },
    ],
    body: {
      type: 'form',
      api: '/htestconfig/task/execution/log/detail/${id}',
      initApi: {
        url: '/htestconfig/task/execution/log/detail/${id}',
        method: 'get',
        data: {},
        adaptor(payload: any) {
          return {
            data: {
              ...payload,
            },
          };
        },
      },
      body: [
        {
          type: 'json-editor',
          name: 'content',
          label: false,
          visibleOn: '${fileType === "json"}',
        },
        {
          type: 'markdown-editor',
          name: 'content',
          label: false,
          visibleOn: '${fileType === "md"}',
        }
      ]
    }
  }
}
