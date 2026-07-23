package cn.caijiajia.htestengine.common.vo;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/2/18 19:20
 **/
@Data
public class GenerateCoverageParam {


    String caseId;

    /** aCoCo CLI JaCoCo CLI 工具的路径 */
    String jacocoCliPath;

    /** .exec 文件的路径 */
    String execFilePath;

    /** 编译后的 class 文件路径 */
    String classFilesPath;

    /** 源代码路径 */
    String sourceFilesPath;

    /** 生成的 HTML 报告路径 */
    String htmlReportPath;

    String caseId1;
    String caseId2;
    String execFile1;
    String execFile2;
    String mergedExecFile;


}
