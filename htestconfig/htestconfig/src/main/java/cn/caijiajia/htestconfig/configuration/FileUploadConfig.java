package cn.caijiajia.htestconfig.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 文件上传配置类
 * 
 * @author chenjincheng
 * @date 2028/08/27
 */
@Data
@Component
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadConfig {

    /**
     * 文件上传路径
     */
    private String path = System.getProperty("user.home") + "/uploads/chat_attachments";

    /**
     * 允许的文件类型
     */
    private List<String> allowedTypes = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "txt", "xlsx", "xls"
    );

    /**
     * 最大文件大小（字节）
     */
    private long maxFileSize = 10 * 1024 * 1024; // 10MB

    /**
     * 检查文件类型是否允许
     * @param fileType 文件类型
     * @return 是否允许
     */
    public boolean isAllowedType(String fileType) {
        if (fileType == null || fileType.trim().isEmpty()) {
            return false;
        }
        return allowedTypes.contains(fileType.toLowerCase());
    }

    /**
     * 检查文件大小是否允许
     * @param fileSize 文件大小（字节）
     * @return 是否允许
     */
    public boolean isAllowedSize(long fileSize) {
        return fileSize > 0 && fileSize <= maxFileSize;
    }
}
