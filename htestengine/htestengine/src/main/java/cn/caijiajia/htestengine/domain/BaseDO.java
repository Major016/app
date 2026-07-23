package cn.caijiajia.htestengine.domain;

import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
public class BaseDO<P> {

    private P id;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    public P getId() {
        return id;
    }

    public void setId(P id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
