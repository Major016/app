// import './index.less';
//
// import { Button, message, Modal, Row, Table } from 'antd';
// // import moment from 'moment';
// import React, {
//   forwardRef,
//   useEffect,
//   useImperativeHandle,
//   useRef,
//   useState,
// } from 'react';
// import { history } from 'umi';
//
// // import { DATE_FORMAT_S } from '@/common';
// // import SourceCode from '@/components/sourceCode';
// // import { removeSampleDraft } from '@/services';
//
// const SampleTable = (props: any, ref: any) => {
//   const configRef = useRef<any>();
//   const [loading, setLoading] = useState(false);
//   const [open, setOpen] = useState(false);
//   const [datasource, setDatasource] = useState([]); // 表格数据
//   const [currents, setCurrents] = useState(1); // 当前页码
//   const [totals, setTotals] = useState(0); // 总条数
//   const [pageSize, setPageSize] = useState(10);
//
//   const getPageDataSource = (
//     dataSource: any[],
//     pageNum: number,
//     pageSize1: number,
//   ) => {
//     const temp: any = [];
//     for (
//       let i = (pageNum - 1) * pageSize1;
//       i < pageNum * pageSize1 && i < dataSource.length;
//       i++
//     ) {
//       temp.push(dataSource[i]);
//     }
//     return temp;
//   };
//
//   const pageChange = (page: number, pageSizes: number) => {
//     if (currents === page && pageSize === pageSizes) return;
//     setCurrents(page);
//     setPageSize(pageSizes);
//     const newDataSource: any = getPageDataSource(
//       props.dataSource || [],
//       page,
//       pageSizes,
//     );
//     setDatasource(newDataSource);
//   };
//
//   const onQuery = (params = {}) => {};
//
//   const onRefresh = () => {};
//
//   useImperativeHandle(ref, () => ({
//     onQuery,
//     onRefresh,
//   }));
//
//   useEffect(() => {}, []);
//
//   useEffect(() => {
//     setOpen(props.open);
//   }, [props.open]);
//
//   useEffect(() => {
//     setLoading(false);
//     setDatasource(
//       getPageDataSource(props.dataSource || [], currents, pageSize),
//     );
//     setTotals(props.dataSource?.length || 0);
//   }, [props.dataSource]);
//
//   const deleteDraft = (record: any, isClear: boolean) => {
//     Modal.confirm({
//       title: '系统消息',
//       icon: '',
//       okText: '确认',
//       cancelText: '取消',
//       content: <p>{isClear ? '确认要清空草稿箱吗？' : '确认要删除？'}</p>,
//       onOk() {
//         return new Promise<void>((resolve, reject) => {
//           const params: any = { bizType: 'SAMPLE' };
//           if (!isClear) params.bizCode = record.bizCode;
//           removeSampleDraft(params)
//             .then((res: any) => {
//               const { code, message: msg } = res;
//               if (code === 10000) {
//                 resolve(res);
//                 setLoading(true);
//                 if (props.refreshDraft) props.refreshDraft();
//               } else {
//                 message.error(msg);
//                 reject(res);
//               }
//             })
//             .catch((error: any) => {
//               reject(error);
//             });
//         });
//       },
//     });
//   };
//
//   const editDraft = (record: any) => {
//     if (record?.bizCode) {
//       props.goToEdit && props.goToEdit();
//       history.push(`/sampleManager/add?bizCode=${record?.bizCode}`);
//     }
//   };
//
//   const columns: any = [
//     {
//       title: '样本CODE',
//       key: 'bizCode',
//       width: '180px',
//       dataIndex: 'bizCode',
//       render: (text: string) => {
//         return (
//           <SourceCode
//             code={null}
//             name={text}
//             configRef={configRef}
//             codeOnClick={() => {}}
//           />
//         );
//       },
//     },
//     {
//       title: '样本名称',
//       key: 'sampleName',
//       width: '180px',
//       dataIndex: 'sampleName',
//       render: (text: string, record: any) => {
//         const { draftContent = {} } = record;
//         const { sampleName } = draftContent;
//         return (
//           <SourceCode
//             code={null}
//             name={sampleName}
//             configRef={configRef}
//             codeOnClick={() => {}}
//           />
//         );
//       },
//     },
//     {
//       title: '更新时间',
//       key: 'updatedTime',
//       dataIndex: 'updatedTime',
//       width: '150px',
//       // render: (text: any) => {
//       //   const createdAt = text ? moment(parseInt(text, 10)).format(DATE_FORMAT_S) : '-';
//       //   return <span>{createdAt}</span>;
//       // },
//     },
//     {
//       title: '有效期至',
//       key: 'draftTime',
//       dataIndex: 'draftTime',
//       width: '150px',
//       // render: (text: any) => {
//       //   const createdAt = text ? moment(parseInt(text, 10)).format(DATE_FORMAT_S) : '-';
//       //   return <span>{createdAt}</span>;
//       // },
//     },
//     {
//       title: '操作',
//       fixed: 'right',
//       width: '80px',
//       render: (record: any) => (
//         <div style={{ display: 'flex' }}>
//           <Button
//             type="link"
//             className="operation-button"
//             onClick={() => deleteDraft(record, false)}
//           >
//             删除
//           </Button>
//           <Button
//             type="link"
//             className="operation-button"
//             onClick={() => editDraft(record)}
//           >
//             编辑
//           </Button>
//         </div>
//       ),
//     },
//   ];
//   return (
//     <Modal
//       title={'草稿箱'}
//       open={open}
//       footer={null}
//       width={990}
//       onCancel={() => {
//         props.draftClosed && props.draftClosed();
//       }}
//       destroyOnClose
//       className="sample-manager-draft-dialog"
//     >
//       <Row>
//         {datasource.length > 0 ? (
//           <Button type="primary" onClick={() => deleteDraft(undefined, true)}>
//             清空
//           </Button>
//         ) : (
//           ''
//         )}
//       </Row>
//       <Table
//         dataSource={datasource || []}
//         columns={columns}
//         loading={loading}
//         style={{ marginTop: '15px' }}
//         scroll={{
//           // y: visible ? window.innerHeight - 490 : window.innerHeight - 500,
//           x: 920,
//         }}
//         rowKey={'draftId'}
//         pagination={{
//           total: totals,
//           current: currents,
//           pageSize,
//           showSizeChanger: true,
//           showTotal: (total) => `共 ${total} 条`,
//           onChange: (page, pageSizes) => {
//             pageChange(page, pageSizes);
//           },
//         }}
//       />
//     </Modal>
//   );
// };
//
// export default forwardRef(SampleTable);
