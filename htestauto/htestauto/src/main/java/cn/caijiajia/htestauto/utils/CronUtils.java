package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.exception.HTestAutoException;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.scheduling.support.SimpleTriggerContext;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * @author chenxiao
 * @date 2024/3/7
 */
public class CronUtils {

    private CronUtils() {}

    /** cron表达式是否合规 */
    public static boolean isValidExpression(String cronExpress) {
        return CronExpression.isValidExpression(cronExpress);
    }

    /** 获取下次执行时间
     * @return 下次执行时间，单位 ms
     * */
    public static Long getNextRunTime(String cronExpress) {
        if (!isValidExpression(cronExpress)) {
            throw new HTestAutoException("cron表达式错误: " + cronExpress);
        }
        Date date = new CronTrigger(cronExpress).nextExecutionTime(new SimpleTriggerContext());
        assert date != null;
        return date.getTime();
    }

    /** 获取未来10次执行时间 */
    public static List<Long> getNextRunTimes(String cronExpress) {
        if (!isValidExpression(cronExpress)) {
            throw new HTestAutoException("cron表达式错误: " + cronExpress);
        }
        List<Long> result = new ArrayList<>(16);
        Date now = new Date();
        for (int i = 0; i < 10; i++) {
            Date date = new CronTrigger(cronExpress).nextExecutionTime(new SimpleTriggerContext(now, now, now));
            assert date != null;
            result.add(date.getTime());
            now = date;
        }
        return result;
    }

}
