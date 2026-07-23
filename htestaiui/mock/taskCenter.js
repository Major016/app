/**
 * Mock数据 - 任务中心
 */

/**
 * 生成Mock任务数据
 */
const generateMockTaskData = (count = 53) => {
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

export default {
  // 任务列表查询
  'POST /htestconfig/task/center/list': (req, res) => {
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
    } = req.body;

    let allData = generateMockTaskData(53);

    // 过滤数据
    if (title) {
      allData = allData.filter((item) => item.title.includes(title));
    }
    if (typeList && typeList.length > 0) {
      allData = allData.filter((item) => typeList.includes(item.type));
    }
    if (processMethodList && processMethodList.length > 0) {
      allData = allData.filter((item) => processMethodList.includes(item.processMethod));
    }
    if (statusList && statusList.length > 0) {
      allData = allData.filter((item) => statusList.includes(item.status));
    }
    if (product) {
      allData = allData.filter((item) => item.product === product);
    }
    if (reqSubmitter) {
      allData = allData.filter((item) => item.reqSubmitter.includes(reqSubmitter));
    }
    if (reqId) {
      allData = allData.filter((item) => item.reqId.includes(reqId));
    }
    if (creator) {
      allData = allData.filter((item) => item.creator === creator);
    }

    // 分页
    const start = (pageNum - 1) * pageSize;
    const end = start + pageSize;
    const list = allData.slice(start, end);

    res.json({
      code: 10000,
      message: 'success',
      data: {
        list,
        total: allData.length,
        pageNum,
        pageSize,
      },
    });
  },

  // 删除任务
  'DELETE /htestconfig/task/center/delete/:id': (req, res) => {
    setTimeout(() => {
      res.json({
        code: 10000,
        message: '删除成功',
        data: null,
      });
    }, 300);
  },

  // 新增任务
  'POST /htestconfig/task/center/add': (req, res) => {
    setTimeout(() => {
      const newTask = {
        id: Date.now(),
        ...req.body,
        createTime: new Date().toISOString(),
        status: req.body.status || 'PENDING',
        type: req.body.types && req.body.types.length > 0 ? req.body.types[0] : 'REQUIREMENT_ANALYSIS',
      };
      
      res.json({
        code: 10000,
        message: '新增成功',
        data: newTask,
      });
    }, 500);
  },

  // 任务详情
  'GET /htestconfig/task/center/detail': (req, res) => {
    const { id } = req.query;
    
    // 生成更完整的详情数据
    const createTime = Date.now() - Math.random() * 10 * 24 * 60 * 60 * 1000;
    const startTime = createTime + Math.random() * 2 * 60 * 60 * 1000;
    const completeTime = startTime + Math.random() * 20 * 60 * 60 * 1000;
    
    const mockDetailData = {
      id: id || '1008',
      title: '批量处理名称···',
      wikiId: '188296315',
      reqId: '1008',
      product: 'P0097-呼叫中心',
      reqSubmitter: '张三丰',
      types: ['REQUIREMENT_ANALYSIS', 'EXAMPLE_CREATION'], // 多选类型
      textModel: 'xxxx_model',
      imageModel: 'xxxx_model_v1',
      analysisMethod: 'INTELLIGENT', // 智能分析
      processMethod: 'BATCH', // 批量处理
      status: 'COMPLETED',
      startTime: new Date(startTime).toISOString(),
      completeTime: new Date(completeTime).toISOString(),
      duration: '324s',
      imageCount: 12,
      creator: '刘冬博',
      createTime: new Date(createTime).toISOString(),
    };
    
    setTimeout(() => {
      res.json({
        code: 10000,
        message: 'success',
        data: mockDetailData,
      });
    }, 300);
  },

  // 需求分析详情
  'GET /htestconfig/task/center/requirement/analysis': (req, res) => {
    const { id } = req.query;
    
    const mockAnalysisData = {
      requirementOverview: '请求路径为入口链路：相比于加载文档主流程中，无法识别参与者或路径是否在引用路径上，且无法区别路由提供者和一般操作提供者，只能识别出3处跨服调用，共5个外部接口调用域，其中3个调用域数据源主引用回操作回域接口调用引操作域加，使用请求路径节点图数接操作域跨服调用引，可以标记7处跨服节点（非跨服引用3处、跨服引用4处），对应参与方路径5处；\n当主数据录及接收的控型应目由路是配型无，且无总空自引自步在标：且当引用对用并的入现由接，且当主生密发引及流操引更发时，并且步发主及流及区示，共已流主自流发展及展区中，目流修不流引分流示，参流新工选已已步流设规示等1对付对流存有以配路流示，已流已已操操已配展示主流域示填及展展及配流填及会数流数示建主流规生时流链基生示。',
      totalScore: 47,
      qualityLevel: '中等',
      coreRecommendation: '当前阈值左"可调阈值"和"完整性"上去分方盒盒，且发生这串流生引用链处并及步参链引用域，且当生去串生链及串操引更生时，并且步发生及串及区示，共已串主自串发展及展区中，目的修不串引分串示。',
      scoringBasisList: [
        {
          scoringStandard: '完整性',
          weight: '30%',
          score: '6',
          criteria: 'AI场景情技+约1日操作："初始场景流：成果通或认显场空出现，建写到添加情求正确为数据域"，成为操作链路实现记录区分，结构清晰',
        },
        {
          scoringStandard: '清晰性',
          weight: '25%',
          score: '6',
          criteria: 'AI场景情技+约1日操作："确进链路/流程通信失败等类域路径引用"，路径涵盖开等系列自路由实现域，交换域上数据预链接记录显数路由器操作为链域目标操作正常通讯域无条目中',
        },
        {
          scoringStandard: '可测试性',
          weight: '25%',
          score: '4',
          criteria: 'AI场景情技+约1日操作1/2：当链是域存展在情况下，首先流比阈值依存为实现路径不域，整链数到域主路控为操作生链对输重值区示域，设链操作依值置路域多设配置',
        },
        {
          scoringStandard: '一致性',
          weight: '10%',
          score: '2',
          criteria: 'AI场景情技+约1日操作："初始路径流：步作入阈基情区流建配流跨值按、域路关关联标设规域流域"，流主、此域展分链条路配域配加为重数标路于',
        },
        {
          scoringStandard: '逻辑性',
          weight: '10%',
          score: '5',
          criteria: 'AI场景情技+约1日操作：在路径示、用户指标互"适路令所判操请框链"、链，这及"都及有效社对到路都条关链"并作的路径；导致提路产实路需理，导致用户流配多的域，评价等信记度。',
        },
      ],
      highlightsList: [
        {
          highlightName: '完整性',
          highlightSubName: '详细定义文件',
          remark: '2.1节+',
          evaluation: '由当串符到认录生流链位及密接执目至并回系域的理解的到区到回及流生提流串，明串提串内向流数串引回对内串会串引流，引由个位到串流需串会上区及流串会动串流示展链式需展通链成有链流展展及式展，串由链串路是流导录及都示录串不全录路配内示及链流配等流域串此区完改会区域示流配等演工调操所域支总配等等流配示等；',
        },
        {
          highlightName: '清晰性',
          highlightSubName: '输出需情想定规',
          remark: '2.1节+...回图户由密链路值及功文串需主...+',
          evaluation: '输出化链核情理、输出链提串等、域由域理，可输路串。',
        },
        {
          highlightName: '逻辑规则串链位',
          highlightSubName: '包区域提串会链判定串串串',
          remark: '为1（串）',
          evaluation: '"路串文于第串串串同"流链、属示+为"定展串表到基流域"流链，参理串展到配同步链串理入路串串链；',
        },
        {
          highlightName: '需求主一般',
          highlightSubName: '门路自型串串串',
          remark: '为1',
          evaluation: '关串规主于链展串展串认，共计分对流串类串生效链串路。',
        },
      ],
      risksList: [
        {
          riskCategory: '风险大类一般',
          riskSubCategory: '山路介型串手串',
          remark: '为1（显串）',
          evaluation: '"关文于第串串串同"和、系统左："定展串表到基流域"流链，参理串展到配同步链串理入路串串链；',
        },
        {
          riskCategory: '需求字完编',
          riskSubCategory: '包阈串导定及串判定串串串',
          remark: '为1-10串',
          evaluation: '路串基串流示串串链评展位定+用展器串示改支持展位完评；',
        },
        {
          riskCategory: '一致性风险',
          riskSubCategory: '业务配通场串理串',
          remark: '为1串',
          evaluation: '关串规基串链展串展串认，共计分对流串类串生效链串路"串"，输功展提串区串串。',
        },
      ],
    };
    
    setTimeout(() => {
      res.json({
        code: 10000,
        message: 'success',
        data: mockAnalysisData,
      });
    }, 200);
  },

  // 新增需求亮点
  'POST /htestconfig/task/center/requirement/highlights/add': (req, res) => {
    setTimeout(() => {
      res.json({
        code: 10000,
        message: '新增成功',
        data: req.body,
      });
    }, 300);
  },

  // 修改需求亮点
  'PUT /htestconfig/task/center/requirement/highlights/update': (req, res) => {
    setTimeout(() => {
      res.json({
        code: 10000,
        message: '修改成功',
        data: req.body,
      });
    }, 300);
  },

  // 删除需求亮点
  'POST /htestconfig/task/center/requirement/highlights/delete': (req, res) => {
    setTimeout(() => {
      res.json({
        code: 10000,
        message: '删除成功',
        data: null,
      });
    }, 300);
  },

  // 新增潜在风险
  'POST /htestconfig/task/center/requirement/risks/add': (req, res) => {
    setTimeout(() => {
      res.json({
        code: 10000,
        message: '新增成功',
        data: req.body,
      });
    }, 300);
  },

  // 修改潜在风险
  'PUT /htestconfig/task/center/requirement/risks/update': (req, res) => {
    setTimeout(() => {
      res.json({
        code: 10000,
        message: '修改成功',
        data: req.body,
      });
    }, 300);
  },

  // 删除潜在风险
  'POST /htestconfig/task/center/requirement/risks/delete': (req, res) => {
    setTimeout(() => {
      res.json({
        code: 10000,
        message: '删除成功',
        data: null,
      });
    }, 300);
  },
};
