package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/11
 */
@Data
public class DebugCaseReq {

    private Long taskId;

    /** 流程用例或者单用例用例ID */
    private Long caseId;

    /** 流程子用例ID */
    private Long subCaseId;

    /** 是否全部执行 */
    private Boolean all = Boolean.FALSE;

    /** 1-并行；2-串行 */
    private Integer runMode = 1;

    /**选中的流程用例执行方式
     *1-重新执行;
     *2-从上次失败或未执行处开始
     * */
    private Integer flowCaseMode = 1;

    /**
     * 远程地址
     */
    private String remoteHost;

    /**
     * 远程端口
     */
    private String remotePort;

    /**
     * 是否新开窗口
     */
    //private Boolean newBrowser = Boolean.FALSE;

    /** 浏览器模式：PRIVATE-独占, REUSE-复用 */
    private String browserMode;

    /**
     * 需要自动生成用例的ID
     */
    private Long generateId;

    /**
     * 覆盖率不达标后继续生成用例最大次数
     */
    private Integer agentLoopMaxNum = 5;
}
