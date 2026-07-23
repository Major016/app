package cn.caijiajia.htestconfig.common.vo;


import lombok.Data;


@Data
public class BatchTaskConfigVo {

    /**
     * 最大执行任务数
     */
    private Integer maxTaskNum;


    /**
     * 单个任务最大执行时间/秒
     */
    private Integer singleTaskMaxRunTime;

}
