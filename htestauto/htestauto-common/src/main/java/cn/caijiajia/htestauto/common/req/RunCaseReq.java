package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/11
 */
@Data
public class RunCaseReq {

    private Long taskId;

    /** 最新执行记录表中的主键ID */
    private List<Long> runIds;

    /** 是否全部执行 */
    private Boolean all = Boolean.FALSE;

    /** 1-并行；2-串行 */
    private Integer runMode;

    /**选中的流程用例执行方式
     *1-重新执行;
     *2-从上次失败或未执行处开始
     * */
    private Integer flowCaseMode;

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
}
