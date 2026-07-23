package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.func.AddSubFuncReq;
import cn.caijiajia.htestauto.common.req.func.QuerySubFuncListReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.resp.ConfFuncSubDetailResp;
import cn.caijiajia.htestauto.common.resp.EditSubFuncReq;

import cn.caijiajia.htestauto.common.vo.FuncParseResult;
import cn.caijiajia.htestauto.common.vo.FunctionArrayDataVO;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.domain.ConfFunction;
import cn.caijiajia.htestauto.domain.ConfFunctionSub;
import cn.caijiajia.htestauto.domain.ConfModuleRelation;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.ConfFunctionMapper;
import cn.caijiajia.htestauto.mapper.ConfFunctionSubMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.htestauto.utils.FunctionInfoParserUtils;
import cn.caijiajia.htestauto.utils.JavaBeanUtils;
import cn.caijiajia.htestauto.utils.PythonFunctionParser;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.alibaba.fastjson.serializer.SerializerFeature.WriteMapNullValue;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/2/8 17:02
 **/

@Service
@Slf4j
public class ConfFunctionSubService {

    @Resource
    private ConfFunctionMapper confFunctionMapper;

    @Resource
    private ConfFunctionSubMapper confFunctionSubMapper;

    @Resource
    private ConfModuleRelationService confModuleRelationService;

    @Resource
    private ConfFunctionService confFunctionService;

    @Resource
    private InnerSsoCacheService innerSsoCacheService;

    @Resource
    private Configs configs;


    public List<ConfFunctionSub> queryModuleFuncPage(QuerySubFuncListReq req) {

        PageHelper.startPage(req.getPageNum(), req.getPageSize());

        Condition<ConfFunctionSub> condition = new Condition<>(ConfFunctionSub.class);
        if(req.getModuleId()!=null){
            condition.and().andEqual(ConfFunctionSub::getParentId, req.getModuleId());
        }
        //where parent_id=#{moduleId} and (name like '%#{search}%' or function_name like '%#{search}%')
        if (StringUtils.isNotEmpty(req.getSearch())) {
            condition.and().andLike(ConfFunctionSub::getName, "%" + req.getSearch() + "%").orLike(ConfFunctionSub::getFunctionName, "%" + req.getSearch() + "%");
        }

        if (StringUtils.isNotEmpty(req.getFuncName())) {
            condition.and().andLike(ConfFunctionSub::getFunctionName, "%" + req.getFuncName() + "%");
        }

        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(ConfFunctionSub::getName, "%" + req.getName() + "%");
        }

        if(StringUtils.isNotBlank(req.getOwner())){
            condition.and().andEqual(ConfFunctionSub::getOwner, req.getOwner());
        }

        if (StringUtils.isNotBlank(req.getOrg())) {
            condition.and().andEqual(ConfFunctionSub::getOrg, req.getOrg());
        }

        return confFunctionSubMapper.findAllByCondition(condition);
    }

    @Transactional(rollbackFor = Exception.class)
    public CommonResp<String> addSubConfFunction(AddSubFuncReq req) {

        if(req.getParentId()==null || StringUtils.isBlank(req.getCodeDetail())){
            return CommonRespUtils.error("函数逻辑代码不能为Null");
        }

        ConfFunction module = confFunctionService.getFuncById(req.getParentId());

        if(module==null){
            return CommonRespUtils.error("模块不存在");
        }

        ConfFunctionSub confFunctionSub = new ConfFunctionSub();
        //1、解析函数名，参数个数、参数列表、导入模块、逻辑代码、功能描述
        FuncParseResult funcParseResult = parseFunction(req.getCodeDetail(), module.getCodeType());

        if(funcParseResult==null){
            throw new HTestAutoException("函数逻辑解析出错");
        }
        List<FunctionArrayDataVO> funcList = funcParseResult.getFuncList();
        if(CollectionUtils.isEmpty(funcList)){
            throw new HTestAutoException("函数名不能为空");
        }
        FunctionArrayDataVO parseFunc = funcList.get(0);
        //2、校验同一模块下函数名不得重复，函数体内必须要有功能描述信息；只能有一个函数，判断多余
//        Set<String> funcNameSet = funcList.stream().map(FunctionArrayDataVO::getFuncName).collect(Collectors.toSet());
//        if(funcNameSet.size()!=funcList.size()){
//            return CommonRespUtils.error(10001,"新增函数中存在同名函数，请修改新增函数中的方法名!");
//        }

        ConfFunctionSub subFunc = findOneSubFuncByName(req.getParentId(), parseFunc.getFuncName(),null);
        if(subFunc!=null){
            return CommonRespUtils.error(10001,"新增函数名在模块中已存在，请修改新增函数名："+subFunc.getFunctionName());
        }

        List<String> commentList = funcParseResult.getCommentList();
        if(CollectionUtils.isEmpty(commentList)){
            return CommonRespUtils.error(10001,"函数体内必须要有功能描述信息，请补充完整!");
        }

        //3、校验通过，自动获取当前模块下的全部函数逻辑代码+全部导入模块(自动去重)，重新生成模块逻辑代码并更新conf_function.code_detail
        //4、同时保存自动识别以htest_开头的导入模块，并建立模块与htest_开头的模块的关联关系并落表conf_module_relation

        List<String> moduleList = funcParseResult.getModuleList();
        //List<String> relationModuleName = new ArrayList<>();

        for (String mo : moduleList) {
            String anImport = mo.replace("import", "").trim();
            if(StringUtils.isNotBlank(anImport)){
                if(anImport.startsWith("htest")){
                    //保存模块与模块的关联关系
                    ConfFunction relationFunc = confFunctionService.getByFunctionName(anImport);
                    if(relationFunc==null){
                        throw new HTestAutoException("函数逻辑代码中导入的模块不存在："+anImport);
                    }

                    //先查询是否已保存了关系，如果已保存则跳过
                    if(confModuleRelationService.getOneRelation(req.getParentId(),relationFunc.getId())!=null){
                        continue;
                    }

                    ConfModuleRelation confModuleRelation = new ConfModuleRelation();
                    confModuleRelation.setCallerType(0);
                    //调用方
                    confModuleRelation.setCallerId(req.getParentId());
                    confModuleRelation.setModuleId(relationFunc.getId());
                    confModuleRelation.setCreatedBy(ParameterThreadLocal.getName());
                    confModuleRelationService.save(confModuleRelation);
                }
            }
        }
        confFunctionSub.setParentId(req.getParentId());
        confFunctionSub.setFunctionName(parseFunc.getFuncName());
        confFunctionSub.setName(req.getName());
        confFunctionSub.setParamNum(parseFunc.getParamNum());
        confFunctionSub.setParamList(JSON.toJSONString(parseFunc.getParamMap(),WriteMapNullValue));
        confFunctionSub.setHeader(JSON.toJSONString(moduleList));
        confFunctionSub.setTitle(parseFunc.getFunc());

        //逻辑代码去掉Header部分才行
        confFunctionSub.setCodeDetail(funcParseResult.getCodeDetail());
        //函数功能描述
        //confFunctionSub.setDescription(JSON.toJSONString(commentList));
        confFunctionSub.setOwner(ParameterThreadLocal.getName());
        confFunctionSub.setOrg(innerSsoCacheService.getOrgByCommonName(confFunctionSub.getOwner()));
        confFunctionSub.setCreatedBy(ParameterThreadLocal.getName());
        save(confFunctionSub);

        //重新生成模块逻辑代码并更新conf_function.code_detail
        updateModuleCodeDetail(req.getParentId());

        return CommonRespUtils.success();
    }


    /** 重新生成模块逻辑代码并更新conf_function.code_detail */
    public void updateModuleCodeDetail(Long parentId){
        List<ConfFunctionSub> allSubFuncs = getAllSubFuncByParentId(parentId);
        Set<String> importSet = new HashSet<>();
        String codeDetail = "";
        if(CollectionUtils.isNotEmpty(allSubFuncs)){
            for(ConfFunctionSub sub:allSubFuncs){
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

        //将importSet用换换行符连接成字符串
        String header = importSet.stream().collect(Collectors.joining("\n"));
        ConfFunction confFunction = new ConfFunction();
        confFunction.setId(parentId);
        if(StringUtils.isBlank(codeDetail)&&StringUtils.isBlank(header)){
            confFunction.setCodeDetail("");
        }else if (StringUtils.isNotBlank(header)){
            confFunction.setCodeDetail(header+"\n"+codeDetail);
        }else {
            confFunction.setCodeDetail(codeDetail);
        }
        confFunctionService.updateFunc(confFunction);

        //同时更新，调用模块的更新时间
        List<ConfModuleRelation> allModuleRelation = confModuleRelationService.getAllModuleRelationByModuleId(parentId);
        if(CollectionUtils.isEmpty(allModuleRelation)){
            return;
        }

        allModuleRelation.forEach(confModuleRelation -> {

            ConfFunction conFunc =  new ConfFunction();
            conFunc.setId(confModuleRelation.getCallerId());
            conFunc.setUpdatedAt(LocalDateTime.now());
            confFunctionMapper.updateByPrimaryKey(conFunc);
        });


    }

    public FuncParseResult parseFunction(String funcScript, String codeType) {
        return FunctionInfoParserUtils.parseFuncResult(funcScript,codeType);
    }

    public List<PythonFunctionParser.FunctionInfo> parseFunctionBody(String funcScript, String codeType) {
        return PythonFunctionParser.parsePythonFunctions(funcScript,codeType);
    }

    public ConfFuncSubDetailResp getSubFuncDetail(Long id) {

        ConfFunctionSub confFunctionSub = confFunctionSubMapper.findByPrimaryKey(id);
        ConfFuncSubDetailResp funcSubDetailResp = JavaBeanUtils.copyBean(confFunctionSub, ConfFuncSubDetailResp.class);

        if(StringUtils.equals(funcSubDetailResp.getOwner(),ParameterThreadLocal.getName())){
            //用户是当前关键字负责人，可编辑
            funcSubDetailResp.setEditable(1);
        }

        //获取管理员配置列表
        List<String> adminConfigs = configs.getAdminConfigs();
        if(CollectionUtils.isNotEmpty(adminConfigs) && adminConfigs.contains(ParameterThreadLocal.getName())){
            //用户是管理员，可编辑
            funcSubDetailResp.setEditable(1);
        }

        //codeDetail 需要拼接成完整代码
        List<String> importList = JSON.parseArray(confFunctionSub.getHeader(), String.class);
        if(CollectionUtils.isNotEmpty(importList)){
            String header = importList.stream().collect(Collectors.joining("\n"));
            funcSubDetailResp.setCodeDetail(header+"\n\n"+funcSubDetailResp.getCodeDetail());
        }

        return funcSubDetailResp;


    }

    public CommonResp<String> updateSubFuncBaseInfo(Long id, EditSubFuncReq req) {

        if(id==null){
            return CommonRespUtils.error("id不能为空");
        }
        ConfFunctionSub subFunc = confFunctionSubMapper.findByPrimaryKey(id);
        if(subFunc==null){
            return CommonRespUtils.error("id对应的函数不存在");
        }

        ConfFunctionSub confFunctionSub = JavaBeanUtils.copyBean(req, ConfFunctionSub.class);
        //根据id更新
        confFunctionSub.setId(id);

        //负责人有修改，同步修改负责组
        if (StringUtils.isNotEmpty(req.getOwner()) && !StringUtils.equals(req.getOwner(), subFunc.getOwner())) {
            confFunctionSub.setOrg(innerSsoCacheService.getOrgByCommonName(req.getOwner()));
        }

        this.update(confFunctionSub);

        return CommonRespUtils.success();
    }

    /**
     * （3）点击“保存”按钮，校验必输项的同时，系统会自动从逻辑代码中解析出“函数名、参数个数、参数列表、导入模块、逻辑代码、功能描述”，
     *     校验同一模块下函数名不得重复，函数体内必须要有功能描述信息；
     * （4）校验通过后方能保存，同时自动获取当前模块下的全部函数逻辑代码 + 全部导入模块（自动去重），重新生成模块逻辑代码并更新conf_function.code_detail；
     * （5）同时在保存时还要自动识别以“htest_”开头的导入模块，并建立本模块与“htest_”开头模块的调用关系并落表conf_module_relation；
     *
     * @param id
     * @param req
     * @return
     */

    @Transactional(rollbackFor = Exception.class)
    public CommonResp<String> updateSubFuncCode(Long id, EditSubFuncReq req) {

        if(id == null){
            return CommonRespUtils.error("修改函数Id不能为空");
        }

        ConfFunctionSub subFunc = confFunctionSubMapper.findByPrimaryKey(id);
        if(subFunc==null){
            return CommonRespUtils.error("id对应的函数不存在");
        }
        ConfFunction module = confFunctionService.getFuncById(subFunc.getParentId());
        if(module==null){
            return CommonRespUtils.error("父模块不存在");
        }
        if(StringUtils.isBlank(req.getCodeDetail())){
            return CommonRespUtils.error("函数逻辑不能为空");
        }

        //函数体+header相等则直接返回

        //1、解析函数名，参数个数、参数列表、导入模块、逻辑代码、功能描述
        FuncParseResult funcParseResult = parseFunction(req.getCodeDetail(), module.getCodeType());
        if(funcParseResult==null){
            throw new HTestAutoException("函数逻辑解析出错");
        }
        //功能描述，函数体内必须要有功能描述信息；
        List<String> commentList = funcParseResult.getCommentList();

        if(CollectionUtils.isEmpty(commentList)){
            return CommonRespUtils.error(10001,"函数体内必须要有功能描述信息，请补充完整!");
        }

        //导入模块列表
        List<String> moduleList = funcParseResult.getModuleList();

        //解析函数体
        String parseCode = funcParseResult.getCodeDetail();

        List<FunctionArrayDataVO> funcList = funcParseResult.getFuncList();
        if(CollectionUtils.isEmpty(funcList)){
            throw new HTestAutoException("函数名不能为空");
        }

        //2、编辑只需校验函数名称是否改变，改变了需要校验是否重名，重名则提示
        FunctionArrayDataVO parseSunFunc = funcList.get(0);
        ConfFunctionSub func = findOneSubFuncByName(subFunc.getParentId(), parseSunFunc.getFuncName(),id);
        if(func!=null){
            return CommonRespUtils.error(10001,"修改的函数名在模块中已存在，请重新命名函数："+parseSunFunc.getFuncName());
        }

        subFunc.setFunctionName(parseSunFunc.getFuncName());
        subFunc.setParamNum(parseSunFunc.getParamNum());
        subFunc.setParamList(JSON.toJSONString(parseSunFunc.getParamMap(),WriteMapNullValue));
        subFunc.setTitle(parseSunFunc.getFunc());

        if(!StringUtils.equals(parseCode,subFunc.getCodeDetail())){
            //逻辑代码去掉Header部分才行
            subFunc.setCodeDetail(parseCode);
        }

        if(!StringUtils.equals(JSON.toJSONString(moduleList),subFunc.getHeader())){

            String header = subFunc.getHeader();
            List<String> headerList = JSON.parseArray(header, String.class);

            //更新模块与模块的关联关系
            for (String mo : moduleList) {
                //包含就跳过
                if(header.contains(mo)){
                    headerList.remove(mo);
                    continue;
                }
                //不包含就新增
                String anImport = mo.replace("import", "").trim();
                if(StringUtils.isNotBlank(anImport)){
                    if(anImport.startsWith("htest")){
                        //保存模块与模块的关联关系
                        ConfFunction relationFunc = confFunctionService.getByFunctionName(anImport);
                        if(relationFunc==null){
                            throw new HTestAutoException("函数逻辑代码中导入的模块不存在："+anImport);
                        }
                        //先查询是否已保存了关系，如果已保存则跳过
                        if(confModuleRelationService.getOneRelation(subFunc.getParentId(),relationFunc.getId())!=null){
                            continue;
                        }
                        ConfModuleRelation confModuleRelation = new ConfModuleRelation();
                        confModuleRelation.setCallerType(0);
                        //调用方
                        confModuleRelation.setCallerId(subFunc.getParentId());
                        //被调用的
                        confModuleRelation.setModuleId(relationFunc.getId());
                        confModuleRelation.setCreatedBy(ParameterThreadLocal.getName());
                        confModuleRelationService.save(confModuleRelation);
                    }
                }
            }
            //剩下的导入模块移除
            if(!headerList.isEmpty()){
                for(String mo : headerList){
                    String anImport = mo.replace("import", "").trim();
                    if(anImport.startsWith("htest")){
                        ConfFunction relationFunc = confFunctionService.getByFunctionName(anImport);
                        if(relationFunc!=null){
                            //移除模块与模块的关联关系
                            confModuleRelationService.deleteByCallerIdAndModuleId(subFunc.getParentId(),relationFunc.getId());
                        }

                    }

                }
            }
            subFunc.setHeader(JSON.toJSONString(moduleList));
        }
        update(subFunc);

        //重新生成模块逻辑代码并更新conf_function.code_detail
        updateModuleCodeDetail(subFunc.getParentId());

        return CommonRespUtils.success();
    }


    //批量解析子函数
    public void batchParseSubFunction(List<Long> ids){

        if(CollectionUtils.isEmpty(ids)){
            return;
        }

        for (int i = 0; i < ids.size(); i++) {

            try {
                parseSubFunction(ids.get(i));
            }catch(Exception e){
                log.error("批量解析函数出错:", e);
                log.error("批量解析函数出错,id={} 的函数解析报错{} ",ids.get(i),e.getMessage());
            }

        }
    }

    /** 更新旧的函数数据*/
    @Transactional(rollbackFor = Exception.class)
    public void parseSubFunction(Long id){

        if(id==null){
            throw new HTestAutoException("id不能为空");
        }

        ConfFunction module = confFunctionService.getFuncById(id);

        if(module==null){
            throw new HTestAutoException("函数不存在！");
        }

        //1、解析函数名，参数个数、参数列表、导入模块、逻辑代码、功能描述
        FuncParseResult funcParseResult = parseFunction(module.getCodeDetail(), module.getCodeType());
        List<PythonFunctionParser.FunctionInfo>  functionInfos= parseFunctionBody(funcParseResult.getCodeDetail(), module.getCodeType());
        if(CollectionUtils.isEmpty(functionInfos)){
            throw new HTestAutoException("函数代码体解析出错");
        }
        log.info("funcParseResult:size={},{}" , functionInfos.size(),JSON.toJSONString(funcParseResult));
        Map<String, String> funcNameAndCodeMap = functionInfos.stream()
                .collect(Collectors
                        .toMap(PythonFunctionParser.FunctionInfo::getName, PythonFunctionParser.FunctionInfo::getBody, (v1, v2) -> v1));

        if(funcParseResult==null){
            throw new HTestAutoException("函数逻辑解析出错");
        }
        List<FunctionArrayDataVO> funcList = funcParseResult.getFuncList();
        if(CollectionUtils.isEmpty(funcList)){
            throw new HTestAutoException("函数名不能为空");
        }
        List<String> commentList = funcParseResult.getCommentList();

        List<String> moduleList = funcParseResult.getModuleList();

        for(FunctionArrayDataVO parseFunc : funcList){
            ConfFunctionSub subFunc = findOneSubFuncByName(id, parseFunc.getFuncName(),null);
            if(subFunc!=null){
                throw new HTestAutoException(10001,"新增函数名在模块中已存在，请修改新增函数名："+subFunc.getFunctionName());
            }
            ConfFunctionSub confFunctionSub = new ConfFunctionSub();
            confFunctionSub.setParentId(id);
            confFunctionSub.setFunctionName(parseFunc.getFuncName());
            confFunctionSub.setName("");
            confFunctionSub.setParamNum(parseFunc.getParamNum());
            confFunctionSub.setParamList(JSON.toJSONString(parseFunc.getParamMap(),WriteMapNullValue));
            confFunctionSub.setHeader(JSON.toJSONString(moduleList));
            confFunctionSub.setTitle(parseFunc.getFunc());

            //todo 逻辑代码去掉Header部分才行
            confFunctionSub.setCodeDetail(funcNameAndCodeMap.getOrDefault(parseFunc.getFuncName(), ""));

            confFunctionSub.setOwner(module.getCreatedBy());
            confFunctionSub.setOrg(innerSsoCacheService.getOrgByCommonName(confFunctionSub.getOwner()));
            confFunctionSub.setCreatedBy(ParameterThreadLocal.getName());
            save(confFunctionSub);
        }

        ConfFunction confFunction = new ConfFunction();
        confFunction.setId(id);
        //正确解析后,需要清空function_list字段
        confFunction.setFunctionList("");
        confFunction.setFunctionName("htest_"+module.getFunctionName());
        //函数的org字段赋值
        confFunction.setOrg(innerSsoCacheService.getOrgByCommonName(module.getCreatedBy()));
        confFunctionService.updateFunc(confFunction);
    }

    public void save(ConfFunctionSub confFunctionSub){
        confFunctionSub.setUpdatedBy(ParameterThreadLocal.getName());
        confFunctionSubMapper.save(confFunctionSub);
    }

    public void update(ConfFunctionSub confFunctionSub){
        confFunctionSub.setUpdatedBy(ParameterThreadLocal.getName());
        confFunctionSub.setUpdatedAt(null);
        confFunctionSubMapper.updateByPrimaryKey(confFunctionSub);

    }

    public List<ConfFunctionSub> getAllSubFuncByParentId(Long parentId) {

        Condition<ConfFunctionSub> condition = new Condition<>(ConfFunctionSub.class);
        condition.and().andEqual(ConfFunctionSub::getParentId, parentId);

        return confFunctionSubMapper.findAllByCondition(condition);
    }

    public List<ConfFunctionSub> getAllSubFuncByParentIds(List<Long> parentIds) {
        if(CollectionUtils.isEmpty(parentIds)){
            return Collections.emptyList();
        }

        Condition<ConfFunctionSub> condition = new Condition<>(ConfFunctionSub.class);
        condition.and().andIn(ConfFunctionSub::getParentId, parentIds);

        return confFunctionSubMapper.findAllByCondition(condition);
    }

    public ConfFunctionSub findOneSubFuncByName(Long parentId, String funcName,Long excludeId) {

        Condition<ConfFunctionSub> condition = new Condition<>(ConfFunctionSub.class);
        condition.and().andEqual(ConfFunctionSub::getParentId, parentId);
        condition.and().andEqual(ConfFunctionSub::getFunctionName, funcName);
        if(excludeId!=null){
            condition.and().andNotEqual(ConfFunctionSub::getId, excludeId);
        }

        return confFunctionSubMapper.findOne(condition);
    }

    public ConfFunctionSub findOneSubFuncByNames(Long parentId, Set<String> funcNames) {

        Condition<ConfFunctionSub> condition = new Condition<>(ConfFunctionSub.class);
        condition.and().andEqual(ConfFunctionSub::getParentId, parentId);
        condition.and().andIn(ConfFunctionSub::getName, funcNames);

        return confFunctionSubMapper.findOne(condition);
    }
}
