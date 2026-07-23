package cn.caijiajia.htestconfig.common.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SyncStatusVo {
    /** 同步状态：RUNNING-运行中, SUCCESS-成功, FAILED-失败, IDLE-空闲 */
    private String status = "IDLE";
    /** 开始时间 */
    private LocalDateTime startTime;
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 总处理数量 */
    private int totalCount;
    /** 已处理数量 */
    private int processedCount;
    /** 新增数量 */
    private int addedCount;
    /** 更新数量 */
    private int updatedCount;
    /** 删除数量 */
    private int deletedCount;
    /** 错误信息 */
    private String errorMessage;
    /** 进度百分比 */
    private int progress;
}
