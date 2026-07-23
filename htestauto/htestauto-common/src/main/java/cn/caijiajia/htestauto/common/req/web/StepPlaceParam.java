package cn.caijiajia.htestauto.common.req.web;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 16:40
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StepPlaceParam {

    /** 步骤位置：1-添加、2-插入步骤*/
    private Integer position=1;

    /** 插入步骤时，插入位置步骤ID*/
    private Long posStepId;

}
