/*******************************************************************************
 * Copyright (c) 2009, 2020 Mountainminds GmbH & Co. KG and Contributors
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Brock Janiczak - initial API and implementation
 *
 *******************************************************************************/
package cn.caijiajia.htestcoverage.jacoco;

import cn.caijiajia.htestcoverage.utils.MyAnalyzer;
import org.apache.commons.lang3.StringUtils;
import org.jacoco.core.analysis.Analyzer;
import org.jacoco.core.analysis.CoverageBuilder;
import org.jacoco.core.analysis.IBundleCoverage;
import org.jacoco.core.tools.ExecFileLoader;
import org.jacoco.report.DirectorySourceFileLocator;
import org.jacoco.report.FileMultiReportOutput;
import org.jacoco.report.IReportVisitor;
import org.jacoco.report.MultiReportVisitor;
import org.jacoco.report.html.HTMLFormatter;
import org.jacoco.report.xml.XMLFormatter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class ReportGenerator {

    private String title;
    private String excludeJacocoFiles;

    private File executionDataFile;
    private File classesDirectory;
    private File sourceDirectory;
    private File reportDirectory;
    private File xmlReportFile;

    private ExecFileLoader execFileLoader;


    public ReportGenerator(String title,
                           String executionDataFileDir,
                           String classesDirectory,
                           String sourceDirectory,
                           String reportDirectory,
                           String xmlReportFileName,
                           String excludeJacocoFiles
    ) {
        this.title = title;
        this.excludeJacocoFiles = excludeJacocoFiles;
        this.executionDataFile = new File(executionDataFileDir);
        this.classesDirectory = new File(classesDirectory.concat("/BOOT-INF/classes"));
        if (StringUtils.isNotBlank(sourceDirectory)) {
            this.sourceDirectory = new File(sourceDirectory);
        }
        if (StringUtils.isNotBlank(reportDirectory)) {
            this.reportDirectory = new File(reportDirectory);
        }
        if (StringUtils.isNotBlank(reportDirectory) && StringUtils.isNotBlank(xmlReportFileName)) {
            this.xmlReportFile = new File(reportDirectory, xmlReportFileName);
        }
    }


    public IBundleCoverage create() throws IOException {

        // Read the jacoco.exec file. Multiple data files could be merged
        // at this point
        loadExecutionData();
        // Run the structure analyzer on a single class folder to build up
        // the coverage model. The process would be similar if your classes
        // were in a jar file. Typically you would create a bundle for each
        // class folder and each jar you want in your report. If you have
        // more than one bundle you will need to add a grouping node to your
        // report
        IBundleCoverage bundleCoverage = analyzeStructure();

        writeReports(bundleCoverage);
        return bundleCoverage;

    }

    private void writeReports(IBundleCoverage bundleCoverage)
            throws IOException {

        IReportVisitor visitor = createReportVisitor();

        visitor.visitInfo(execFileLoader.getSessionInfoStore().getInfos(),
                execFileLoader.getExecutionDataStore().getContents());

        visitor.visitBundle(bundleCoverage,
                new DirectorySourceFileLocator(sourceDirectory, "utf-8", 4));

        visitor.visitEnd();
    }

    private IReportVisitor createReportVisitor() throws IOException {
        final List<IReportVisitor> visitors = new ArrayList<>();

        final XMLFormatter formatter = new XMLFormatter();
        visitors.add(formatter.createVisitor(new FileOutputStream(xmlReportFile)));

        final HTMLFormatter formatterHtml = new HTMLFormatter();
        visitors.add(formatterHtml.createVisitor(new FileMultiReportOutput(reportDirectory)));

        return new MultiReportVisitor(visitors);
    }

    private void loadExecutionData() throws IOException {
        execFileLoader = new ExecFileLoader();
        execFileLoader.load(executionDataFile);
    }

    public IBundleCoverage analyzeStructure() throws IOException {
        CoverageBuilder coverageBuilder = new CoverageBuilder();

        if (null == execFileLoader) {
            loadExecutionData();
        }

        Analyzer analyzer = new MyAnalyzer(
                execFileLoader.getExecutionDataStore(), coverageBuilder, excludeJacocoFiles);

        analyzer.analyzeAll(classesDirectory);

        return coverageBuilder.getBundle(title);
    }

    public File getExecutionDataFile() {
        return executionDataFile;
    }

    public File getClassesDirectory() {
        return classesDirectory;
    }

    public File getSourceDirectory() {
        return sourceDirectory;
    }

    public File getReportDirectory() {
        return reportDirectory;
    }

    public File getXmlReportFile() {
        return xmlReportFile;
    }
}
