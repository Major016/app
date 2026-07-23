package cn.caijiajia.htestconfig.job;

import cn.caijiajia.htestconfig.service.ChatGenerateRuleService;
import cn.caijiajia.htestconfig.service.KnowledgeBaseProductService;
import cn.caijiajia.htestconfig.service.ProductSyncStatusService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.collect.ImmutableList;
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
public class ExtractRuleSyncJob extends JobExecutor {

    @Resource
    private ChatGenerateRuleService chatGenerateRuleService;

    // can not be canceled
    @Override
    public JobResult execute(String externalData) {
        log.info("开始执行处理模型产出解析，参数：{}", externalData);

        try {
            // 检查是否已有同步任务在运行
            // chatGenerateRuleService.extractRulesToJson(ImmutableList.of("rule"), null);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, "开始执行处理模型产出解析任务");

        } catch (Exception e) {
            log.error("执行处理模型产出解析任务失败", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "执行处理模型产出解析任务执行失败：" + e.getMessage());
        }
    }
}
