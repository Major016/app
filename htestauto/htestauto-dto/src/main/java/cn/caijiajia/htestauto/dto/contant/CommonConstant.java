package cn.caijiajia.htestauto.dto.contant;

/**
 * @author chenxiao
 * @date 2024/4/12
 */
public class CommonConstant {

    private CommonConstant() {}

    /** 标记取当前参数，对应conf_variable中name和value */
    public static final String CURRENT_PARAM = "metaValue";

    /** key的格式 GeneKeyTypeEnum.prefix_{UUIDPrefix}_{name}_{时间} */
    public static final String GENE_KEY_FORMAT = "%s_%s_%s_%s";

    /** 步骤key的格式 step_{UUIDPrefix}_{name}_{type}_{时间} */
    //public static final String STEP_KEY_FORMAT = "step_%s_%s_%s_%s";

}
