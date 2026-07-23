package cn.caijiajia.htestcoverage.bo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liyuhong
 * @description: jacoco xml 对象类
 * @date 2020-09-10 14:49
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JacocoTestXmlBo {

    private JacocoReportBo report;

}
