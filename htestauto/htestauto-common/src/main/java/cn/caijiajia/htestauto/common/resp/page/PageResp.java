package cn.caijiajia.htestauto.common.resp.page;

import lombok.*;

import java.util.List;

/**
 * @author hm
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageResp<T>{

     private Long total;

     private Number currentPage;

     private List<T> data;

}
