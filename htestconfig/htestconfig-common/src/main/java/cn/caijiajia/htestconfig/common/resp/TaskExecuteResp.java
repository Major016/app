package cn.caijiajia.htestconfig.common.resp;

import lombok.Data;

/**
 * 任务执行接口响应
 *
 * 对应 HTestAI `/htestai/api/v1/task/execution` 接口返回结构：
 * {
 *   "success": true,
 *   "message": "任务已提交异步执行",
 *   "task_id": "d22133b9-1afe-4cfc-9a7c-7e2ca83a2bb5",
 *   "data": {
 *     "id": 14,
 *     "title": "任务1111"
 *   }
 * }
 *
 * @author chenjincheng
 * @date 2025/12/01
 */
@Data
public class TaskExecuteResp {

    /**
     * 是否调用成功
     */
    private Boolean success;

    /**
     * 提示信息
     */
    private String message;

    /**
     * HTestAI 侧的任务 ID
     */
    private String task_id;

    /**
     * 业务数据
     */
    private TaskInfo data;

    @Data
    public static class TaskInfo {

        /**
         * 本系统任务 ID
         */
        private Long id;

        /**
         * 本系统任务标题
         */
        private String title;
    }
}


