package cn.caijiajia.htestengine.core.parse;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import cn.caijiajia.htestengine.common.vo.ExecutePythonVO;
import cn.caijiajia.htestengine.common.vo.FuncParseResult;
import cn.caijiajia.htestengine.configuration.Configs;
import cn.caijiajia.htestengine.core.ExecuteJavaScriptUtils;
import cn.caijiajia.htestengine.core.ExecutePythonUtils;
import cn.caijiajia.htestengine.domain.ConfFunctionDO;
import cn.caijiajia.htestengine.common.vo.PythonReturnValue;
import cn.caijiajia.htestengine.domain.ConfFunctionSub;
import cn.caijiajia.htestengine.domain.ConfModuleRelation;
import cn.caijiajia.htestengine.dto.ValueDetailResultDTO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.service.ConfFunctionService;
import cn.caijiajia.htestengine.utils.FunctionInfoParserUtils;
import cn.caijiajia.htestengine.utils.HttpClientUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
@Component
@Slf4j
public class FunctionParse extends AbstractParamParse implements InitializingBean {

    /** python脚本文件格式，{id}_{updatedAt}_{funcName}_{paramNum} */
    //private static final String PYTHON_FILE_FORMAT = "%s_%s_%s_%s";

    /** python脚本文件格式，{funcName}_{updatedAt} */
    private static final String PYTHON_FILE_FORMAT = "%s_%s";
    private static final String PYTHON_FILE_FORMAT_V2 = "%s_%s_%s_%s";
    private static final String PYTHON_IMPORT_FORMAT = "import %s as %s";

    private static final String PYTHON_MODE = "jython";

    @Resource
    private ConfFunctionService confFunctionService;

    @Autowired
    private Configs configs;

    @Value("${app.env}")
    private String appEnv;

    @Value("${proxy.python.url}")
    private String proxyPythonUrl;


    /**
     * 函数拼接，不支持，代码太长
     * @param functionDO
     * @param caseId
     * @return
     */
    public String getCodeDetail(ConfFunctionDO functionDO,Long caseId) {
        log.info("走新逻辑,拼接代码{},{}",functionDO,caseId);
        //父函数的code_detail就是完整的函数逻辑，但是要将导入的htest_XX模块替换成对应的模块函数，导入模块去重，重新生成模块逻辑代码
        //1、父函数id
        Long id = functionDO.getId();
        //调用的模块，调用方为当前模块，caller_id=id
        List<ConfModuleRelation> moduleRelations = confFunctionService.getAllModuleRelationByCallId(id);
        List<Long> moduleIdList = new ArrayList<>();
        moduleIdList.add(id);
        if(CollectionUtils.isNotEmpty(moduleRelations)){
            Set<Long> moduleIds= moduleRelations.stream().map(ConfModuleRelation::getModuleId).collect(Collectors.toSet());
            moduleIdList.addAll(moduleIds);
        }
        //2、查询所有模块的子函数
        //3、并拼接完整函数逻辑代码
        List<ConfFunctionSub> functionSubs = confFunctionService.getAllSubFuncByParentIds(moduleIdList);
        Set<String> importSet = new HashSet<>();
        String codeDetail = "";
        if(CollectionUtils.isNotEmpty(functionSubs)){
            for(ConfFunctionSub sub:functionSubs){
                String header = sub.getHeader();
                if(StringUtils.isNotBlank(header)){
                    List<String> importList = JSON.parseArray(header, String.class);
                    if(CollectionUtils.isNotEmpty(importList)){
                        importSet.addAll(importList);
                    }
                }
                if(StringUtils.isNotBlank(sub.getCodeDetail())){
                    if(StringUtils.isNotBlank(codeDetail)){
                        codeDetail = codeDetail+"\n\n"+sub.getCodeDetail();
                    }else {
                        codeDetail = codeDetail+"\n"+sub.getCodeDetail();
                    }
                }
            }
        }

        //将importSet用换换行符连接成字符串,去掉包含htest包名
        String header = importSet.stream()
                .filter(anImport->!anImport.contains("htest"))
                .collect(Collectors.joining("\n"));

        if(StringUtils.isNotBlank(header)){
            codeDetail = header+"\n"+codeDetail;
        }
        return codeDetail;
    }

    public void dfsCallModule(Set<Long> callIds,Set<Long> moduleIdList){
        if(CollectionUtils.isEmpty(callIds)){
            return;
        }

        List<ConfModuleRelation> moduleRelations = confFunctionService.getAllModuleRelationByCallIds(callIds);
        if(CollectionUtils.isEmpty(moduleRelations)){
           return;
        }
        Set<Long> curModuleIds= moduleRelations.stream().map(ConfModuleRelation::getModuleId).collect(Collectors.toSet());

        //避免在查找函数时发生A->B->C,S->A, 造成多次查询A的被调用函数，此次做过滤
        for(Long moduleId : moduleIdList){
            if(curModuleIds.contains(moduleId)){
                curModuleIds.remove(moduleId);
            }
        }
        moduleIdList.addAll(curModuleIds);
        dfsCallModule(curModuleIds,moduleIdList);
    }

    /**
     * 生成模块代码，并替换模块代码中的import htest_XX 为 import  htest_XX_{updatedAt} as htest_XX
     * 返回主函数的替换代码，子函数的存入到map中
     * @param functionDO
     * @param fileMarkAndModuleCodeMap
     * @return
     */
    public String generateDependentModule(ConfFunctionDO functionDO,Map<String,String> fileMarkAndModuleCodeMap){

        //1、父函数id
        Long id = functionDO.getId();
        String mainCodeDetail = functionDO.getCodeDetail();
        //2、调用的模块，调用方为当前模块，caller_id=id
        Set<Long> moduleIdList = new HashSet<>();
        //深度搜索所有涉及的模块调用
        dfsCallModule(Collections.singleton(id),moduleIdList);

        //moduleIdList为null,则不需要重新生成模块代码，因为没有引用模块
        log.info("调用的模块为{}",moduleIdList);
        if(CollectionUtils.isEmpty(moduleIdList)){
            return mainCodeDetail;
        }
        moduleIdList.add(id);

        //3、调用模块的文件生成
        List<ConfFunctionDO> moduleList = confFunctionService.getFuncsByIds(moduleIdList);

        //先生成模块的调用关系
        List<ConfModuleRelation> moduleRelations = confFunctionService.getAllModuleRelationByCallIds(moduleIdList);
        if(CollectionUtils.isEmpty(moduleRelations)){
            throw new HTestEngineException("模块调用关系异常！");
        }

        //用于判断模块调用关系是否为空
        Map<Long, List<ConfModuleRelation>> callerIdAndRelationMap = moduleRelations.stream().collect(Collectors.groupingBy(ConfModuleRelation::getCallerId));

        if(CollectionUtils.isNotEmpty(moduleIdList)){

            //用于获取模块的更新时间用于生成调用模块代码的import  htest_XX_{updatedAt} as htest_XX
            Map<String, LocalDateTime> funcNameAndUpdateAtMap = moduleList.stream().collect(Collectors.toMap(ConfFunctionDO::getFunctionName, ConfFunctionDO::getUpdatedAt));
            for(ConfFunctionDO module : moduleList){

                //模块代码中替换import htest_XX 为 import  htest_XX_{updatedAt} as htest_XX
                String fileMark = String.format(PYTHON_FILE_FORMAT, module.getFunctionName(), module.getUpdatedAt().toEpochSecond(ZoneOffset.UTC));

                //如果此模块的调用关系为null,则不需要重新生成模块代码，直接将原始代码存入map即可
                if(callerIdAndRelationMap!=null){
                    List<ConfModuleRelation> relations = callerIdAndRelationMap.get(module.getId());
                    if(CollectionUtils.isEmpty(relations)){
                        fileMarkAndModuleCodeMap.put(fileMark, module.getCodeDetail());
                        continue;

                    }
                }

                FuncParseResult funcParseResult = FunctionInfoParserUtils.parseFuncResult(module.getCodeDetail(), module.getCodeType());
                if(funcParseResult==null){
                    continue;
                }

                List<String> importList =funcParseResult.getModuleList();
                String code = funcParseResult.getCodeDetail();

                if(CollectionUtils.isEmpty(importList)){
                    fileMarkAndModuleCodeMap.put(fileMark, module.getCodeDetail());
                    continue;
                }
                Set<String> importSet = new HashSet<>();
                for(String im:importList){
                    String anImport = im.replace("import", "").trim();
                    if(StringUtils.isNotBlank(anImport)){
                        if(anImport.startsWith("htest")){
                            LocalDateTime updateAt = funcNameAndUpdateAtMap.get(anImport);
                            String fileName = String.format(PYTHON_FILE_FORMAT, anImport, updateAt.toEpochSecond(ZoneOffset.UTC));
                            importSet.add(String.format(PYTHON_IMPORT_FORMAT, fileName, anImport));
                        }else {
                            //普通的import，直接存入set集合
                            importSet.add(im);
                        }
                    }
                }
                //将importSet用换换行符连接成字符串
                String header = importSet.stream().collect(Collectors.joining("\n"));
                if(StringUtils.isNotBlank(header)){
                    code = header+"\n"+code;
                }
                fileMarkAndModuleCodeMap.put(fileMark, code);
            }
        }

        String fileMark = String.format(PYTHON_FILE_FORMAT, functionDO.getFunctionName(), functionDO.getUpdatedAt().toEpochSecond(ZoneOffset.UTC));
        //从map中移除主模块
        String code = fileMarkAndModuleCodeMap.get(fileMark);
        mainCodeDetail=code;

        //当模块循环依赖，但子函数调用不构成循环依赖时，需要生成主模块
        //fileMarkAndModuleCodeMap.remove(fileMark);

        return mainCodeDetail;
    }

    /** 解析python脚本类型的参数值
     * @return null: 执行失败；not null: 执行成功
     * */
    @Override
    public String doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailResultDTO) {

        ConfFunctionDO functionDO = confFunctionService.getById(Long.valueOf(valueDetailResultDTO.getId()));

        if(functionDO==null){
            throw new HTestEngineException("未找到函数："+valueDetailResultDTO.getId());
        }

        boolean flag= StringUtils.isBlank(functionDO.getFunctionList());

        //详细代码
        String codeDetail = functionDO.getCodeDetail();

        //检查该函数是否引用其他模块，模块需要生成执行文件
        Map<String,String> fileMarkAndModuleCodeMap=new HashMap<>();

        //走解析模块逻辑，这里上线默认走新逻辑，如果出错，在去配置里关闭开关，走旧逻辑；如果没问题，再去刷新存量就函数组为新模块
        if(configs.getFuncParseSwitch()==1){
            codeDetail = generateDependentModule(functionDO, fileMarkAndModuleCodeMap);
        }

        log.info("关联的子模块集合,fileMarkAndModuleCodeMap={}",JSON.toJSONString(fileMarkAndModuleCodeMap));

        log.info("case={},flag={},函数{}}", caseId,flag,valueDetailResultDTO.getName());

        //语言类型：Java/Python
        String codeType = functionDO.getCodeType();
        PythonReturnValue returnValue = new PythonReturnValue();
        log.info("脚本类型{}", codeType);
        List<Object> inputParams = valueDetailResultDTO.getChildren().stream()
                //移除[NONE]---验证，def(a=123,b=456,c=None)  def(c=None,a=123,b=456)，会出问题，参数是一对一匹配的，None必须放在最后
                //def A(b, c, a=None)      可以A(2,3)调用=》A(2,3,None)
                //def A(a=None，b=2, c=3 )    A(7,8)调用=》A(7,8,3) 所以None得放在函数末尾
                .filter(p -> !"[NONE]".equalsIgnoreCase(String.valueOf(p.getActualValue())))
                .map(ValueDetailResultDTO::getActualValue)
                .collect(Collectors.toList());
        //类型转换：允许我们将对象强制转换为指定的类或接口类型，并在转换时进行类型检查
        List<Object> paramObjects = inputParams.stream().map(Object.class::cast).collect(Collectors.toList());

        //函数名称 FromName 为子函数
        String functionFromName = valueDetailResultDTO.getFromName();
        //兼容老逻辑
        if(StringUtils.isBlank(functionFromName)){
            functionFromName = functionDO.getFunctionName();
        }

        //参数个数应该为valueDetailResultDTO.getChildren()的列表长度
        int paramNum = paramObjects.size();
        if("Python".equals(codeType)){
            //String fileMark = String.format(PYTHON_FILE_FORMAT, functionDO.getId(), functionDO.getUpdatedAt().toEpochSecond(ZoneOffset.UTC),functionName,paramNum);
                 //执行函数的文件名子必须是子函数命名，因为执行函数需要拼接 result = getExtract_exdata(param1,param2) 部分，
                 // 每次调用的函数不同，故每次需要重新生成文件
                String fileMark = String.format(PYTHON_FILE_FORMAT_V2, functionDO.getFunctionName(), functionDO.getUpdatedAt().toEpochSecond(ZoneOffset.UTC), functionFromName,  paramNum);
                StringBuilder sb = new StringBuilder();
                StringBuilder substringDetail = new StringBuilder();
                sb.append("\nimport sys");
                if (paramNum > 0) {
                    for (int i = 1; i <= paramNum; i++) {
                        sb.append("\nparam").append(i).append(" = sys.argv[").append(i).append("]");
                        if (i == paramNum) {
                            substringDetail.append("param").append(i);
                        } else {
                            substringDetail.append("param").append(i).append(",");
                        }
                    }
                }
//                String newCodeDetail = codeDetail + sb.append("\nresult = ").append(functionDO.getFunctionName()).append("(").append(substringDetail).append(")").append("\nprint(result)");
                String newCodeDetail = codeDetail + sb.append("\nresult = ").append(functionFromName).append("(").append(substringDetail).append(")").append("\nprint(result)");
                log.info("paramNum={},执行python脚本codeDetail={}", paramNum,newCodeDetail);
//                returnValue = ExecutePythonUtils.execute(fileMark, newCodeDetail, inputParams);
                if("prod".equals(appEnv)){
                    //prod环境，接口调用转发到sit

                    ExecutePythonVO pythonVo = ExecutePythonVO.builder()
                            .fileMark(fileMark)
                            .codeDetail(newCodeDetail)
                            .params(inputParams)
                            .fileMarkAndModuleCodeMap(fileMarkAndModuleCodeMap)
                            .build();

                    String proxyResp = HttpClientUtils.doPostJson(proxyPythonUrl, null, null, JSON.toJSONString(pythonVo));

                    returnValue = JSON.parseObject(proxyResp, PythonReturnValue.class);


                }else{
                    returnValue = ExecutePythonUtils.execute(fileMark, newCodeDetail, inputParams, fileMarkAndModuleCodeMap);
                }


        }else if("JavaScript".equals(codeType)){
//            String functionName = functionDO.getFunctionName();
            returnValue = ExecuteJavaScriptUtils.execute(functionFromName, paramObjects, codeDetail);
        }
        if (returnValue.getCode() != 0) {
            log.error("执行脚本出错,函数名={},脚本类型{},returnValue.getReturnValue={}", valueDetailResultDTO.getName(),codeType,returnValue.getReturnValue());
            throw new HTestEngineException(String.format("执行脚本出错,函数名%s,脚本类型%s,实际异常信息：%s",valueDetailResultDTO.getName(),codeType,returnValue.getReturnValue()));
        }
        return String.valueOf(returnValue.getReturnValue());
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        paramParseFactory.register(ValueDetailTypeEnum.FUNCTION.getCode(), this);
    }

}
