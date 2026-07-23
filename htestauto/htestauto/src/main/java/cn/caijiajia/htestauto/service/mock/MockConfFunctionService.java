package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.mock.AddMockFunctionReq;
import cn.caijiajia.htestauto.common.req.mock.QueryMockFunctionReq;
import cn.caijiajia.htestauto.common.resp.mock.MockConfFunctionVO;
import cn.caijiajia.htestauto.common.vo.FuncParseResult;
import cn.caijiajia.htestauto.common.vo.FunctionArrayDataVO;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.domain.ConfVariable;
import cn.caijiajia.htestauto.domain.MockConfFunction;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.MockConfFunctionMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.htestauto.utils.FunctionInfoParserUtils;
import cn.caijiajia.htestauto.utils.JavaBeanUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.alibaba.fastjson.serializer.SerializerFeature.WriteMapNullValue;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/26 16:30
 **/

@Service
@Slf4j
public class MockConfFunctionService {

    @Resource
    private MockConfFunctionMapper  mockConfFunctionMapper;

    @Resource
    private Configs configs;
    public MockConfFunction getById(Long id) {
        return mockConfFunctionMapper.findByPrimaryKey(id);
    }

    public List<MockConfFunctionVO> queryList(QueryMockFunctionReq req) {

        Condition<MockConfFunction> condition = new Condition<>(MockConfFunction.class);
        if(StringUtils.isNotEmpty(req.getName())){
            condition.and().andLike(MockConfFunction::getName, "%" + req.getName() + "%");
        }

        if(StringUtils.isNotEmpty(req.getFunctionName())){
            condition.and().andLike(MockConfFunction::getFunctionName, "%" + req.getFunctionName() + "%");
        }

        Hints<MockConfFunction> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);

        List<MockConfFunction> mockFuncList = mockConfFunctionMapper.findAllByConditionHints(condition, hints);


        if(CollectionUtils.isEmpty(mockFuncList)){
            return Collections.emptyList();
        }

        List<MockConfFunctionVO> mockConfFunctionVOS =
                JavaBeanUtils.copyBeans(mockFuncList, MockConfFunctionVO.class, itemVO -> {
                    itemVO.setFunc(itemVO.getTitle());
                    if(StringUtils.isNotEmpty(itemVO.getParamList())){
                        LinkedHashMap<String,Object> paramMap = JSON.parseObject(itemVO.getParamList(), LinkedHashMap.class);
                        itemVO.setParamMap(paramMap);
                    }
                });


        return mockConfFunctionVOS;

    }

    public Long addMockFunc(AddMockFunctionReq req) {

        if(req == null){
            return null;
        }

        MockConfFunction findOneMockFunc = this.getMockFunctionByName(req.getFunctionName(),null);
        // 新增函数，判断名称是否重复
        if(req.getId()== null && findOneMockFunc != null  ){
            throw new HTestAutoException("mock-新增函数:存在同名函数，请修改函数名!");
        }

        MockConfFunction mockConfFunction = new MockConfFunction();
        BeanUtils.copyProperties(req, mockConfFunction);
        mockConfFunction.setCreatedBy(ParameterThreadLocal.getName());
        mockConfFunction.setUpdatedBy(ParameterThreadLocal.getName());

        //解析函数
        //解析函数名，参数个数、参数列表、导入模块、逻辑代码、功能描述
        FuncParseResult funcParseResult = parseFunction(req.getCodeDetail(), "JavaScript");

        if(funcParseResult==null){
            throw new HTestAutoException("函数逻辑解析出错");
        }
        List<FunctionArrayDataVO> funcList = funcParseResult.getFuncList();
        if(CollectionUtils.isEmpty(funcList)){
            throw new HTestAutoException("函数不能为空");
        }
        FunctionArrayDataVO parseFunc = funcList.get(0);
        mockConfFunction.setParamNum(parseFunc.getParamNum());
        mockConfFunction.setParamList(JSON.toJSONString(parseFunc.getParamMap(),WriteMapNullValue));
        mockConfFunction.setTitle(parseFunc.getFunc());
        //解析的parseFunc.getFuncName()即为函数名=functionName

        mockConfFunctionMapper.save(mockConfFunction);

        return mockConfFunction.getId();
    }

    public Long updateMockFunc(AddMockFunctionReq req) {

        if(req == null|| req.getId()==null){
            throw new HTestAutoException("更新函数，函数Id不能为空");
        }

        MockConfFunction mockConfFunction =  this.getById(req.getId());
        if(mockConfFunction == null){
            throw new HTestAutoException("更新的函数不存在!");
        }

        if(req.getFunctionName()!=null){
            MockConfFunction findOneMockFunc = this.getMockFunctionByName(req.getFunctionName(),req.getId());
            if(findOneMockFunc != null){
                throw new HTestAutoException("mock-更新函数:存在同名函数，请修改函数名!");
            }
        }
        //如果逻辑代码有更新，则重新解析代码
        if(req.getCodeDetail()!=null){
            FuncParseResult funcParseResult = parseFunction(req.getCodeDetail(), "JavaScript");
            if(funcParseResult==null){
                throw new HTestAutoException("函数逻辑解析出错");
            }
            List<FunctionArrayDataVO> funcList = funcParseResult.getFuncList();
            if(CollectionUtils.isEmpty(funcList)){
                throw new HTestAutoException("函数不能为空");
            }
            FunctionArrayDataVO parseFunc = funcList.get(0);
            mockConfFunction.setParamNum(parseFunc.getParamNum());
            mockConfFunction.setParamList(JSON.toJSONString(parseFunc.getParamMap(),WriteMapNullValue));
            mockConfFunction.setTitle(parseFunc.getFunc());
        }

        BeanUtils.copyProperties(req, mockConfFunction);
        mockConfFunction.setId(req.getId());
        mockConfFunction.setUpdatedBy(ParameterThreadLocal.getName());
        mockConfFunctionMapper.updateByPrimaryKey(mockConfFunction);
        return req.getId();
    }


    public FuncParseResult parseFunction(String funcScript, String codeType) {
        return FunctionInfoParserUtils.parseFuncResult(funcScript,codeType);
    }

    public Map<String,String> getMockVariableMap(){
        Map<String, String> mockConfVariableConfig = configs.getMockConfVariableConfig1();
        return mockConfVariableConfig;
    }
    public List<ConfVariable> getMockVariableList(){
        List<ConfVariable> mockConfVariableConfig = configs.getMockConfVariableConfig();
        return mockConfVariableConfig;
    }

    public MockConfFunction getMockFunctionByName(String name,Long  id) {
        Condition<MockConfFunction> condition = new Condition<>(MockConfFunction.class);
        condition.and().andEqual(MockConfFunction::getFunctionName, name);
        if(id != null){
            condition.and().andNotEqual(MockConfFunction::getId,id);
        }
        return mockConfFunctionMapper.findOne(condition);
    }
}
