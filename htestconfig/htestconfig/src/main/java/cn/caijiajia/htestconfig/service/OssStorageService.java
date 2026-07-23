package cn.caijiajia.htestconfig.service;


import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.Mimetypes;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Date;

/**
 * @author chenjincheng
 * @date 2025/9/2
 */
@Service
public class OssStorageService {

    private static final String OSS_DETAIL_PATH = "log_detail";
    private static final String OSS_CHAT_ATTACHMENTS_PATH = "chat_attachments";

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
        ossService.uploadFile(bucketName, OSS_DETAIL_PATH, filename, inputStream, Mimetypes.MIMETYPE_OCTET_STREAM);
        return OSS_DETAIL_PATH + "/" + filename;
    }

    public String uploadBinaryFile(String filename, byte[] binaryData) {
        ByteArrayInputStream bis = new ByteArrayInputStream(binaryData);
        ossService.uploadFile(bucketName, OSS_DETAIL_PATH, filename, bis, Mimetypes.MIMETYPE_OCTET_STREAM);
        return OSS_DETAIL_PATH + "/" + filename;
    }
    
    public String uploadFileWithReturnAddress(String filename, File file) {
        ossService.uploadFileWithReturnAddress(bucketName, OSS_DETAIL_PATH, file);
        return OSS_DETAIL_PATH + "/" + filename;
    }

    /**
     * 上传聊天附件到OSS
     * @param file 文件对象
     * @return OSS文件URL
     */
    public String uploadChatAttachment(File file) {
        ossService.uploadFileWithReturnAddress(bucketName, OSS_CHAT_ATTACHMENTS_PATH, file);
        return OSS_CHAT_ATTACHMENTS_PATH + "/" + file.getName();
    }
    /**
     * 获取聊天附件的下载URL
     * @param filename 文件名
     * @return 临时下载URL
     */
    public String getChatAttachmentDownloadUrl(String filename) {
        String filepath = OSS_CHAT_ATTACHMENTS_PATH + "/" + filename;
        Date expired = new Date(System.currentTimeMillis() + 3600 * 1000);
        return ossService.generateUrl(bucketName, filepath, expired);
    }

    /** 删除文件
     * @param filepath 文件全路径，例如：log_detail/test1.json
     * */
    public void removeFile(String filepath) {
        ossService.delete(OSS_DETAIL_PATH, filepath);
    }

    /**
     * 删除聊天附件
     * @param filename 文件名
     */
    public void removeChatAttachment(String filename) {
        String filepath = OSS_CHAT_ATTACHMENTS_PATH + "/" + filename;
        ossService.delete(OSS_CHAT_ATTACHMENTS_PATH, filename);
    }

    /**
     * 从OSS读取文件内容
     * @param filepath 文件全路径，例如：log_detail/test1.json
     * @return 文件内容的字节数组
     * @throws IOException IO异常
     */
    public byte[] readFileContent(String filepath) throws IOException {
        InputStream inputStream = null;
        try {
            // 判断路径是否包含文件夹
            if (filepath.contains("/")) {
                // 拆分路径：log_detail/test1.json -> folderName: log_detail, keyName: test1.json
                int lastSlashIndex = filepath.lastIndexOf("/");
                String folderName = filepath.substring(0, lastSlashIndex);
                String keyName = filepath.substring(lastSlashIndex + 1);
                inputStream = ossService.downloadFile(bucketName, folderName, keyName);
            } else {
                // 根目录下的文件
                inputStream = ossService.downloadFile(bucketName, filepath);
            }
            
            if (inputStream == null) {
                throw new IOException("文件不存在或无法读取: " + filepath);
            }
            
            return IOUtils.toByteArray(inputStream);
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    // 忽略关闭异常
                }
            }
        }
    }

    /**
     * 从OSS读取文件内容为字符串
     * @param filepath 文件全路径，例如：log_detail/test1.json
     * @param charset 字符编码，默认UTF-8
     * @return 文件内容字符串
     * @throws IOException IO异常
     */
    public String readFileContentAsString(String filepath, Charset charset) throws IOException {
        byte[] content = readFileContent(filepath);
        if (charset == null) {
            charset = StandardCharsets.UTF_8;
        }
        return new String(content, charset);
    }

    /**
     * 从OSS读取文件内容为字符串（使用UTF-8编码）
     * @param filepath 文件全路径，例如：log_detail/test1.json
     * @return 文件内容字符串
     * @throws IOException IO异常
     */
    public String readFileContentAsString(String filepath) throws IOException {
        return readFileContentAsString(filepath, StandardCharsets.UTF_8);
    }

}
