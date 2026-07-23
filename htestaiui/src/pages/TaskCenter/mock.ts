/* eslint-disable no-template-curly-in-string */
/*
 * @Description: 任务中心-Mock数据
 * @Author: chenjincheng@lattebank.com
 * @Date: 2024-11-17 10:00:00
 */

/**
 * 生成Mock任务数据
 */
export const generateMockTaskData = (count: number = 53) => {
  const types = ['REQUIREMENT_ANALYSIS', 'COVERAGE_STATISTICS', 'EXAMPLE_CREATION', 'KNOWLEDGE_QA'];
  const processMethods = ['BATCH', 'IMMEDIATE', 'SCHEDULED'];
  const statuses = ['PENDING', 'PROCESSING', 'COMPLETED', 'FAILED'];
  const products = ['P0093-催收平台', 'P0097-呼叫中心', 'P0007-E钱包', 'P0190-智能工坊'];
  const submitters = ['张三丰', '陈金成', '刘冬博'];
  const creators = ['刘冬博', '陈金成'];
  const titles = [
    '批量理名称···',
    '勘天记录60字···',
    '批量记录名称···',
    '批量分析+模拟程序',
    '批量分析+用例生成',
    '批量分析+模拟程序+用例生成',
    '知识问答',
    '需求分析任务',
    '覆盖率统计任务',
  ];

  const taskList = [];
  for (let i = 1; i <= count; i++) {
    const createTime = Date.now() - Math.random() * 30 * 24 * 60 * 60 * 1000; // 最近30天内随机时间
    const status = statuses[Math.floor(Math.random() * statuses.length)];
    
    let completeTime = null;
    if (status === 'COMPLETED' || status === 'FAILED') {
      completeTime = createTime + Math.random() * 24 * 60 * 60 * 1000; // 完成时间在创建后24小时内
    }

    taskList.push({
      id: 1000 + i,
      title: titles[Math.floor(Math.random() * titles.length)],
      type: types[Math.floor(Math.random() * types.length)],
      processMethod: processMethods[Math.floor(Math.random() * processMethods.length)],
      status,
      product: products[Math.floor(Math.random() * products.length)],
      reqSubmitter: submitters[Math.floor(Math.random() * submitters.length)],
      reqId: (1008 + i).toString(),
      creator: creators[Math.floor(Math.random() * creators.length)],
      createTime: new Date(createTime).toISOString(),
      completeTime: completeTime ? new Date(completeTime).toISOString() : null,
    });
  }

  return taskList;
};

/**
 * Mock分页查询
 */
export const mockTaskCenterList = (params: any) => {
  const {
    pageNum = 1,
    pageSize = 10,
    title,
    typeList,
    processMethodList,
    statusList,
    product,
    reqSubmitter,
    reqId,
    creator,
  } = params;

  let allData = generateMockTaskData(53);

  // 过滤数据
  if (title) {
    allData = allData.filter((item: any) => item.title.includes(title));
  }
  if (typeList && typeList.length > 0) {
    allData = allData.filter((item: any) => typeList.includes(item.type));
  }
  if (processMethodList && processMethodList.length > 0) {
    allData = allData.filter((item: any) => processMethodList.includes(item.processMethod));
  }
  if (statusList && statusList.length > 0) {
    allData = allData.filter((item: any) => statusList.includes(item.status));
  }
  if (product) {
    allData = allData.filter((item: any) => item.product === product);
  }
  if (reqSubmitter) {
    allData = allData.filter((item: any) => item.reqSubmitter.includes(reqSubmitter));
  }
  if (reqId) {
    allData = allData.filter((item: any) => item.reqId.includes(reqId));
  }
  if (creator) {
    allData = allData.filter((item: any) => item.creator === creator);
  }

  // 分页
  const start = (pageNum - 1) * pageSize;
  const end = start + pageSize;
  const list = allData.slice(start, end);

  return {
    code: 10000,
    message: 'success',
    data: {
      list,
      total: allData.length,
      pageNum,
      pageSize,
    },
  };
};

