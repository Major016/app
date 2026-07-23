package cn.caijiajia.htestcoverage.utils;

import org.apache.commons.lang3.StringUtils;
import org.jacoco.core.analysis.Analyzer;
import org.jacoco.core.analysis.ICoverageVisitor;
import org.jacoco.core.data.ExecutionDataStore;
import org.jacoco.core.internal.ContentTypeDetector;

import java.io.IOException;
import java.io.InputStream;


public class MyAnalyzer extends Analyzer {

    private String excludeJacocoFiles;

    public MyAnalyzer(final ExecutionDataStore executionData,
                      final ICoverageVisitor coverageVisitor, final String excludeJacocoFiles) {
        super(executionData, coverageVisitor);
        this.excludeJacocoFiles = excludeJacocoFiles;
    }

    @Override
    public int analyzeAll(final InputStream input, final String location)
            throws IOException {
        final ContentTypeDetector detector;

        /**
         * 根据需要排除的文件/文件夹名"a,b,c.class"，如果location路径中包含文件/文件夹名，返回0，不进行统计
         */
        if (StringUtils.isNotEmpty(excludeJacocoFiles)) {

            String[] excludeJacocoFile = excludeJacocoFiles.split(",");

            for (String s : excludeJacocoFile) {
                System.out.println(s);
                if (location.contains(s)) {
                    return 0;
                }
            }
        }
        return super.analyzeAll(input, location);
    }
}
