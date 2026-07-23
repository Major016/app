package cn.caijiajia.htestengine.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/6/26 16:00
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestObjectVO {

    private String groupId;
    private String groupName;

    private List<Company> companyList;




}
