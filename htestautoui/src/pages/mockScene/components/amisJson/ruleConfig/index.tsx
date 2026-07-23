
import {
  saveAndUpdateMockSceneRuleConfig,
} from "@/service";
import '../index.less'

export const RuleConfigDetailAmis = (sceneId: any) => {

  return {
    type: 'page',
    id: 'ruleConfigDetail_page',
    body: {
      type: 'form',
      title: false,
      id: 'ruleConfigDetail_form',
      debug: false,
      initApi: {
        url: `/htestauto/standard/mock/rule/detail/${sceneId}`,
        method: 'get',
        data: {},
        adaptor(payload: any) {
          return {
            data: {conditions: payload},
          };
        },
      },
      api: {
        method: 'post',
        url: saveAndUpdateMockSceneRuleConfig(sceneId),
        data: '${conditions}',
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
        label: false,
        body: [
          {
            type: 'condition-builder',
            toolbarMode: 'vertical',
            name: 'conditions',
            className: 'filterConfig',
            label: false,
            // description: '添加条件后，请及时保存～',
            // searchable: true,
            // // itemCopyable: false,
            // rootCondiOptions:[{label: '且', value: '&&'}, {label: '或', value: '||'}],
            // leafCondiOptions:[{label: '且', value: '&&'}, {label: '或', value: '||'}],
            conditionItemBody: [
              {
                type: 'select',
                name: 'type',
                label: '类型',
                // className: 'selectClass',
                required: true,
                options: [
                  {
                    label: 'req_header',
                    value: 'req_header'
                  },
                  {
                    label: 'req_path',
                    value: 'req_path'
                  },
                  {
                    label: 'req_query',
                    value: 'req_query'
                  },
                  {
                    label: 'req_body',
                    value: 'req_body'
                  },
                ],
              },
              {
                type: 'select',
                name: 'function',
                label: '函数',
                // className: 'columnClass',
                required: true,
                labelField: 'name',
                valueField: 'ruleFunction',
                source: {
                  method: 'get',
                  url: '/htestauto/standard/mock/scene/rule/func/config?type=${type}&&column=type',
                },
              },
              {
                type: 'input-text',
                name: 'functionParam',
                className: 'columnClass',
                label: '入参',
              },
              {
                type: 'select',
                name: 'operation',
                // className: 'selectClass',
                label: '运算符',
                required: true,
                labelField: 'name',
                valueField: 'ruleFunction',
                source: {
                  method: 'get',
                  url: '/htestauto/standard/mock/scene/rule/operation/config?type=${type}&&column=rule&&functionType=${function}',
                },
              },
              {
                type: 'input-text',
                name: 'value',
                className: 'columnClass',
                label: '匹配值',
                required: true
              },
            ]
          }
        ]
      }]
    }
  }
}
