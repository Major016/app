package cn.caijiajia.htestauto.appdto;

import lombok.Data;

import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/11/27 19:26
 */

@Data
public class TaskListPageInfo {

    private Long total;

    private Integer pages;

    private Integer pageSize;

    private Integer totalNum;

    private List<TaskInfoAndColumn> list;

}
