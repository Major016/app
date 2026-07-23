package cn.caijiajia.htestauto.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.Mimetypes;
import cn.caijiajia.htestauto.comp.RedisUtils;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.dto.contant.RedisKeyConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.Map;

import static cn.caijiajia.htestauto.dto.contant.RedisKeyConstant.REDIS_KEY_PREFIX;

/**
 * @author chenxiao
 * @date 2024/3/21
 */
@Service
@Slf4j
public class OssStorageService {

    @Autowired
    private OssService ossService;

    @Autowired
    private Configs configs;

    @Resource
    private RedisUtils redisUtils;

    private static final String IMAGE_PATH = "image";

    private static final String OTHER_PATH = "other";

    /** 上传文件
     * @param file 文件
     * @param img  是否上传到image目录
     * @return 返回文件路径
     * */
    public String uploadFile(File file, boolean img) {
        String path = img ? IMAGE_PATH : OTHER_PATH;
        boolean result = ossService.uploadFile(configs.getBucketName(), path, file);
        if (!result) {
            log.error("上传文件失败");
            return null;
        }
        return path + "/" + file.getName();
    }

    /** 上传json内容
     * @param filename 文件名，不包含路径
     * @param jsonContent 内容
     * @return 返回文件路径
     * */
    public String uploadJSONFile(String filename, String jsonContent) {
        InputStream inputStream = IOUtils.toInputStream(jsonContent, Charset.defaultCharset());
        ossService.uploadFile(configs.getBucketName(), OTHER_PATH, filename, inputStream, Mimetypes.MIMETYPE_OCTET_STREAM);
        return OTHER_PATH + "/" + filename;
    }

    /** 获取临时下载地址 */
    public String getDownloadUrl(String filepath) {
        Date expired = new Date(System.currentTimeMillis() + 3600 * 1000);
        return ossService.generateUrl(configs.getBucketName(), filepath, expired);
    }

    /** 删除文件
     * @param filename 文件完整路径名，例如：image/test.png
     * */
    public void delete(String filename) {
        ossService.delete(configs.getBucketName(), filename);
    }

    public Object getRedis(String name) {
        return redisUtils.getMapEntry(name);
    }


    public void deleteRedis(String key, String childKey) {
        redisUtils.deleteMapValue(key, childKey);
    }
}
