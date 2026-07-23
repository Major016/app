package cn.caijiajia.htestconfig.dto;

import lombok.Data;

/**
 * OSS文件内容响应DTO
 */
@Data
public class OssFileContentResp {

    /** 文件类型：json、md等 */
    private String fileType;

    /** 文件内容 */
    private String content;

    /** 文件路径 */
    private String filePath;
}

