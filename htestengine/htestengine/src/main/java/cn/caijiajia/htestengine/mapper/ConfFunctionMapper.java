package cn.caijiajia.htestengine.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestengine.domain.ConfFunctionDO;
import org.apache.ibatis.annotations.Param;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
public interface ConfFunctionMapper extends BaseMapper<ConfFunctionDO> {

    ConfFunctionDO getByFunctionName(@Param("functionName") String functionName);

    ConfFunctionDO getByFunctionNameTypeDiff(@Param("id") Long id);

    ConfFunctionDO getByFunctionNameMoreDiff(@Param("functionName")String functionName, @Param("id") Long id, @Param("name") String name);

    ConfFunctionDO getByFunctionNameLessDiff(@Param("functionName")String functionName);
}
