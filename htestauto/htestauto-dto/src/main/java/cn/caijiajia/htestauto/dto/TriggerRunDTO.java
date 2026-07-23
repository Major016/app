package cn.caijiajia.htestauto.dto;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/11
 */
@Data
public class TriggerRunDTO {

    private Long taskId;

    private Long caseId;

    private Integer entityType;

    /** 用例类型
     * 1-单用例；2-流程用例；3-子用例
     * */
    private Integer caseType;

    /**选中的流程用例执行方式
     *1-重新执行;
     *2-从上次失败或未执行处开始
     * */
    private Integer flowCaseMode;

    private Long runLogId;

    private String env;

    private List<TriggerRunDTO> subCaseList;


    /**
     * 远程地址
     */
    private String remoteHost;

    /**
     * 远程端口
     */
    private String remotePort;

    /**
     * 浏览器模式：PRIVATE-独占, REUSE-复用
     */
    private String browserMode;

    /**
     * 需要自动生成用例的ID
     */
    private Long generateId;

    /**
     * 覆盖率不达标后继续生成用例最大次数
     */
    private Integer agentLoopMaxNum;
}
