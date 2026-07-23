package cn.caijiajia.htestengine.common.vo;

import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/6/26 16:02
 **/
@Data
public class Company {

    private long companyId;
    private String companyName;
    private String companyAddress;
    private List<String> array0;
    private List<SubCompany> subCompanyList;
    private BusiInfo busiInfo;
}
