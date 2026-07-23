package cn.caijiajia.htestauto.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Date;

/**
 * @author chenxiao
 * @date 2024/4/29
 */
@Service
@Slf4j
public class HTestEngineOssService {

    @Autowired
    private OssService ossService;

    @Value("${htestengine.oss.bucket}")
    private String engineBucket;

    /** oss获取runLogDetail详情 */
    public String getLogDetailContent(String filepath) {
        if (StringUtils.isEmpty(filepath)) {
            return null;
        }
        if(filepath.endsWith(".png")){
            return this.getUrl(filepath);
            //return StringUtils.isBlank(imgUrl)?"":imgUrl.replace("-internal","");
        }
        InputStream inputStream = ossService.downloadFile(engineBucket, filepath);
        try {
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (IOException e) {
            log.error("下载oss文件出错:", e);
            throw new HTestAutoException("下载oss文件出错:" + e.getMessage());
        }
    }

    public String getUrl(String filepath) {
        if (StringUtils.isEmpty(filepath)) {
            return "";
        }
        Date expired = new Date(System.currentTimeMillis() + 3600 * 1000);
        String url = ossService.generateUrl(engineBucket, filepath, expired);
        return StringUtils.isBlank(url)?"":url.replace("-internal","");
    }

    public InputStream getLogDetailContent1(String filepath)  {
        if (StringUtils.isEmpty(filepath)) {
            return null;
        }

        try {
            InputStream inputStream = ossService.downloadFile(engineBucket, filepath);
            return inputStream;
        } catch (Exception e) {
            log.error("下载oss文件出错:", e);
            throw new HTestAutoException("下载oss文件出错:" + e.getMessage());
        }
    }
}
