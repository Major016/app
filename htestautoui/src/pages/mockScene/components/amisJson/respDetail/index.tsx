import {saveAndUpdateMockSceneRuleTmplResp, saveMockSceneRespHeader} from "@/service";


export const MockSceneRespDetailAmis = (sceneId: any) => {

  return {
    type: 'page',
    id: 'ruleTmplRespDetail_page',
    initApi: {
      url: `/htestauto/standard/mock/resp/detail/${sceneId}`,
      method: 'get',
      data: {},
    },
    body: {
      type: "tabs",
      swipeable: true,
      tabs: [
        {
          title: "应答Body",
          tab: {
            type: 'form',
            title: false,
            id: 'ruleTmplRespDetail_form',
            debug: false,
            api: {
              method: 'post',
              url: saveAndUpdateMockSceneRuleTmplResp(sceneId),
              data: {
                body: '${body}',
                id: '${id}',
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
            body: [{
              type: 'group',
              // label: '实现代码',
              required: 'true',
              direction: 'vertical',
              body: [
                {
                  type: 'editor',
                  name: 'body',
                  editorTheme: 'vs-dark',
                  placeholder: '请输入',
                  language: 'handlebars',
                  size: 'xxl'
                }
              ]
            }]
          }
        },
        {
          title: "应答Header",
          tab: {
            type: 'form',
            title: false,
            id: 'ruleTmplRespDetail_form',
            debug: false,
            api: {
              method: 'post',
              url: saveMockSceneRespHeader(sceneId),
              data: {
                header: '${header}',
                id: '${id}',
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
            body: [{
              type: 'group',
              // label: '实现代码',
              required: 'true',
              direction: 'vertical',
              body: [
                {
                  type: 'editor',
                  name: 'header',
                  editorTheme: 'vs-dark',
                  placeholder: '请输入',
                  language: 'handlebars',
                  size: 'xxl'
                }
              ]
            }]
          }
        }
      ]
    }
  };
}
