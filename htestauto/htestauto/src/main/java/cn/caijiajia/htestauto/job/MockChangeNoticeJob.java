package cn.caijiajia.htestauto.job;

import cn.caijiajia.htestauto.service.mock.MockChangeNoticeService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Author hanmei
 * @Description mock变更通知事件(策略配置、应答参数)
 * @Date 2025/6/26 14:10
 **/

@JobInfo
@Slf4j
public class MockChangeNoticeJob extends JobExecutor {

    @Autowired
    private MockChangeNoticeService mockChangeNoticeService;
    @Override
    public JobResult execute(String externalData) {
        log.info("开始检测mock变更动作");
        try{
            mockChangeNoticeService.sceneChangeNotice();

        }catch (Exception e){

            log.error("MockChangeNoticeJob execute error", e);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}
