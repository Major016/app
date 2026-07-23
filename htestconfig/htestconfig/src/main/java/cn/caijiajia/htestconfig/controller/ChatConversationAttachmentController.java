package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.ChatConversationAttachment;
import cn.caijiajia.htestconfig.service.ChatConversationAttachmentService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

/**
 * 会话附件控制器
 * 提供附件的增删改查接口
 */
@RestController
@RequestMapping("/chat/conversation/attachment")
@Slf4j
public class ChatConversationAttachmentController {

    @Resource
    private ChatConversationAttachmentService chatConversationAttachmentService;

    /**
     * 文件上传接口
     * @param file 上传的文件
     * @return 上传结果
     */
    @PostMapping("/upload")
    public CommonResp<ChatConversationAttachment> uploadAttachment(@RequestParam("file") MultipartFile file,
                                                                   @RequestParam(value = "userName", required = false) String userName) {
        log.info("文件名：{}", file.getOriginalFilename());
        return CommonRespUtil.success("文件上传成功", chatConversationAttachmentService.uploadAttachment(file, userName));
    }

    /**
     * 批量文件上传接口
     * @param file 上传的文件集合
     * @return 上传结果列表
     */
    @PostMapping("/upload/batch")
    public CommonResp<List<ChatConversationAttachment>> uploadAttachments(@RequestParam("file") List<MultipartFile> file,
                                                                          @RequestParam(value = "userName", required = false) String userName) {
        return CommonRespUtil.success("文件上传成功", chatConversationAttachmentService.uploadAttachments(file, userName));
    }

    /**
     * 获取文件下载URL接口
     * @param attachmentId 附件ID
     * @return 下载URL
     */
    @GetMapping("/download/{attachmentId}")
    public CommonResp<String> getFileDownloadUrl(@PathVariable Long attachmentId) {
        log.info("获取文件下载URL，附件ID：{}", attachmentId);
        String downloadUrl = chatConversationAttachmentService.getFileDownloadUrl(attachmentId);
        return CommonRespUtil.success("获取下载URL成功", downloadUrl);
    }

    /**
     * 删除附件接口
     * @param attachmentId 附件ID
     * @param userName 操作用户名
     * @return 删除结果
     */
    @DeleteMapping("/{attachmentId}")
    public CommonResp<String> deleteAttachment(@PathVariable Long attachmentId,
                                             @RequestParam(value = "userName", required = false) String userName) {
        log.info("删除附件，附件ID：{}，操作用户：{}", attachmentId, userName);
        chatConversationAttachmentService.deleteAttachment(attachmentId, userName);
        return CommonRespUtil.success("附件删除成功", null);
    }
}


