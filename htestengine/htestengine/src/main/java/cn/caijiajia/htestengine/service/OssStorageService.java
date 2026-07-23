package cn.caijiajia.htestengine.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.Mimetypes;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Date;

/**
 * @author chenxiao
 * @date 2024/4/28
 */
@Service
public class OssStorageService {

    private static final String LOG_DETAIL_PATH = "log_detail";

    @Autowired
    private OssService ossService;

    @Value("${default.oss.bucket.name}")
    private String bucketName;

    /** 获取临时下载地址
     * @param filepath 文件全路径，例如：log_detail/test1.json
     * */
    public String getDownloadUrl(String filepath) {
        Date expired = new Date(System.currentTimeMillis() + 3600 * 1000);
        return ossService.generateUrl(bucketName, filepath, expired);
    }

    /** 上传json内容
     * @param filename 文件名，不包含路径,例如：case_1_api_info.json
     * @param jsonContent 内容
     * @return 返回文件路径，例如：log_detail/case_1_api_info.json
     * */
    public String uploadJSONFile(String filename, String jsonContent) {
        InputStream inputStream = IOUtils.toInputStream(jsonContent, Charset.defaultCharset());
        ossService.uploadFile(bucketName, LOG_DETAIL_PATH, filename, inputStream, Mimetypes.MIMETYPE_OCTET_STREAM);
        return LOG_DETAIL_PATH + "/" + filename;
    }

    public String uploadBinaryFile(String filename, byte[] binaryData) {
        ByteArrayInputStream bis = new ByteArrayInputStream(binaryData);
        ossService.uploadFile(bucketName, LOG_DETAIL_PATH, filename, bis, Mimetypes.MIMETYPE_OCTET_STREAM);
        return LOG_DETAIL_PATH + "/" + filename;
    }
    public String uploadImageFile(String filename, File file) {
        ossService.uploadFile(bucketName, LOG_DETAIL_PATH, file);
        return LOG_DETAIL_PATH + "/" + filename;
    }

    /** 删除文件
     * @param filepath 文件全路径，例如：log_detail/case_1_api_info.json
     * */
    public void removeFile(String filepath) {
        ossService.delete(LOG_DETAIL_PATH, filepath);
    }

}
