package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.configuration.FileUploadConfig;
import cn.caijiajia.htestconfig.domain.ChatConversationAttachment;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.ChatConversationAttachmentMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 会话附件领域服务
 */
@Service
@Slf4j
public class ChatConversationAttachmentService {

    @Resource
    private ChatConversationAttachmentMapper chatConversationAttachmentMapper;

    @Resource
    private FileUploadConfig fileUploadConfig;

    @Resource
    private OssStorageService ossStorageService;

    /**
     * 文件上传
     * @param file 上传的文件
     * @return 附件信息
     */
    public ChatConversationAttachment uploadAttachment(MultipartFile file, String userName) {
        String currentUserName = StringUtils.isNotEmpty(userName) ? userName : ParameterThreadLocal.getName();

        // 参数校验：确保用户信息不为空
        if (StringUtils.isEmpty(currentUserName)) {
            throw new HTestConfigException("用户信息不能为空！");
        }

        File tempFile = null;
        try {
            // 1. 文件验证
            validateFile(file);
            
            // 2. 生成文件存储路径
            String fileName = file.getOriginalFilename();
            String fileExtension = getFileExtension(fileName);

            // 3. 创建临时文件并上传到OSS
            tempFile = convertMultipartFileToFile(file);
            String fileUrl = ossStorageService.uploadChatAttachment(tempFile);
            
            // 4. 保存附件信息到数据库
            ChatConversationAttachment attachment = new ChatConversationAttachment();
            attachment.setFileName(fileName);
            attachment.setFileType(fileExtension);
            attachment.setFileUrl(fileUrl);
            attachment.setCreatedBy(currentUserName);
            attachment.setUpdatedBy(currentUserName);
            attachment.setIsDel(0);
            
            // 5. 保存到数据库
            chatConversationAttachmentMapper.save(attachment);
            
            log.info("文件上传成功，文件名：{}，OSS路径：{}，附件ID：{}", fileName, fileUrl, attachment.getId());
            
            return attachment;
            
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new RuntimeException("文件保存失败：" + e.getMessage());
        } catch (Exception e) {
            log.error("文件上传处理失败", e);
            throw new RuntimeException("文件上传处理失败：" + e.getMessage());
        } finally {
            // 6. 清理临时文件
            if (tempFile != null && tempFile.exists()) {
                boolean deleted = tempFile.delete();
                if (!deleted) {
                    log.warn("临时文件删除失败：{}", tempFile.getAbsolutePath());
                } else {
                    log.debug("临时文件已删除：{}", tempFile.getAbsolutePath());
                }
            }
        }
    }

    /**
     * 批量文件上传
     * @param files 上传文件列表
     * @param userName 用户名
     * @return 附件信息列表
     */
    public List<ChatConversationAttachment> uploadAttachments(List<MultipartFile> files, String userName) {
        if (files == null || files.isEmpty()) {
            throw new HTestConfigException("上传的文件列表不能为空！");
        }
        if (files.size() > 5) {
            throw new HTestConfigException("上传的文件列表不能超过5个！");
        }
        List<ChatConversationAttachment> result = new ArrayList<>();
        for (MultipartFile file : files) {
            ChatConversationAttachment attachment = uploadAttachment(file, userName);
            result.add(attachment);
        }
        return result;
    }

    /**
     * 验证上传的文件
     * @param file 文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传的文件不能为空");
        }
        
        // 检查文件大小
        if (!fileUploadConfig.isAllowedSize(file.getSize())) {
            throw new RuntimeException("文件大小不能超过" + (fileUploadConfig.getMaxFileSize() / 1024 / 1024) + "MB");
        }
        
        // 检查文件类型
        String fileName = file.getOriginalFilename();
        if (StringUtils.isBlank(fileName)) {
            throw new RuntimeException("文件名不能为空");
        }
        
        String fileExtension = getFileExtension(fileName);
        if (!fileUploadConfig.isAllowedType(fileExtension)) {
            throw new RuntimeException("不支持的文件类型：" + fileExtension + "，支持的类型：" + String.join(",", fileUploadConfig.getAllowedTypes()));
        }
    }

    /**
     * 获取文件扩展名
     * @param fileName 文件名
     * @return 文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (StringUtils.isBlank(fileName) || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 生成存储文件名
     * @param fileExtension 文件扩展名
     * @return 存储文件名
     */
    private String generateStoredFileName() {
        long timestamp = System.currentTimeMillis();
        return "temp" + "_" + timestamp + "_";
    }

    /**
     * 将MultipartFile转换为File对象
     * @param multipartFile MultipartFile对象
     * @return File对象
     * @throws IOException IO异常
     */
    private File convertMultipartFileToFile(MultipartFile multipartFile) throws IOException {
        // 创建临时文件
        File tempFile = File.createTempFile(this.generateStoredFileName(), "_" + multipartFile.getOriginalFilename());
        // 将MultipartFile的内容复制到临时文件
        multipartFile.transferTo(tempFile);
        // 注意：临时文件将在上传完成后立即删除，不再使用deleteOnExit()
        return tempFile;
    }

    /**
     * 获取文件下载URL
     * @param attachmentId 附件ID
     * @return 下载URL
     */
    public String getFileDownloadUrl(Long attachmentId) {
        ChatConversationAttachment attachment = chatConversationAttachmentMapper.findByPrimaryKey(attachmentId);
        if (attachment == null) {
            throw new HTestConfigException("附件不存在");
        }
        
        // 从fileUrl中提取文件名
        String fileUrl = attachment.getFileUrl();
        String filename = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
        
        return ossStorageService.getChatAttachmentDownloadUrl(filename);
    }

    /**
     * 删除附件文件
     * @param attachmentId 附件ID
     * @param userName 操作用户名
     */
    public void deleteAttachment(Long attachmentId, String userName) {
        String currentUserName = StringUtils.isNotEmpty(userName) ? userName : ParameterThreadLocal.getName();
        
        ChatConversationAttachment attachment = chatConversationAttachmentMapper.findByPrimaryKey(attachmentId);
        if (attachment == null) {
            throw new HTestConfigException("附件不存在");
        }
        
        try {
            // 从OSS删除文件
            String fileUrl = attachment.getFileUrl();
            String filename = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
            ossStorageService.removeChatAttachment(filename);
            
            // 从数据库删除记录
            attachment.setIsDel(1);
            attachment.setUpdatedBy(currentUserName);
            chatConversationAttachmentMapper.updateByPrimaryKey(attachment);
            
            log.info("附件删除成功，附件ID：{}，文件名：{}", attachmentId, attachment.getFileName());
            
        } catch (Exception e) {
            log.error("附件删除失败，附件ID：{}", attachmentId, e);
            throw new RuntimeException("附件删除失败：" + e.getMessage());
        }
    }
}


