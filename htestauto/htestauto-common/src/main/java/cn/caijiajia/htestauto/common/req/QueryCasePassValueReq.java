package cn.caijiajia.htestauto.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/27
 */
@Data
@ApiModel("查询用例传值")
public class QueryCasePassValueReq extends PageBaseQuery {

    /** 名称 */
    @ApiModelProperty("名称")
    private String name;

    /** 用例ID。查询该用例的传值；若当前为子用例，还需查询编号小于该用例的传值 */
    @ApiModelProperty("用例ID")
    private Long caseId;

    /** 环境，默认查询SIT */
    @ApiModelProperty("环境")
    private String env = "SIT";

    /** 类型，1-传值，2-检查点 */
    @ApiModelProperty("类型列表，1-传值；2-检查点")
    private List<Integer> typeList;

    /** 步骤ID */
    private Long StepId;

}
