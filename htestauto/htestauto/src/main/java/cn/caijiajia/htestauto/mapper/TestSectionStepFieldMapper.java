package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestauto.domain.TestSectionStepField;


import org.apache.ibatis.annotations.Param;


public interface TestSectionStepFieldMapper extends BaseMapper<TestSectionStepField> {

    int updateByExampleWithBLOBs(@Param("record") TestSectionStepField record);

    void updateFieldId(TestSectionStepField record);

}