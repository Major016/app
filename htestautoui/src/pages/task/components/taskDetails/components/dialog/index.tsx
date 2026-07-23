// /* eslint-disable no-template-curly-in-string */
// import './index.less';
//
// import api from '@/api';
//
// const ReuseCaseDialog = () => {
//   return {
//     title: '选择注册的任务ID',
//     showErrorMsg: false,
//     showCloseButton: false,
//     body: {
//       type: 'form',
//       api: {
//         method: 'get',
//         url: api.featureMining.getTaskInfo('${taskCode}'),
//         adaptor: (payload: { simpleKey: any }, res: any) => {
//           return {
//             res,
//             simpleKey: payload?.simpleKey,
//           };
//         },
//       },
//       redirect:
//         '/featurestoreui/#/featureMining/featureRegistration?simpleKey=${simpleKey}&taskCode=${taskCode}',
//       body: [
//         {
//           type: 'select',
//           name: 'taskCode',
//           label: '任务ID',
//           required: 'true',
//           source: {
//             method: 'get',
//             url: api.featureMining.getTaskCode('${projectCode}'),
//             adaptor(payload: { data: any[] }) {
//               const newList = payload.data.map((item, i) => ({
//                 label: item.taskCode,
//                 value: item.taskCode,
//                 disabled: item.registered,
//               }));
//               return newList;
//             },
//           },
//         },
//       ],
//     },
//     actions: [
//       {
//         label: '取消',
//         type: 'button',
//         close: true,
//       },
//       {
//         actionType: 'submit',
//         primary: true,
//         type: 'button',
//         label: '确定',
//       },
//     ],
//   };
// };
// export default ReuseCaseDialog;
