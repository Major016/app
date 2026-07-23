package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.web.AddConfKeywordReq;
import cn.caijiajia.htestauto.common.req.web.EditConfFieldReq;
import cn.caijiajia.htestauto.common.req.web.QueryConfKeywordReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.web.ConfFieldVO;
import cn.caijiajia.htestauto.domain.ConfField;
import cn.caijiajia.htestauto.domain.ConfKeyword;
import cn.caijiajia.htestauto.domain.TestSectionStep;
import cn.caijiajia.htestauto.dto.enums.ConfFieldSourceEnum;
import cn.caijiajia.htestauto.dto.enums.StepTypeEnum;
import cn.caijiajia.htestauto.common.vo.web.ConfKeywordFieldVO;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.ConfKeywordMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.htestauto.utils.JavaBeanUtils;
import cn.caijiajia.htestauto.utils.PageUtils;
import cn.caijiajia.htestauto.utils.SqlParseUtils;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 16:19
 **/
@Service
@Slf4j
public class ConfKeywordService {

    @Resource
    private ConfKeywordMapper confKeywordMapper;

    @Resource
    private ConfFieldService confFieldService;

    @Resource
    private StepFieldService stepFieldService;

    @Resource
    private TestSectionStepService sectionStepService;

    @Resource
    private InnerSsoCacheService innerSsoCacheService;

    public PageInfo<ConfKeywordFieldVO> queryList(QueryConfKeywordReq req) {

        PageUtils.startPage(req.getPageNum(), req.getPageSize());

        Condition<ConfKeyword> condition =new Condition<>(ConfKeyword.class);

        if(StringUtils.isNotEmpty(req.getName())){
            condition.and().andLike(ConfKeyword::getName,"%" + req.getName() + "%");
        }
        if(StringUtils.isNotEmpty(req.getFunctionName())){
            condition.and().andLike(ConfKeyword::getFunctionName,"%" + req.getFunctionName() + "%");
        }
        if(CollectionUtils.isNotEmpty(req.getTypeList())){
            condition.and().andIn(ConfKeyword::getType,req.getTypeList());
        }
        if(CollectionUtils.isNotEmpty(req.getStatusList())){
            condition.and().andIn(ConfKeyword::getStatus,req.getStatusList());
        }
        if(CollectionUtils.isNotEmpty(req.getEngineList())){
            condition.and().andIn(ConfKeyword::getEngine,req.getEngineList());
        }
        /*if(StringUtils.isNotEmpty(req.getUpdatedBy())){
            condition.and().andEqual(ConfKeyword::getUpdatedBy,req.getUpdatedBy());
        }*/
        if(StringUtils.isNotEmpty(req.getOwner())){
            condition.and().andEqual(ConfKeyword::getOwner,req.getOwner());
        }
        if(StringUtils.isNotEmpty(req.getOrg())){
            condition.and().andLike(ConfKeyword::getOrg,"%" + req.getOrg() + "%");
        }

        Hints<ConfKeyword> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);

        List<ConfKeyword> confKeywords = confKeywordMapper.findAllByConditionHints(condition, hints);

        return PageUtils.convertPageResp(confKeywords,ConfKeywordFieldVO.class,(confKeyword, confKeywordFieldVO)->{

            if(StringUtils.equals(confKeyword.getOwner(),ParameterThreadLocal.getName())){
                //用户是当前关键字负责人，可编辑
                confKeywordFieldVO.setEditable(1);
            }
            //查询conf_field
            List<ConfField> confFieldParams = confFieldService.getConfFieldParam(ConfFieldSourceEnum.KEYWORD.getSource(), confKeyword.getId());
            if(CollectionUtils.isNotEmpty(confFieldParams)){
                List<ConfFieldVO> confFieldVOS = JavaBeanUtils.copyBeans(confFieldParams, ConfFieldVO.class,confFieldVO->{
                    //参数说明：为null时，默认为“”,配合前端组件展示
                    confFieldVO.setDescription(confFieldVO.getDescription()==null?"":confFieldVO.getDescription());
                });
                confKeywordFieldVO.setConfFieldList(confFieldVOS);
            }

        });

    }

    public List<ConfKeywordFieldVO> queryListAll(QueryConfKeywordReq req) {
        Condition<ConfKeyword> condition =new Condition<>(ConfKeyword.class);
        if (StringUtils.isNotEmpty(req.getExecEngine())) {
            condition.and().andEqual(ConfKeyword::getEngine, req.getExecEngine());
        }
        if (CollectionUtils.isNotEmpty(req.getTypeList())) {
            condition.and().andIn(ConfKeyword::getType, req.getTypeList());
        }
        if (CollectionUtils.isNotEmpty(req.getStatusList())) {
            condition.and().andIn(ConfKeyword::getStatus, req.getStatusList());
        }
        Hints<ConfKeyword> hints = new Hints<>();
        hints.addSort("name", Direction.ASC);
        List<ConfKeyword> confKeywords = confKeywordMapper.findAllByConditionHints(condition, hints);

        return JavaBeanUtils.copyBeans(confKeywords,ConfKeywordFieldVO.class,(confKeyword, confKeywordFieldVO)->{
            if(StringUtils.equals(confKeyword.getOwner(),ParameterThreadLocal.getName())){
                //用户是当前关键字负责人，可编辑
                confKeywordFieldVO.setEditable(1);
            }
            //查询conf_field
            List<ConfField> confFieldParams = confFieldService.getConfFieldParam(ConfFieldSourceEnum.KEYWORD.getSource(), confKeyword.getId());
            if(CollectionUtils.isNotEmpty(confFieldParams)){
                List<ConfFieldVO> confFieldVOS = JavaBeanUtils.copyBeans(confFieldParams, ConfFieldVO.class,(confFieldVO) -> {
                    //before: 默认参数化-参数名  now: 默认值非空，默认参数化否-默认值 、默认值为空的，步骤初始化为【参数化=是】，value=参数名
                    //confFieldVO.setValue(confFieldVO.getName());
                    //confFieldVO.setValue(confFieldVO.getValue());
                    if(confFieldVO.getValue()!=null){
                        confFieldVO.setParameterized(0);
                        confFieldVO.setValue(confFieldVO.getValue());
                    }else {
                        confFieldVO.setParameterized(1);
                        confFieldVO.setValue(confFieldVO.getName());
                    }
                });
                confKeywordFieldVO.setConfFieldList(confFieldVOS);
            }
        }) ;
    }

    public ConfKeywordFieldVO getContentById(Long id) {

        ConfKeyword confKeyword = confKeywordMapper.findByPrimaryKey(id);
        ConfKeywordFieldVO confKeywordFieldVO = new ConfKeywordFieldVO();
        BeanUtils.copyProperties(confKeyword,confKeywordFieldVO);
        if(StringUtils.equals(confKeyword.getOwner(),ParameterThreadLocal.getName())){
            //用户是当前关键字负责人，可编辑
            confKeywordFieldVO.setEditable(1);
        }
        List<ConfField> confFieldParams = confFieldService.getConfFieldParam(ConfFieldSourceEnum.KEYWORD.getSource(), id);
        if(CollectionUtils.isNotEmpty(confFieldParams)){
            List<ConfFieldVO> confFieldVOS = JavaBeanUtils.copyBeans(confFieldParams, ConfFieldVO.class,confFieldVO->{
                //参数说明：为null时，默认为“”,配合前端组件展示
                confFieldVO.setDescription(confFieldVO.getDescription()==null?"":confFieldVO.getDescription());
            });
            confKeywordFieldVO.setConfFieldList(confFieldVOS);
        }
        return confKeywordFieldVO;
    }

    public ConfKeyword getConfKeyword(Long id){
        return confKeywordMapper.findByPrimaryKey(id);
    }

    public Long add(AddConfKeywordReq req) {

        //同引擎、同语言的关键字名称不能重复
        if(StringUtils.isEmpty(req.getEngine())){
            throw new HTestAutoException("引擎不能为空");
        }

        String scriptType = StringUtils.isEmpty(req.getScriptType()) ? "python" : req.getScriptType();

        ConfKeyword confKeyword1 = this.getByNameEngineScript(req.getName(),req.getEngine(),scriptType);
        if(confKeyword1 != null){
            throw new HTestAutoException("存在同名方法，请修改方法名!");
        }
        ConfKeyword confKeyword = new ConfKeyword();
        BeanUtils.copyProperties(req, confKeyword);
        confKeyword.setCreatedBy(ParameterThreadLocal.getName());
        confKeyword.setUpdatedBy(ParameterThreadLocal.getName());
        confKeyword.setOwner(ParameterThreadLocal.getName());
        if(StringUtils.isNotEmpty(confKeyword.getOwner())){
            confKeyword.setOrg(innerSsoCacheService.getOrgByCommonName(confKeyword.getOwner()));
        }
        confKeywordMapper.save(confKeyword);
        //todo 解析脚本参数，存在conf_field表
        if(StringUtils.isNotEmpty(req.getCodeDetail())){
            List<String> fieldSet = SqlParseUtils.parseExecuteParamV2(req.getCodeDetail());
            if(CollectionUtils.isNotEmpty(fieldSet)){
                fieldSet.stream().forEach(field -> {
                    ConfField confField = new ConfField();
                    confField.setSource(ConfFieldSourceEnum.KEYWORD.getSource());
                    confField.setSourceId(confKeyword.getId());
                    confField.setName(field);
                    confFieldService.saveConfField(confField);
                });
            }
        }

        return confKeyword.getId();
    }

    public ConfKeyword getByNameEngineScript(String name,String engine,String scriptType){
        Condition<ConfKeyword> condition =new Condition<>(ConfKeyword.class);
        condition.and().andEqual(ConfKeyword::getName,name);
        if(StringUtils.isNotEmpty(engine)){
            condition.and().andEqual(ConfKeyword::getEngine,engine);
        }
        if(StringUtils.isNotEmpty(scriptType)){
            condition.and().andEqual(ConfKeyword::getScriptType,scriptType);
        }
        return confKeywordMapper.findOne(condition);
    }

    /**
     * 1、如果oldConfFields为空，则直接新增conf_field 、step_field 更新 conf_keyWord -->return
     * 2、如果oldConfFields不为空，则判断是否有删除、新增
     *   2.1 如果新旧相等，则仅conf_keyWord -->return
     *   2.2 如果新旧不相等
     *       a.add不包含old的field，则说明存在删除的field：先判断关键字是否被使用，如果被使用，则不能删除-->return
     *                                                                  否则直接删除多余field，新增新field conf_keyWord
     *       b.add包含old的field，则说明只存在新增的field：则直接新增conf_field step_field 更新 conf_keyWord  -->return
     *
     * @param id
     * @param req
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<String> update(Long id, AddConfKeywordReq req) {

        if(id == null){
            return CommonRespUtils.error(10001,"id不能为空");
        }

        ConfKeyword oldConfKeyword = this.getConfKeyword(id);
        List<ConfField> oldConfFields= confFieldService.getConfFieldParam(ConfFieldSourceEnum.KEYWORD.getSource(), id);

        //1、如果，新旧都为空，或者都一样 则直接更新conf_keyword
        //当只更新其他字段时，codeDetail=null，则直接更新conf_keyword,当更新codeDetail时，codeDetail!=null, =""或者"code"
        if(req.getCodeDetail()==null||Objects.equals(oldConfKeyword.getCodeDetail(),req.getCodeDetail())){
            this.updateConfKeyword(id,req);
            return CommonRespUtils.success();
        }

        //2、如果oldConfKeyword为空，新的codeDetail不为空则新增
        if(StringUtils.isEmpty(oldConfKeyword.getCodeDetail())&&StringUtils.isNotEmpty(req.getCodeDetail())){
            List<String> addfieldSet = SqlParseUtils.parseExecuteParamV2(req.getCodeDetail());
            if(CollectionUtils.isNotEmpty(addfieldSet)){
                //新增conf_field 和 step_field
                addfieldSet.stream().forEach(field -> {
                    this.saveConfFieldAndStepField(id,field);
                });
                this.updateConfKeyword(id,req);
                return CommonRespUtils.success("更新成功");
            }
        }
        //3、如果oldConfFields不为空，则判断是否有删除、新增
        List<String> oldfieldList = oldConfFields.stream().map(ConfField::getName).collect(Collectors.toList());
        List<String> addfieldSet = SqlParseUtils.parseExecuteParamV2(req.getCodeDetail());
        //3.1 如果新旧相等，则不更新confField，直接保存
        if(CollectionUtils.isEqualCollection(addfieldSet,oldfieldList)){
            this.updateConfKeyword(id,req);
            return CommonRespUtils.success("更新成功");
        }
        //3.2 如果新旧不相等
        //[a] add不包含旧的field，则说明存在删除的field
        /*if(!addfieldSet.containsAll(oldfieldList)){
            //查看删除的field是否被步骤使用==查看步骤引用的参数表step表的keyword_id是否引用这个关键字
            if(sectionStepService.checkKeywordIsUse(StepTypeEnum.KEYWORD.getType(),id)){
                throw new HTestAutoException("当前关键字已被模板使用，不可删除原参数：XX");
            }
        }*/
        //2.3 add包含旧的field，且只存在新增的field 或者 add不包含旧的field,存在删除的field
        List<String> needAddField=new ArrayList<>();
        for (String field:addfieldSet) {
            if(oldfieldList.contains(field)){
                oldfieldList.remove(field);
                continue;
            }
            //新增field集合
            needAddField.add(field);
        }
        if(CollectionUtils.isNotEmpty(oldfieldList)){

            if(sectionStepService.checkKeywordIsUse(StepTypeEnum.KEYWORD.getType(),id)){
                String form="当前关键字已被模板使用，不可删除原参数：%s";
                throw new HTestAutoException(String.format(form,oldfieldList));
            }
            //删除field
            oldfieldList.stream().forEach(field -> {
                confFieldService.deleteBySourceAndName(ConfFieldSourceEnum.KEYWORD.getSource(),id,field);
            });
        }
        //新增conf_field 和 step_field
        if(CollectionUtils.isNotEmpty(needAddField)){
            needAddField.stream().forEach(field -> {
                this.saveConfFieldAndStepField(id,field);
            });
        }
        this.updateConfKeyword(id,req);
        return CommonRespUtils.success();
    }

    /** 更新关键字-参数列表的默认值和参数说明 */
    public void update(EditConfFieldReq req) {
        ConfField confField = new ConfField();
        confField.setId(req.getId());
        if(req.getValue()!=null){
            confField.setValue(req.getValue());
        }
        if(req.getDescription()!=null){
            confField.setDescription(req.getDescription());
        }
        confFieldService.update(confField);
    }



    public void updateConfKeyword(Long id,AddConfKeywordReq req) {
        ConfKeyword originKeyword = this.getConfKeyword(id);

        ConfKeyword confKeyword = new ConfKeyword();
        BeanUtils.copyProperties(req, confKeyword);
        confKeyword.setId(id);
        confKeyword.setUpdatedBy(ParameterThreadLocal.getName());
        //负责人有修改，同步修改负责组
        if (!StringUtils.equals(originKeyword.getOwner(), confKeyword.getOwner())) {
            confKeyword.setOrg(innerSsoCacheService.getOrgByCommonName(confKeyword.getOwner()));
        }
        confKeywordMapper.updateByPrimaryKey(confKeyword);
    }

    public void saveConfFieldAndStepField(Long id, String field) {
        //否则遍历找出新增和删除的field列表
        List<TestSectionStep> allStepUseKeyWord = sectionStepService.getAllStepUseKeyWord(StepTypeEnum.KEYWORD.getType(), id);
        ConfField confField = new ConfField();
        confField.setSource(ConfFieldSourceEnum.KEYWORD.getSource());
        confField.setSourceId(id);
        confField.setName(field);
        confFieldService.saveConfField(confField);
        if(CollectionUtils.isNotEmpty(allStepUseKeyWord)){
            allStepUseKeyWord.stream().forEach(step -> {
                stepFieldService.save(step.getId(), confField);
            });
        }
    }
    public void deleteById(Long id) {

        //todo 查询关键字解析的字段被步骤引用则不删除
        if(sectionStepService.checkKeywordIsUse(StepTypeEnum.KEYWORD.getType(),id)){
            throw new HTestAutoException("关键字被引用，不可删除");
        }
        ConfKeyword confKeyword = new ConfKeyword();
        confKeyword.setId(id);
        //confKeywordMapper.updateByPrimaryKey(confKeyword);
        confKeywordMapper.deleteByPrimaryKey(id);
    }



}
