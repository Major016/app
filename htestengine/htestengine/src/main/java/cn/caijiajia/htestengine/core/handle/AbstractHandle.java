package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.core.ParamParseComp;
import cn.caijiajia.htestengine.dto.ApiCaseRespActualParam;
import cn.caijiajia.htestengine.service.CaseRunStepService;
import cn.caijiajia.htestengine.service.RunLogDetailService;
import cn.caijiajia.htestengine.utils.ThreadLocalUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/2
 */
public abstract class AbstractHandle<S, T> {

    @Resource
    protected HandleFactory handleFactory;

    @Resource
    protected CaseRunStepService caseRunStepService;

    @Resource
    protected RunLogDetailService runLogDetailService;

    @Resource
    protected ParamParseComp paramParseComp;

    @Resource
    protected RedisUtils redisUtils;


    /** 返回处理器类型，子类需实现该方法 */
    protected abstract Integer getHandleType();

    private void preHandle() {
        ThreadLocalUtils.setStartTimeThreadLocal(this.getHandleType(), System.currentTimeMillis());
    }

    private void postHandle() {
        ThreadLocalUtils.setEndTimeThreadLocal(this.getHandleType(), System.currentTimeMillis());
    }

    protected Long[] getRunTime() {
        return ThreadLocalUtils.getRunTimeThreadLocal(this.getHandleType());
    }

    public T getResult() {
        return (T) ThreadLocalUtils.getResultThreadLocal(this.getHandleType());
    }

    public Exception getException() {
        return ThreadLocalUtils.getExceptionThreadLocal(this.getHandleType());
    }

    public Exception getSaveException() {
        return ThreadLocalUtils.getSaveExceptionThreadLocal(this.getHandleType());
    }

    protected void setResult(T t) {
        ThreadLocalUtils.setResultThreadLocal(this.getHandleType(), t);
    }

    protected void setInputActualParam(List<ApiCaseRespActualParam> r) {
        ThreadLocalUtils.setInputActualParamThreadLocal(r);
    }
    public List<ApiCaseRespActualParam> getInputActualParam() {
        return ThreadLocalUtils.getInputActualParamThreadLocal();
    }

    /** 处理器的实际功能，子类只需重写该方法 */
    protected abstract T doHandle(Long flowCaseId, Long caseId, S s) throws Exception;

    /** 清除所有threadLocal */
    public void removeAllThreadLocal() {
        ThreadLocalUtils.removeRunTimeThreadLocal();
        ThreadLocalUtils.removeResultThreadLocal();
        ThreadLocalUtils.removeExceptionThreadLocal();
        ThreadLocalUtils.removeSaveExceptionThreadLocal();
        ThreadLocalUtils.removeActualParamListThreadLocal();
    }

    /** 处理器完成后，保存执行步骤、执行详情数据。子类需实现该方法 */
    protected abstract void saveResult(S s);

    public void handle(Long flowCaseId, Long caseId, S s) {
        this.preHandle();
        try {
            T t = this.doHandle(flowCaseId, caseId, s);
            this.setResult(t);
        } catch (Exception e) {
            ThreadLocalUtils.setExceptionThreadLocal(this.getHandleType(), e);
        } finally {
            this.postHandle();
            //saveResult可能发生未知异常，导致用例执行状态无法更新，执行任务数量也无法同步
            try {
                this.saveResult(s);
            } catch (Exception e1) {
                ThreadLocalUtils.setSaveExceptionThreadLocal(this.getHandleType(), e1);
            }
        }
    }
}
