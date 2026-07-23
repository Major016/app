package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.AddConfFunctionReq;
import cn.caijiajia.htestauto.common.req.QueryConfFunctionReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.resp.ModuleDetailResp;
import cn.caijiajia.htestauto.common.vo.FunctionArrayDataVO;
import cn.caijiajia.htestauto.common.vo.FunctionListVO;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.domain.ConfFunction;
import cn.caijiajia.htestauto.domain.ConfFunctionSub;
import cn.caijiajia.htestauto.dto.enums.StatusEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.ConfFunctionMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.htestauto.utils.FunctionInfoParserUtils;
import cn.caijiajia.htestauto.utils.JavaBeanUtils;
import cn.caijiajia.htestauto.utils.PageUtils;
import com.alibaba.fastjson.JSON;

import com.alibaba.fastjson.serializer.SerializerFeature;

import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @author chenxiao
 * @date 2024/3/22
 */
@Service
@Slf4j
public class ConfFunctionService {

    @Resource
    private ConfFunctionMapper confFunctionMapper;

    @Resource
    private InnerSsoCacheService innerSsoCacheService;

    @Resource
    private ConfFunctionSubService confFunctionSubService;

    @Resource
    private Configs configs;

    /** 新增函数 */
    public Long add(AddConfFunctionReq req) {
        ConfFunction confFunction1 = this.getByFunctionName(req.getFunctionName());
        if (confFunction1 != null) {
            throw new HTestAutoException("存在同名函数，请修改函数方法名!");
        }
        ConfFunction confFunction = new ConfFunction();
        BeanUtils.copyProperties(req, confFunction);
        confFunction.setCreatedBy(ParameterThreadLocal.getName());
        confFunction.setUpdatedBy(ParameterThreadLocal.getName());

        confFunction.setOwner(ParameterThreadLocal.getName());
        if(StringUtils.isNotEmpty(confFunction.getOwner())){
            confFunction.setOrg(innerSsoCacheService.getOrgByCommonName(confFunction.getOwner()));
        }
        confFunctionMapper.save(confFunction);
        return confFunction.getId();
    }

    /** 修改函数 */
    public CommonResp<String> update(Long id, AddConfFunctionReq req) {

        if(id==null){
            return CommonRespUtils.error(10001,"id不能为空");
        }

        try{
            //1、校验函数是否合法【暂时不做校验】
            ConfFunction confFunction = new ConfFunction();
            BeanUtils.copyProperties(req, confFunction);

            //2、解析函数并落表
            if(StringUtils.isNotBlank(req.getCodeDetail())){
                //先查表：确定类型
                String codeType = req.getCodeType();
                ConfFunction function = confFunctionMapper.findByPrimaryKey(id);
                if(function!=null){
                    codeType =function.getCodeType();
                }
                List<FunctionArrayDataVO> functionArrayDataVOS = parseFunction(req.getCodeDetail(),codeType);

                //校验functionArrayDataVOS里的函数是否重名
                if(CollectionUtils.isNotEmpty(functionArrayDataVOS)){
                    Set<String> funcNameSet = functionArrayDataVOS.stream().map(FunctionArrayDataVO::getFuncName).collect(Collectors.toSet());
                    if(funcNameSet.size()!=functionArrayDataVOS.size()){
                        return CommonRespUtils.error(10001,"函数组中存在同名函数，请修改函数组中的方法名!");
                    }
                }

                String funcList=JSON.toJSONString(functionArrayDataVOS,SerializerFeature.WriteMapNullValue);
                confFunction.setFunctionList(funcList);
            }

            if("".equals(req.getCodeDetail())){
                //todo 可能有其他属性
                confFunction.setFunctionList("");
            }

            confFunction.setId(id);
            confFunction.setUpdatedBy(ParameterThreadLocal.getName());
            confFunctionMapper.updateByPrimaryKey(confFunction);
            return CommonRespUtils.success();

        }catch (Exception e){
            log.error("解析函数失败，{}",e);
//            return CommonRespUtils.error(10001,"解析函数失败，请检查函数是否正确");
            return CommonRespUtils.error(10001,e.getMessage());
        }

    }

    /** 修改模块基本信息 */
    public CommonResp<String> updateModule(Long id, AddConfFunctionReq req) {

        if(id==null){
            return CommonRespUtils.error(10001,"id不能为空");
        }

        ConfFunction originConfFunc = confFunctionMapper.findByPrimaryKey(id);

        ConfFunction confFunction = new ConfFunction();
        BeanUtils.copyProperties(req, confFunction);

        //负责人有修改，同步修改负责组
        if (StringUtils.isNotEmpty(req.getOwner()) && !StringUtils.equals(req.getOwner(), originConfFunc.getOwner())) {
            confFunction.setOrg(innerSsoCacheService.getOrgByCommonName(req.getOwner()));
        }

        confFunction.setId(id);
        confFunction.setUpdatedBy(ParameterThreadLocal.getName());
        confFunctionMapper.updateByPrimaryKey(confFunction);
        return CommonRespUtils.success();
    }

    public List<FunctionArrayDataVO>  parseFunction(String funcScript,String codeType) {
        return FunctionInfoParserUtils.parseFunction(funcScript,codeType);
    }

    /** 根据ID查询 */
    public FunctionListVO getById(Long id) {

        ConfFunction confFunction = confFunctionMapper.findByPrimaryKey(id);
        FunctionListVO functionListVO = new FunctionListVO();
        BeanUtils.copyProperties(confFunction, functionListVO);
        String functionList = confFunction.getFunctionList();
        if (StringUtils.isNotEmpty(functionList)) {
            List<FunctionArrayDataVO> functionArrayDataVOS = JSON.parseArray(functionList, FunctionArrayDataVO.class);
            functionListVO.setChildren(functionArrayDataVOS);
        }
        return functionListVO;
    }

    /** 根据ID查询模块基本信息 */
    public ModuleDetailResp getModuleById(Long id) {

        ConfFunction confFunction = confFunctionMapper.findByPrimaryKey(id);
        ModuleDetailResp moduleDetailResp = JavaBeanUtils.copyBean(confFunction, ModuleDetailResp.class);
        if(StringUtils.equals(moduleDetailResp.getOwner(),ParameterThreadLocal.getName())){
            //用户是当前关键字负责人，可编辑
            moduleDetailResp.setEditable(1);
        }
        //获取管理员配置列表
        List<String> adminConfigs = configs.getAdminConfigs();
        if(CollectionUtils.isNotEmpty(adminConfigs) && adminConfigs.contains(ParameterThreadLocal.getName())){
            //用户是管理员，可编辑
            moduleDetailResp.setEditable(1);
        }
        return moduleDetailResp;
    }

    /** 查询列表 */
    public PageInfo<FunctionListVO> queryList(QueryConfFunctionReq req) {
        Condition<ConfFunction> condition = new Condition<>(ConfFunction.class);
        if (StringUtils.isNotEmpty(req.getFunctionName())) {
            condition.and().andLike(ConfFunction::getFunctionName, "%" + req.getFunctionName() + "%");
        }
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(ConfFunction::getName, "%" + req.getName() + "%");
        }
        if (CollectionUtils.isNotEmpty(req.getCodeTypeList())) {
            condition.and().andIn(ConfFunction::getCodeType, req.getCodeTypeList());
        }
        if (CollectionUtils.isNotEmpty(req.getTypeList())) {
            condition.and().andIn(ConfFunction::getType, req.getTypeList());
        }
        if (CollectionUtils.isNotEmpty(req.getStatusList())) {
            condition.and().andIn(ConfFunction::getStatus, req.getStatusList());
        }
        if (CollectionUtils.isNotEmpty(req.getCreateUserList())) {
            condition.and().andIn(ConfFunction::getCreatedBy, req.getCreateUserList());
        }
        if (StringUtils.isNotEmpty(req.getUpdatedBy())) {
            condition.and().andEqual(ConfFunction::getUpdatedBy, req.getUpdatedBy());
        }
        Hints<ConfFunction> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);

//        return confFunctionMapper.findAllByConditionHints(condition, hints);

        List<ConfFunction> confFunctionList = confFunctionMapper.findAllByConditionHints(condition, hints);

        return PageUtils.convertPageResp(confFunctionList, FunctionListVO.class, (confFunction, functionListVO) -> {
            if(confFunction!=null){
                String functionList = confFunction.getFunctionList();
                if (StringUtils.isNotEmpty(functionList)) {
                    List<FunctionArrayDataVO> functionArrayDataVOS = JSON.parseArray(functionList, FunctionArrayDataVO.class);
                    functionListVO.setChildren(functionArrayDataVOS);
                }
            }
        });
    }
    /** 查询模块列表 */
    public PageInfo<FunctionListVO> queryModuleList(QueryConfFunctionReq req) {
        Condition<ConfFunction> condition = new Condition<>(ConfFunction.class);

        //模块
        if (StringUtils.isNotEmpty(req.getFunctionName())) {
            condition.and().andLike(ConfFunction::getFunctionName, "%" + req.getFunctionName() + "%");
        }
        //功能
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(ConfFunction::getName, "%" + req.getName() + "%");
        }
        //语言类型
        if (CollectionUtils.isNotEmpty(req.getCodeTypeList())) {
            condition.and().andIn(ConfFunction::getCodeType, req.getCodeTypeList());
        }
        //引擎
        if (CollectionUtils.isNotEmpty(req.getEngineList())) {
            condition.and().andIn(ConfFunction::getEngine, req.getEngineList());
        }
        //性质：函数类型
        if (CollectionUtils.isNotEmpty(req.getTypeList())) {
            condition.and().andIn(ConfFunction::getType, req.getTypeList());
        }
        //状态
        if (CollectionUtils.isNotEmpty(req.getStatusList())) {
            condition.and().andIn(ConfFunction::getStatus, req.getStatusList());
        }
        //负责人
        if (StringUtils.isNotEmpty(req.getOwner())) {
            condition.and().andEqual(ConfFunction::getOwner, req.getOwner());
        }
        //负责组
        if (StringUtils.isNotEmpty(req.getOrg())) {
            condition.and().andEqual(ConfFunction::getOrg, req.getOrg());
        }
        Hints<ConfFunction> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);

        List<ConfFunction> confFunctions = confFunctionMapper.findAllByConditionHints(condition, hints);
        if(CollectionUtils.isEmpty(confFunctions)){
            //return CommonRespUtils.buildPageResult(Collections.emptyList());
            PageInfo<FunctionListVO> pageResp = new PageInfo<>();
            pageResp.setList(Collections.emptyList());
            pageResp.setPageSize(req.getPageSize());
            pageResp.setPageNum(req.getPageNum());
            return pageResp;
        }
        PageInfo<ConfFunction> pageRespBase = new PageInfo<>(confFunctions);

        List<Long> moudleIds = confFunctions.stream().map(ConfFunction::getId).collect(Collectors.toList());

        List<ConfFunctionSub> subFuncs = confFunctionSubService.getAllSubFuncByParentIds(moudleIds);

        Map<Long, List<ConfFunctionSub>> subFuncMap = subFuncs.stream().collect(Collectors.groupingBy(ConfFunctionSub::getParentId));

        List<FunctionListVO> collect = confFunctions.stream().map(func -> {
            FunctionListVO functionListVO = new FunctionListVO();
            BeanUtils.copyProperties(func, functionListVO);
            if(StringUtils.isNotEmpty(func.getFunctionList())){
                //兼容老逻辑
                List<FunctionArrayDataVO> functionArrayDataVOS = JSON.parseArray(func.getFunctionList(), FunctionArrayDataVO.class);
                functionListVO.setChildren(functionArrayDataVOS);
                return functionListVO;
            }
            List<FunctionArrayDataVO> children = new ArrayList<>();
            if (subFuncMap != null && !subFuncMap.isEmpty()) {
                List<ConfFunctionSub> subs = subFuncMap.get(func.getId());
                if (CollectionUtils.isNotEmpty(subs)) {
                    subs.forEach(sub->{
                        FunctionArrayDataVO build = FunctionArrayDataVO.builder()
                                .funcName(sub.getFunctionName())
                                .name(sub.getName())
                                .paramNum(sub.getParamNum())
                                .func(sub.getTitle())
                                .paramMap(null)
                                .build();
                        String paramList = sub.getParamList();
                        if(StringUtils.isNotEmpty(paramList)){
                            LinkedHashMap<String,Object> paramMap = JSON.parseObject(paramList, LinkedHashMap.class);
                            build.setParamMap(paramMap);
                        }
                        children.add(build);
                    });
                }
            }
            functionListVO.setChildren(children);
            return functionListVO;
        }).collect(Collectors.toList());

        PageInfo<FunctionListVO> pageResp = new PageInfo<>();
        pageResp.setList(collect);
        pageResp.setTotal(pageRespBase.getTotal());
        pageResp.setPageSize(req.getPageSize());
        pageResp.setPageNum(req.getPageNum());;
        return pageResp;
    }

    /** python脚本文件格式，{id}_{funcName}_{updatedAt} */
    private static final String PYTHON_FILE_FORMAT = "%s_%s_%s";

    /** 模块逻辑代码下载 */
    public void downloadModule(Long id) {

        ConfFunction confFunction = confFunctionMapper.findByPrimaryKey(id);
        if(confFunction==null){
            throw new HTestAutoException("模块不存在");
        }

        if(StringUtils.isEmpty(confFunction.getCodeDetail())){
            throw new HTestAutoException("模块代码为空");
        }

        String fileMark=String.format(PYTHON_FILE_FORMAT, confFunction.getId(), confFunction.getUpdatedAt().toEpochSecond(ZoneOffset.UTC),confFunction.getFunctionName());
        createPythonFile(fileMark, confFunction.getCodeDetail());
    }

    public Long downloadModule(Long id, HttpServletResponse response) {

        ConfFunction confFunction = confFunctionMapper.findByPrimaryKey(id);
        if(confFunction==null){
            throw new HTestAutoException("模块不存在");
        }

        if(StringUtils.isEmpty(confFunction.getCodeDetail())){
            throw new HTestAutoException("模块代码为空");
        }
        byte[] contentBytes = confFunction.getCodeDetail().getBytes(StandardCharsets.UTF_8);
        InputStream in= new ByteArrayInputStream(contentBytes);
        ServletOutputStream out = null;
        try {
            out = response.getOutputStream();
            // 先设置响应头
            response.setContentType(MediaType.TEXT_PLAIN_VALUE);
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + confFunction.getFunctionName() + ".py" + "\"");
            // 写入数据到输出流
            IOUtils.copy(in, out);
            // 确保所有响应头设置生效
            response.flushBuffer();
        } catch (IOException e) {
            log.warn("CODE_DOWNLOAD_ERROR:{}", id, e);
            throw new HTestAutoException("下载失败");
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
                if (out != null) {
                    out.close();
                }
            } catch (IOException e) {
                log.error("Error closing streams", e);
            }
        }
        return id;

    }

    private static final String PYTHON_FILE_PATH = "/module/python_file";

    /** 创建python脚本文件，若已经存在，则不创建，文件名格式: {id}_{更新时间戳}.py */
    private void createPythonFile(String fileMark, String codeDetail){
        try{
            File dir = new File(PYTHON_FILE_PATH);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String filename = PYTHON_FILE_PATH + "/" + fileMark + ".py";
            File file = new File(filename);
            if (!file.exists()) {
                file.createNewFile();
                FileUtils.writeStringToFile(file, codeDetail, Charset.defaultCharset());
            }
        }catch (Exception e){
            log.error("创建python脚本文件失败: ", e);
            throw new HTestAutoException("创建python脚本文件失败"+e.getMessage());
        }

    }


    /** 根据函数方法名查询，预期只有一个 */
    public ConfFunction getByFunctionName(String functionName) {
        Condition<ConfFunction> condition = new Condition<>(ConfFunction.class);
        condition.and().andEqual(ConfFunction::getFunctionName, functionName);
        return confFunctionMapper.findOne(condition);
    }

    /** 根据ID删除，逻辑删除 */
    public void deleteById(Long id) {
        ConfFunction confFunction = new ConfFunction();
        confFunction.setId(id);
        confFunction.setStatus(StatusEnum.INVALID.getCode());
        confFunctionMapper.updateByPrimaryKey(confFunction);
    }

    public void updateFunc(ConfFunction func){
        func.setUpdatedBy(ParameterThreadLocal.getName());
        confFunctionMapper.updateByPrimaryKey(func);
    }

    public ConfFunction getFuncById(Long id){
        return confFunctionMapper.findByPrimaryKey(id);
    }




}
