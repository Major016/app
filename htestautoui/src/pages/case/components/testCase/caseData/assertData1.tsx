// /* eslint-disable no-template-curly-in-string */
// /*
//  * @Description:  用例模块-过滤与断言
//  * @Author: chenjincheng@lattebank.com
//  * @Date: 2024-03-11 11:11:07
//  */
// import React, {useState} from 'react';
// import {history, useModel} from 'umi';
// import {Button, Form, message} from 'antd';
//
// import '../index.less';
// import {post} from '@/utils/request';
// import {batchDeleteCaseDataAssert,
//   getCaseDataAssertList,setCaseDataAssertSort,
// } from "@/service/case";
// import {
//   CASE_DATA_FILTER_FROM_TYPE_OBJ
// } from "@/pages/case/constant";
// import AssertValueModel from "@/pages/case/components/model/assertValueModel";
// import AmisAssertValueModel from "@/pages/case/components/model/amisAssertValueModel";
// import AmisPassValueModel from "@/pages/case/components/model/amisPassValueModel";
//
// export const AssertData1 = (props: any, setLoading: any) => {
//   const { caseId } = props;
//   const [isFirst, setIsFirst] = useState(true);
//   const [assertValueOpen,setAssertValueOpen] = useState(false);
//   const [inputValueOpen,setInputValueOpen] = useState(false);
//
//   const {searchData, setSearchData} = useModel(
//     'useSearchParams',
//     (model) => ({
//       searchData: model.searchData,
//       setSearchData: model.setSearchData,
//     }),
//   );
//
//   return {
//     type: 'container',
//     body: [
//       {
//         type: 'crud',
//         name: 'CaseDataAssertList',
//         id: 'case_data_assert_service',
//         className: 'crudCss',
//         syncLocation: true,
//         columnsTogglable: false,
//         copyable: true,
//         draggable: true,
//         silentPolling: true,
//         perPage:
//           searchData['/htestautoui/#/case/assert/list']?.perPage || 10,
//         saveOrderApi: {
//           method: 'post',
//           url: setCaseDataAssertSort,
//           requestAdaptor(payload: any) {
//             return {
//               ...payload,
//               data: {
//                 caseId: caseId,
//                 ids: payload?.data?.ids.split(',')
//               }
//             }
//           },
//         },
//         api: {
//           method: 'post',
//           url: getCaseDataAssertList,
//           data: {
//             caseId: caseId,
//             pageNum: isFirst
//               ? searchData['/htestautoui/#/case/assert/list']
//               ?.page || 1
//               : '${page}',
//             pageSize: '${perPage}',
//           },
//           tdata: {},
//           requestAdaptor(payload: any) {
//             setLoading(true);
//             return payload;
//           },
//           adaptor: async (payload: any, res: any, api: any) => {
//             setIsFirst(false);
//             setLoading(false);
//             const {list, total, pageNum} = payload;
//             let isHasInit = false;
//             const newList = list?.map((item: any, index: any) => ({
//               ...item,
//               serialNumber: index + 1
//             }));
//
//             return {
//               newList,
//               total,
//               page: pageNum,
//               isHasInit,
//             };
//           },
//         },
//         messages: {
//           failed: '获取数据失败',
//         },
//         headerToolbar: [
//           {
//             type: 'tpl',
//             tpl: `传值与检查点：`,
//           },
//           {
//             type: 'dropdown-button',
//             level: 'link',
//             label: '',
//             hideCaret: true,
//             icon: 'fa fa-plus-square-o',
//             trigger: 'hover',
//             buttons: [
//               {
//                 type: 'button',
//                 label: '新增传值',
//                 onEvent: {
//                   click: {
//                     actions: [
//                       {
//                         actionType: 'custom',
//                         script: (context: any) => {
//                           setInputValueOpen(true);
//                         },
//                       },
//                     ]
//                   }
//                 }
//               },
//               {
//                 type: 'button',
//                 label: '新增检查点',
//                 onEvent: {
//                   click: {
//                     actions: [
//                       {
//                         actionType: 'custom',
//                         script: (context: any) => {
//                           setAssertValueOpen(true);
//                         },
//                       },
//                     ]
//                   }
//                 }
//               }
//             ]
//           }
//           // {
//           //   type: 'button',
//           //   // label: '新增',
//           //   rightIcon: 'fa fa-plus-square-o',
//           //   level: 'link',
//           //   tooltip: {
//           //     content: '添加前置动作',
//           //     placement: 'top',
//           //     tooltipTheme: 'dark',
//           //   },
//           //   onEvent: {
//           //     click: {
//           //       actions: [
//           //         {
//           //           actionType: 'custom',
//           //           script: (context: any) => {
//           //             setAssertValueOpen(true);
//           //           },
//           //         },
//           //       ]
//           //     }
//           //   }
//           // },
//         ],
//         columns: [
//           {
//             name: 'serialNumber',
//             label: '序号',
//             width: '50px',
//           },
//           {
//             name: 'title',
//             label: '标题',
//             width: '200px',
//             // type: 'tooltip-wrapper',
//             classNameExpr: 'tableClassNameExpr',
//             // innerStyle: {
//             //   maxWidth: `${180}px`,
//             //   textOverflow: 'ellipsis',
//             //   display: 'inline-block',
//             //   overflow: 'hidden',
//             //   whiteSpace: 'nowrap',
//             //   marginTop: '7px',
//             // },
//             // body: '${title || "-"}',
//             // content: '${title || "-"}',
//             onEvent: {
//               click: {
//                 actions: [
//                   {
//                     actionType: 'custom',
//                     script: (context: any, doAction: any, e: any) => {
//                       const record = context?.props?.data
//                       if (record?.type === 1) {
//                         doAction({
//                           actionType: 'setValue',
//                           componentId: 'custom_pass_value_model',
//                           args: {
//                             value: {
//                               passCurrentRecord: record
//                             },
//                           },
//                         });
//                         setInputValueOpen(true);
//                       } else {
//                         doAction({
//                           actionType: 'setValue',
//                           componentId: 'custom_assert_model',
//                           args: {
//                             value: {
//                               assertCurrentRecord: record
//                             },
//                           },
//                         });
//                         setAssertValueOpen(true);
//                       }
//                     },
//                   },
//                 ]
//               }
//             }
//           },
//           {
//             name: 'fromType',
//             label: '来源',
//             type: 'mapping',
//             width: '120px',
//             map: CASE_DATA_FILTER_FROM_TYPE_OBJ,
//           },
//           {
//             name: 'type',
//             label: '类型',
//             type: 'mapping',
//             width: '120px',
//             // map: CASE_DATA_ASSERT_TYPE_OBJ,
//             map: {
//               1: "<span class=\"EntityAppExpr\">传值</span>",
//               2: "<span class=\"EntityVersionExpr\">检查点</span>"
//             }
//           },
//           {
//             name: 'nameOrExpect',
//             label: '传值名/预期值',
//             // width: '160px',
//             classNameExpr: '${ expectLogicDetail.valueType === 2 ? "text-red-500" : "" }'
//           },
//           {
//             name: 'operatorLogicDetail',
//             label: '运算符',
//             type: 'tpl',
//             tpl: '${operatorLogicDetail.value}',
//             classNameExpr: '${ operatorLogicDetail.valueType === 2 ? "text-red-500" : "" }'
//           },
//           {
//             type: 'operation',
//             label: '操作',
//             width: '60px',
//             fixed: 'right',
//             buttons: [
//               {
//                 type: 'button',
//                 icon: 'fa fa-trash-o',
//                 level: 'link',
//                 actionType: 'dialog',
//                 tooltip: {
//                   content: '删除',
//                   placement: 'top',
//                   tooltipTheme: 'dark',
//                 },
//                 dialog: {
//                   title: '提示',
//                   showCloseButton: false,
//                   body: '确认删除该条数据吗？ 请慎重操作，系统不支持恢复！',
//                   onEvent: {
//                     confirm: {
//                       actions: [
//                         {
//                           actionType: 'custom',
//                           script(_: any, doAction: any, e: any) {
//                             doAction({
//                               actionType: 'ajax',
//                               args: {
//                                 api: {
//                                   url: batchDeleteCaseDataAssert(e?.data?.id),
//                                   method: 'delete',
//                                   adaptor(payload: any, res: any) {
//                                     const { code, message: msg } = res;
//                                     if (Number(code) === 10000) {
//                                       doAction({
//                                         actionType: 'reload',
//                                         componentId: 'case_data_assert_service',
//                                       });
//                                       message.success(msg || '删除成功');
//                                     } else message.error(msg || '删除失败');
//                                     return {
//                                       status: Number(code) === 10000 ? 0 : code,
//                                       // message: msg,
//                                       data: payload,
//                                     };
//                                   },
//                                 },
//                               },
//                             });
//                           }
//                         },
//                       ],
//                     },
//                   },
//                 }
//               },
//             ],
//           },
//         ],
//         alwaysShowPagination: true,
//         footerToolbar: [
//           {
//             type: 'tpl',
//             tpl: '共${total || 0}条',
//             style: {
//               marginRight: 10,
//             },
//           },
//           {
//             type: 'pagination',
//             layout: 'pager,perPage,go',
//           },
//         ],
//         source: '${list}',
//       },
//       {
//         type: 'service',
//         id: 'custom_pass_value_model',
//         body: {
//           type: 'custom',
//           component(props: any) {
//             const {data} = props;
//             return (
//               <AmisPassValueModel
//                 inputValueOpen={inputValueOpen}
//                 setInputValueOpen={setInputValueOpen}
//                 caseId={caseId}
//                 currentRecord={data?.passCurrentRecord}
//               />
//             );
//           },
//         },
//       },
//       {
//         type: 'service',
//         id: 'custom_assert_model',
//         body: {
//           type: 'custom',
//           component(props: any) {
//             const {data} = props;
//             console.log(data, 'custom_assert_model')
//             return (
//               <AmisAssertValueModel
//                 assertValueOpen={assertValueOpen}
//                 setAssertValueOpen={setAssertValueOpen}
//                 caseId={caseId}
//                 currentRecord={data?.assertCurrentRecord}
//               />
//             );
//           },
//         },
//       }
//       // {
//       //   type: 'crud',
//       //   name: 'CaseDataFilterList',
//       //   id: 'case_data_filter_service',
//       //   className: 'crudCss',
//       //   syncLocation: true,
//       //   columnsTogglable: false,
//       //   copyable: true,
//       //   draggable: true,
//       //   silentPolling: true,
//       //   perPage:
//       //     searchData['/htestautoui/#/case/assert/list']?.perPage || 10,
//       //   saveOrderApi: {
//       //     method: 'post',
//       //     url: getCaseDataActionList,
//       //     requestAdaptor(payload: any) {
//       //       return {
//       //         ...payload,
//       //         data: {
//       //           id: caseId,
//       //         }
//       //       }
//       //     },
//       //   },
//       //   api: {
//       //     method: 'post',
//       //     url: getCaseDataAssertList,
//       //     data: {
//       //       id: caseId,
//       //       pageNum: isFirst
//       //         ? searchData['/htestautoui/#/case/assert/list']
//       //         ?.page || 1
//       //         : '${page}',
//       //       pageSize: '${perPage}',
//       //     },
//       //     tdata: {},
//       //     adaptor: async (payload: any, res: any, api: any) => {
//       //       setIsFirst(false);
//       //       const {list, total, pageNum} = payload;
//       //       const {code} = res;
//       //       let isHasInit = false;
//       //       const newList = list?.map((item: any, index: any) => ({
//       //         ...item,
//       //         serialNumber: index + 1
//       //       }));
//       //
//       //       return {
//       //         newList,
//       //         total,
//       //         page: pageNum,
//       //         isHasInit,
//       //       };
//       //     },
//       //   },
//       //   messages: {
//       //     failed: '获取数据失败',
//       //   },
//       //   headerToolbar: [
//       //     {
//       //       type: 'tpl',
//       //       tpl: `消息过滤参数：`,
//       //     },
//       //     {
//       //       type: 'button',
//       //       // label: '新增',
//       //       rightIcon: 'fa fa-plus-square-o',
//       //       level: 'link',
//       //       tooltip: {
//       //         content: '添加前置动作',
//       //         placement: 'top',
//       //         tooltipTheme: 'dark',
//       //       },
//       //       onEvent: {
//       //         click: {
//       //           actions: [
//       //             {
//       //               actionType: 'custom',
//       //               script: (context: any) => {
//       //                 setOpen(true);
//       //               },
//       //             },
//       //           ]
//       //         }
//       //       }
//       //     },
//       //   ],
//       //   columns: [
//       //     {
//       //       name: 'serialNumber',
//       //       label: '序号',
//       //       width: '50px',
//       //     },
//       //     {
//       //       name: 'title',
//       //       label: '标题',
//       //       width: '200px',
//       //       type: 'tooltip-wrapper',
//       //       classNameExpr: 'tableClassNameExpr',
//       //       innerStyle: {
//       //         maxWidth: `${180}px`,
//       //         textOverflow: 'ellipsis',
//       //         display: 'inline-block',
//       //         overflow: 'hidden',
//       //         whiteSpace: 'nowrap',
//       //         marginTop: '7px',
//       //       },
//       //       body: '${title || "-"}',
//       //       content: '${title || "-"}',
//       //       // onEvent: {
//       //       //   click: {
//       //       //     actions: [
//       //       //       {
//       //       //         actionType: 'custom',
//       //       //         script: (context: any) => {
//       //       //           history.push('/case/detail/' + context?.props?.row?.id);
//       //       //         },
//       //       //       },
//       //       //     ]
//       //       //   }
//       //       // }
//       //     },
//       //     {
//       //       name: 'fromType',
//       //       label: '来源',
//       //       type: 'mapping',
//       //       width: '120px',
//       //       map: CASE_DATA_FILTER_FROM_TYPE_OBJ,
//       //     },
//       //     {
//       //       name: 'name',
//       //       label: '参数名',
//       //       width: '160px',
//       //     },
//       //     {
//       //       name: 'value',
//       //       label: '参数值',
//       //       width: '120px',
//       //     },
//       //     {
//       //       type: 'operation',
//       //       label: '操作',
//       //       width: '60px',
//       //       fixed: 'right',
//       //       buttons: [
//       //         {
//       //           type: 'button',
//       //           icon: 'fa fa-trash-o',
//       //           level: 'link',
//       //           actionType: 'dialog',
//       //           tooltip: {
//       //             content: '删除',
//       //             placement: 'top',
//       //             tooltipTheme: 'dark',
//       //           },
//       //           dialog: {
//       //             title: '提示',
//       //             showCloseButton: false,
//       //             body: '确认删除当前子用例吗？\r 请慎重操作，系统不支持恢复！',
//       //             onEvent: {
//       //               confirm: {
//       //                 actions: [
//       //                   {
//       //                     actionType: 'custom',
//       //                     script(_: any, doAction: any, e: any) {
//       //                       doAction({
//       //                         actionType: 'ajax',
//       //                         args: {
//       //                           api: {
//       //                             url: batchDeleteSubCase(caseId),
//       //                             method: 'post',
//       //                             data: [e?.data?.id],
//       //                             adaptor(payload: any, res: any) {
//       //                               const { code, message: msg } = res;
//       //                               if (Number(code) === 10000) {
//       //                                 doAction({
//       //                                   actionType: 'reload',
//       //                                   componentId: 'sub_case_list_service',
//       //                                 });
//       //                                 message.success(msg || '删除成功');
//       //                               } else message.error(msg || '删除失败');
//       //                               return {
//       //                                 status: Number(code) === 10000 ? 0 : code,
//       //                                 message: msg,
//       //                                 data: payload,
//       //                               };
//       //                             },
//       //                           },
//       //                         },
//       //                       });
//       //                     }
//       //                   },
//       //                 ],
//       //               },
//       //             },
//       //           }
//       //         },
//       //       ],
//       //     },
//       //   ],
//       //   alwaysShowPagination: false,
//       //   footerToolbar: [
//       //     {
//       //       type: 'tpl',
//       //       tpl: '共${total || 0}条',
//       //       style: {
//       //         marginRight: 10,
//       //       },
//       //     },
//       //     {
//       //       type: 'pagination',
//       //       layout: 'pager,perPage,go',
//       //     },
//       //   ],
//       //   source: '${list}',
//       // },
//     ],
//   };
// };
