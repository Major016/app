package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Data
public class CaseLogListVO {

    /** 最近执行记录ID */
    private Long lastLogId;

    private List<CaseRunLogBaseVO> runLogList;
}
