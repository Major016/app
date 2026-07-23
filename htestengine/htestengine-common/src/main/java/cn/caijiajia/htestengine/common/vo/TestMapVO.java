package cn.caijiajia.htestengine.common.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/7/12 16:42
 **/
@Data
public class TestMapVO {

    private Integer test;
    private List<SubCompany> subCompanyList;
    private Map<String,String> map1;
    private Map<String,BusiInfo> map2;
    private Integer test3;
}
