package cn.caijiajia.htestengine.oss;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.impl.OssStoreMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author shijianpeng
 */
@Service
public class OssRepository {
    @Resource
    private OssStoreMapper ossStoreMapper;

    /**
     * 新增数据
     *
     * @param account account
     * @param obj     obj
     * @param <T>     <T>
     */
    public <T> void insert(String account, T obj) {
//        AliyunVaultContext.setAccount(account);
        try {
            ossStoreMapper.insert(obj);
        } finally {
//            AliyunVaultContext.removeAccount();
        }
    }


    /**
     * 读取数据
     *
     * @param account   account
     * @param clazz     clazz
     * @param keyValues keyValues
     * @param <T>       <T>
     * @return T
     */
    public <T> T get(String account, Class<T> clazz, String... keyValues) {
//        AliyunVaultContext.setAccount(account);
        try {
            return ossStoreMapper.get(clazz, keyValues);
        } finally {
//            AliyunVaultContext.removeAccount();
        }
    }

}
