package cn.caijiajia.htestcoverage.jacoco;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.cloud.service.oss.api.model.ObjectMetadata;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestcoverage.bo.*;
import cn.caijiajia.htestcoverage.configuration.Configs;
import cn.caijiajia.htestcoverage.service.BettercdsService;
import cn.caijiajia.htestcoverage.utils.XmlUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jacoco.core.data.ExecutionDataWriter;
import org.jacoco.core.runtime.RemoteControlReader;
import org.jacoco.core.runtime.RemoteControlWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author liyuhong
 * @description: jacoco collector
 * @date 2020-09-07 15:38
 **/
@Service
@Slf4j
public class JacocoCollector {

    @Autowired
    BettercdsService bettercdsService;

    @Autowired
    private JacocoService jacocoService;

    @Autowired
    private OssService ossService;


    @Autowired
    private Configs configs;

    private final Lock lock = new ReentrantLock();


    private final ExecutorService executor = new ThreadPoolExecutor(20, 60, 300, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), new ThreadFactoryBuilder().setNameFormat("jacoco-collector-%d").build());


    private static final int port = 8893;

    private static final String EXEC_PREFIX = "exec/";
    private static final String EXEC_SUFFIX = "jacoco.exec";

    public boolean ossIsExist(String name, Integer version) {
        return ossService.doesObjectExist(configs.getOssBucketName(), getOssExecFolder(name, version), EXEC_SUFFIX);
    }

    /**
     * jacoco xml to object
     *
     * @param xmlFile
     * @return
     */
    public static JacocoTestXmlBo reportXmlToObject(File xmlFile) {
        String jsonStr = XmlUtil.xml2Json(xmlFile);
        jsonStr = jsonStr.replace("package", "packages");
        jsonStr = jsonStr.replace("class", "clazz");
        JacocoTestXmlBo jacocoTestXmlBo = JSON.parseObject(jsonStr, JacocoTestXmlBo.class);
        return jacocoTestXmlBo;
    }

    /**
     * 获取应用jacoco exec
     */
    public void dumpExec(JacocoBo.ApplicationInfo app) throws IOException {
        try {
            //1，每个应用生成exec
            String appName = app.getAppName();
            String cluster = app.getCluster();
            //获取到应用到pod ip信息
            List<PodBo> pods = bettercdsService.getPodInfo(appName, cluster);
            if (pods == null || pods.isEmpty() || pods.get(0).getItems().isEmpty()) {
                log.warn("[全量覆盖率]未找到有效的 Pod 信息，应用：{}，集群：{}", appName, cluster);
                throw new CjjClientException(400, 400, String.format("未找到有效的 Pod 信息，应用：%s，集群：%s", appName, cluster));
            }
            if (pods.size() > 1) {
                log.warn("[全量覆盖率]环境上存在非单节点应用：{}-{}，待后续支持节点覆盖率合并", appName, cluster);
                throw new CjjClientException(400, 400, String.format("环境上存在非单节点应用：%s-%s，待后续支持节点覆盖率合并", appName, cluster));
            }
            Items podItems = pods.get(0).getItems().get(0);
            String podIp = podItems.getStatus().getPodIP();
            String podName = podItems.getMetadata().getName();
            Integer version = app.getVersion();
            //2，获取exec
            log.info("[全量覆盖率]处理应用{}-{}版本{}的exec文件", podName, podIp, version);
            String versionExecFile = getOssExecFileName(appName, version);
            String mergeExecFile = getOssMergeFileName(appName);
            try {
                lock.lock();
                String bucket = configs.getOssBucketName();
                String execFileName = StringUtils.join(podName, ".exec");
                //2.1 从部署环境获取对应exec文件
                getExeFile(Files.newOutputStream(Paths.get(execFileName)), podName, podIp);

                // 创建一个 ByteArrayOutputStream 来将文件内容读取到内存中
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                // 读取文件内容到 ByteArrayOutputStream
                Files.copy(Paths.get(execFileName), outputStream);
//                FileInputStream inputStream = new FileInputStream(execFileName);

                //2.2 上传oss exec/tdcore/10022/jacoco.exec
                boolean isExist = ossService.doesObjectExist(bucket, versionExecFile);
                long nextPosition = 0L;
                if (isExist) {
                    //如果对应的版本exec已经有覆盖率了，不停的往上append即可，如果有多个pods，也可以把各个pods上的exec合并到一起；
                    ObjectMetadata objectMetadata = ossService.getObjectMetadata(bucket, versionExecFile);
                    nextPosition = objectMetadata.getContentLength();
                }
                //jacoco.exec测试数据加上存量数据；
                InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
                ossService.appendObject(bucket, versionExecFile, inputStream, nextPosition);
                //TODO：粗暴简单合并，如果merge=ture，把本次的数据加入merge文件，后续生成html报告使用merge.exec；不用合并就直接使用jacoco.exec;
                if (app.getMerge()) {
                    //重新写入inputStream；
                    inputStream = new ByteArrayInputStream(outputStream.toByteArray());
                    if (ossService.doesObjectExist(bucket, mergeExecFile)) {
                        nextPosition = ossService.getObjectMetadata(bucket, mergeExecFile).getContentLength();
                        ossService.appendObject(bucket, mergeExecFile, inputStream, nextPosition);
                    } else {
                        ossService.appendObject(bucket, mergeExecFile, inputStream, 0l);
                    }
                } else {
                    //不需要merge的情况下，清除对象，没有删除权限，备份后拷贝一个空文件过来当删除存量文件，
                    if (ossService.getObjectMetadata(bucket, mergeExecFile).getContentLength() != 0) {
                        ossService.copyObject(bucket, mergeExecFile, bucket, mergeExecFile.concat("_").concat(String.valueOf(System.currentTimeMillis())));
                        ossService.copyObject(bucket, getOssEmptymMergeFile(), bucket, mergeExecFile);
                        inputStream = new ByteArrayInputStream(outputStream.toByteArray());
                        ossService.appendObject(bucket, mergeExecFile, inputStream, 0l);
                    }
                }
            } catch (Exception e) {
                log.error("[全量覆盖率]上传应用{}-podIp:{}-version:{}exec文件至oss{}-path:{}异常", podName, podIp, version, configs.getOssBucketName(), e.getMessage());
                throw e;
            } finally {
                lock.unlock();
            }
        } catch (Exception e) {
            log.error("[全量覆盖率]jacoco获取exec处理失败{}", e.getMessage(), e);
            throw e;
        }
    }

    public void generateFullHtmlReport(String appName, Integer productVersion, Boolean uploadHtmlToOss, Boolean merge) throws
            ExecutionException, InterruptedException {
        log.info("[全量覆盖率]计算覆盖率并生成html报告 {}-{}", appName, productVersion);
        if (appName != null && productVersion != null) {
            Future<?> future = executor.submit(jacocoService.new CountTestSummary(TestSummaryBo.builder()
                    .appName(appName)
                    .version(productVersion)
                    .createdBy(ParameterThreadLocal.getName())
                    .uploadHtmlToOss(uploadHtmlToOss)
                    .merge(merge)
                    .build()));
            try {
                future.get();
            } catch (InterruptedException | ExecutionException e) {
                log.error("[增量覆盖率]计算覆盖率并生成html报告失败 {}-{}", appName, productVersion, e);
                throw e;
            }

        }
    }


//    public File mergeExec(String execKey, String mergeKey) {
//        try {
//            // 创建 ExecFileLoader 实例
//            ExecFileLoader loader = new ExecFileLoader();
//            // 加载第一个 exec 文件
//            loader.load(ossService.downloadFile(configs.getOssBucketName(), execKey));
//            ExecutionDataStore store1 = loader.getExecutionDataStore();
//
//            // 加载第二个 exec 文件
//            loader.load(ossService.downloadFile(configs.getOssBucketName(), mergeKey));
//            ExecutionDataStore store2 = loader.getExecutionDataStore();
//
//            mergeExecutionDataStores(store1, store2);
//            // 合并两个 ExecutionDataStore
//
//            // 将合并后的数据写入一个新的 exec 文件
////            ossService.uploadFile(store1, mergedExecPath);
//
//            System.out.println("Merge completed successfully!");
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }


//    private void mergeExecutionDataStores(ExecutionDataStore store1, ExecutionDataStore store2) {
//        // 创建一个临时 Map 用于保存合并后的数据
//        Map<String, ExecutionData> mergedData = new HashMap<>();
//
//        // 将 store1 中的数据放入 mergedData 中
//        for (ExecutionData data1 : store1.getContents()) {
//            mergedData.put(data1.getName(), data1);
//        }
//
//        // 合并 store2 中的数据到 mergedData 中
//        for (ExecutionData data2 : store2.getContents()) {
//            String key = data2.getName();
//            if (!mergedData.containsKey(key)) {
//                mergedData.put(key, data2);
//            } else {
//                // 如果 mergedData 中已经存在相同的 key，则合并两个 ExecutionData
//                mergedData.get(key).merge(data2);
//            }
//        }
//
//        // 清空 store1 中的数据
//        store1.reset();
//
//        // 将合并后的数据放回 store1 中
//        for (ExecutionData data : mergedData.values()) {
//            store1.put(data);
//        }
//    }


//    private void writeToOSS(ExecutionDataStore store, String ossPath) throws IOException {
//        // 将合并后的数据写入一个新的 exec 文件
//        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//        ExecutionDataWriter writer = new ExecutionDataWriter(outputStream);
//        store.accept(writer);
//
//        // 上传合并后的数据到 OSS
////        ossService.uploadFile(configs.getOssBucketName(), ossPath, new ByteArrayInputStream(outputStream.toByteArray()));
//    }


    /**
     * 删除上一次的exec文件
     */
    public void deleteOldExec(String appName, Integer productVersion) {
        String key = getOssExecFileName(appName, productVersion);
        try {
            log.info("[全量覆盖率]清除历史{} exec", key);
            if (ossService.doesObjectExist(configs.getOssBucketName(), key))
                ossService.delete(configs.getOssBucketName(), key);
        } catch (Exception e) {
            log.error("[全量覆盖率]删除上一次exec文件key={}异常{}", key, e.getMessage(), e);
        }
    }


    private void getExeFile(OutputStream o, String podName, String podIp) throws IOException {
        Socket socket = new Socket(InetAddress.getByName(podIp), port);
        try {
            ExecutionDataWriter localWriter = new ExecutionDataWriter(o);
            RemoteControlWriter writer = new RemoteControlWriter(socket.getOutputStream());
            RemoteControlReader reader = new RemoteControlReader(socket.getInputStream());
            reader.setSessionInfoVisitor(localWriter);
            reader.setExecutionDataVisitor(localWriter);
            //reset应该是false，保障每次都拉到部署到现在的全部插桩数据
            writer.visitDumpCommand(true, false);
            if (!reader.read()) {
                throw new IOException("Socket closed unexpectedly.");
            }
        } catch (Exception e) {
            log.warn("[全量覆盖率]获取应用{}-{}exec文件异常{}", podName, podIp, e);
            throw new IOException("本次获取" + podName + "exec文件异常");
        } finally {
            socket.close();
            o.close();
        }
    }

    public static String getOssExecFileName(String appName, Integer productVersion) {
        return StringUtils.join(EXEC_PREFIX, appName, "/", productVersion, "/", EXEC_SUFFIX);
    }

    public static String getOssMergeFileName(String appName) {
        return StringUtils.join(EXEC_PREFIX, appName, "/merge.exec");
    }

    public static String getOssEmptymMergeFile(){
        return StringUtils.join(EXEC_PREFIX, "merge.exec");
    }

    public static String getOssExecFolder(String appName, Integer productVersion) {
        return StringUtils.join(EXEC_PREFIX, appName, "/", productVersion);
    }

}
