package cn.caijiajia.htestauto.dto.enums;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/28 14:40
 **/
@Getter
public enum HtestOneCaseTypeEnum {
    AUTOMATED("automated", ":API自动化",CaseTypeEnum.FLOW,EntityTypeEnum.API),
    AUTOMATED_APP("automated_app", "APP自动化",CaseTypeEnum.FLOW,EntityTypeEnum.APP),
    AUTOMATED_WEB("automated_web", "WEB自动化",CaseTypeEnum.FLOW,EntityTypeEnum.WEB),
    //AUTOMATED_DB("automated_db", "DB自动化",CaseTypeEnum.FLOW,EntityTypeEnum.DB),
    AUTOMATED_JOB("automated_job", "JOB自动化",CaseTypeEnum.FLOW,EntityTypeEnum.JOB),
    AUTOMATED_DATA("automated_data", "DATA自动化",CaseTypeEnum.FLOW,EntityTypeEnum.DATA),
    AUTOMATED_SINGLE("automated_single", "API自动化（单用例）",CaseTypeEnum.SINGLE,EntityTypeEnum.API),
    AUTOMATED_SINGLE_WEB("automated_single_web", "WEB自动化（单用例）",CaseTypeEnum.SINGLE,EntityTypeEnum.WEB),
    //AUTOMATED_SINGLE_DB("automated_single_db", "DB自动化（单用例）",CaseTypeEnum.SINGLE,EntityTypeEnum.DB)
    AUTOMATED_SINGLE_JOB("automated_single_job", "JOB自动化（单用例）",CaseTypeEnum.SINGLE,EntityTypeEnum.JOB),
    AUTOMATED_SINGLE_DATA("automated_single_data", "DATA自动化（单用例）",CaseTypeEnum.SINGLE,EntityTypeEnum.DATA)
    ;
    private String code;
    private String name;
    private CaseTypeEnum caseTypeEnum;
    private EntityTypeEnum entityTypeEnum;

    HtestOneCaseTypeEnum(String code, String name, CaseTypeEnum caseTypeEnum, EntityTypeEnum entityTypeEnum) {
        this.code = code;
        this.name = name;
        this.caseTypeEnum = caseTypeEnum;
        this.entityTypeEnum = entityTypeEnum;
    }

    /**
     * 根据用例类型和实体类型获取枚举
     * @param type
     * @param entityType
     * @return
     */
    public static HtestOneCaseTypeEnum getCaseTypeEnum(Integer type,Integer entityType) {

        if (type == null) {
            return AUTOMATED;
        }
        //旧的逻辑：api流程用例没有保存entityType的值，这里默认设置为1-Api
        Integer finalEntityType = entityType==null?1:entityType;

        return Stream.of(HtestOneCaseTypeEnum.values())
                .filter(e -> e.caseTypeEnum.getCode().equals(type))
                .filter(e -> e.entityTypeEnum.getCode().equals(finalEntityType))
                .findFirst()
                .orElse(AUTOMATED);
    }

    public static HtestOneCaseTypeEnum getTestOneEnumByCode(String code) {

        if (code==null) {
            return null;
        }

        return Stream.of(HtestOneCaseTypeEnum.values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElse(null);
    }
}
