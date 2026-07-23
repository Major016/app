package cn.caijiajia.htestconfig.job;

import cn.caijiajia.htestconfig.service.KnowledgeBaseProductService;
import cn.caijiajia.htestconfig.service.ProductSyncStatusService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.concurrent.CompletableFuture;

/**
 * 产品同步定时任务
 * <p>
 * 需要配置此job在 摩卡系统->我的应用->配置Job->添加
 * <p>
 * 本地IDE暂不支持调度，需要部署到 dev/sit 来测试验证
 * <p>
 * 注意配置的job名称为 productSyncJob (即spring bean 默认的name)
 * <p>
 * 两个execute方法，按需实现一个
 *
 * @author chenjincheng
 * @date 2028/08/27
 */
@JobInfo
@Slf4j
public class ProductSyncJob extends JobExecutor {

    @Resource
    private KnowledgeBaseProductService knowledgeBaseProductService;

    @Resource
    private ProductSyncStatusService productSyncStatusService;

    // can not be canceled
    @Override
    public JobResult execute(String externalData) {
        log.info("开始执行产品同步任务，参数：{}", externalData);

        try {
            // 检查是否已有同步任务在运行
            if (productSyncStatusService.isRunning()) {
                log.warn("已有同步任务在运行中，跳过本次同步");
                return new JobResult(JobCodeMessages.SUCCESS_CODE, "已有同步任务在运行中，跳过本次同步");
            }

            // 执行异步同步
            CompletableFuture<String> future = knowledgeBaseProductService.asyncProduct();

            // 等待同步完成（可选，根据业务需求决定是否等待）
            // String result = future.get(); // 如果需要等待结果，可以取消注释

            log.info("产品同步任务已启动");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, "产品同步任务已启动");

        } catch (Exception e) {
            log.error("产品同步任务执行失败", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "产品同步任务执行失败：" + e.getMessage());
        }
    }
}
