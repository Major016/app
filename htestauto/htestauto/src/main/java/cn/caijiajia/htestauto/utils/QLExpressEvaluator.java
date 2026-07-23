package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.operator.ContainsOperator;
import cn.caijiajia.htestauto.operator.InsOperator;
import cn.caijiajia.htestauto.operator.WithsOperator;
import com.ql.util.express.DefaultContext;
import com.ql.util.express.ExpressRunner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * QLExpress表达式求值器
 * 用于执行预处理后的表达式
 */
@Slf4j
public class QLExpressEvaluator {

    private static final ExpressRunner runner = new ExpressRunner();

    static {
        // 注册自定义操作符
        try {
            runner.addOperator("contain", new ContainsOperator("contain"));
            runner.addOperator("not_contain", new ContainsOperator("not_contain"));
            runner.addOperator("startsWith", new WithsOperator("startsWith"));
            runner.addOperator("not_startsWith", new WithsOperator("not_startsWith"));
            runner.addOperator("endsWith", new WithsOperator("endsWith"));
            runner.addOperator("not_endsWith", new WithsOperator("not_endsWith"));
            runner.addOperator("ins", new InsOperator("ins"));
            runner.addOperator("not_ins", new InsOperator("not_ins"));
        } catch (Exception e) {
            log.error("[htestmock] 操作符注册失败: error={}", e.getMessage());
        }
    }

    /**
     * 执行表达式求值
     *
     * @param expr 预处理后的表达式
     * @return 表达式求值结果
     * @throws Exception 表达式执行异常
     */
    public static boolean evaluate(String expr) throws Exception {
        if (StringUtils.isBlank(expr)) {
            return true;
        }

        try {
            DefaultContext<String, Object> context = new DefaultContext<>();
            Object result = runner.execute(expr, context, null, true, false);
            if (result instanceof Boolean) {
                return (Boolean) result;
            }
            log.warn("[htestmock] 表达式结果非布尔值: expr={}, result={}", expr, result);
            return false;
        } catch (Exception e) {
            log.error("[htestmock] 表达式执行失败: expr={}, error={}", expr, e.getMessage());
            throw e;
        }
    }

}