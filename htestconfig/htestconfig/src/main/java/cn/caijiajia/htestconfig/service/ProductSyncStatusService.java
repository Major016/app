package cn.caijiajia.htestconfig.service;

import cn.caijiajia.htestconfig.common.vo.SyncStatusVo;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 产品同步状态管理服务
 * 
 * @author chenjincheng
 * @date 2028/08/27
 */
@Service
@Slf4j
public class ProductSyncStatusService {

    private final AtomicReference<SyncStatusVo> currentStatus = new AtomicReference<>();
    /**
     * 开始同步
     */
    public void startSync() {
        SyncStatusVo status = new SyncStatusVo();
        status.setStatus("RUNNING");
        status.setStartTime(LocalDateTime.now());
        status.setProcessedCount(0);
        status.setAddedCount(0);
        status.setUpdatedCount(0);
        status.setDeletedCount(0);
        status.setErrorMessage(null);
        status.setProgress(0);
        
        currentStatus.set(status);
        log.info("产品同步任务开始");
    }

    /**
     * 更新同步进度
     */
    public void updateProgress(int totalCount, int processedCount, int addedCount, int updatedCount, int deletedCount) {
        SyncStatusVo status = currentStatus.get();
        if (status != null && "RUNNING".equals(status.getStatus())) {
            status.setTotalCount(totalCount);
            status.setProcessedCount(processedCount);
            status.setAddedCount(addedCount);
            status.setUpdatedCount(updatedCount);
            status.setDeletedCount(deletedCount);
            status.setProgress(totalCount > 0 ? (processedCount * 100) / totalCount : 0);
            
            log.debug("同步进度更新：{}/{} ({}%)", processedCount, totalCount, status.getProgress());
        }
    }

    /**
     * 同步成功
     */
    public void syncSuccess(int totalCount, int addedCount, int updatedCount, int deletedCount) {
        SyncStatusVo status = currentStatus.get();
        if (status != null) {
            status.setStatus("SUCCESS");
            status.setEndTime(LocalDateTime.now());
            status.setTotalCount(totalCount);
            status.setProcessedCount(totalCount);
            status.setAddedCount(addedCount);
            status.setUpdatedCount(updatedCount);
            status.setDeletedCount(deletedCount);
            status.setProgress(100);
            status.setErrorMessage(null);
            
            log.info("产品同步任务成功完成：新增{}条，更新{}条，删除{}条", addedCount, updatedCount, deletedCount);
        }
    }

    /**
     * 同步失败
     */
    public void syncFailed(String errorMessage) {
        SyncStatusVo status = currentStatus.get();
        if (status != null) {
            status.setStatus("FAILED");
            status.setEndTime(LocalDateTime.now());
            status.setErrorMessage(errorMessage);
            
            log.error("产品同步任务失败：{}", errorMessage);
        }
    }

    /**
     * 获取当前同步状态
     */
    public SyncStatusVo getCurrentStatus() {
        return currentStatus.get();
    }

    /**
     * 重置同步状态
     */
    public void resetStatus() {
        SyncStatusVo status = new SyncStatusVo();
        status.setStatus("IDLE");
        currentStatus.set(status);
    }

    /**
     * 检查是否正在同步
     */
    public boolean isRunning() {
        SyncStatusVo status = currentStatus.get();
        return status != null && "RUNNING".equals(status.getStatus());
    }
}
