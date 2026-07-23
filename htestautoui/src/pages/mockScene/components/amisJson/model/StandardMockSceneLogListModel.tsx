/* eslint-disable no-template-curly-in-string */
/*
 * @Description:  场景模块-场景-接口调用日志
 * @Author: chenjincheng@lattebank.com
 * @Date: 2025-05-27 17:39:07
 */
import '../index.less';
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
      type: "tabs",
      swipeable: true,
      tabs: [
        {
          title: "请求信息",
          tab: {
            type: 'editor',
            name: 'reqLog',
            label: false,
            required: false,
            editorTheme: 'vs-dark',
            placeholder: '请输入',
            language: 'json',
            size: 'xxl'
          }
        },
        {
          title: "应答信息",
          tab: {
            type: 'editor',
            name: 'respLog',
            label: false,
            required: false,
            editorTheme: 'vs-dark',
            placeholder: '请输入',
            language: 'json',
            size: 'xxl'
          }
        }
      ]
    }
  }
}
