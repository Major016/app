package cn.caijiajia.htestcoverage.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReport;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReportHtml;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liyuhong
 * @description: ApplicationTestReport
 * @date 2020-09-07 17:25
 **/
@Mapper
public interface ApplicationTestReportMapper extends BaseMapper<ApplicationTestReport> {

    ApplicationTestReport getLastApplicationTestReport(@Param("appName") String appName,
                                                       @Param("version") String version,
                                                       @Param("deleteSign") int deleteSign,
                                                       @Param("createdAt") String createdAt);

    List<ApplicationTestReport> getLastApplicationTestReportList(@Param("appName") String appName,
                                                                 @Param("deleteSign") int deleteSign);

    Long countLastApplicationTestReport(@Param("appName") String appName,
                                        @Param("deleteSign") int deleteSign);


    List<String> getAppJacocoVersion(@Param("appName") String appName);

    /**
     * 查询某版本是否已经生成过明细报告
     *
     * @param appName
     * @param version
     * @param deleteSign
     * @return
     */
    Integer appHadCreatedHtml(@Param("appName") String appName,
                              @Param("version") String version,
                              @Param("deleteSign") int deleteSign);

    Long getMaxIdRecord();

    List<ApplicationTestReport> getTestReportListForSync(@Param("id") Long id);

    Long getHtmlMaxIdRecord();

    List<ApplicationTestReportHtml> getTestReportHtmlListForSync(@Param("id") Long id);

    void insertIgnoreTestReports(@Param("testReports") List<ApplicationTestReport> testReports);

    void insertIgnoreTestReportsHtml(@Param("testReportsHtml") List<ApplicationTestReportHtml> testReportsHtml);
}
