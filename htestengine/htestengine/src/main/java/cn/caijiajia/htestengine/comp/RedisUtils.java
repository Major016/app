package cn.caijiajia.htestengine.comp;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.htestauto.dto.contant.RedisKeyConstant.REDIS_KEY_PREFIX;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Component
public class RedisUtils {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public Boolean hasKey(String key) {
        return stringRedisTemplate.hasKey(REDIS_KEY_PREFIX + key);
    }

    public void setKeyValue(String key, String value, Long expireTime, TimeUnit timeUnit) {
        stringRedisTemplate.opsForValue().set(REDIS_KEY_PREFIX + key, value, expireTime, timeUnit);
    }

    public String getKeyValue(String key) {
        return stringRedisTemplate.opsForValue().get(REDIS_KEY_PREFIX + key);
    }

    public void deleteKey(String key) {
        stringRedisTemplate.delete(REDIS_KEY_PREFIX + key);
    }

    public void setMapValue(String redisKey, String hashKey, String value) {
        stringRedisTemplate.opsForHash().put(REDIS_KEY_PREFIX + redisKey, hashKey, value);
    }

    public String getMapValue(String redisKey, String hashKey) {
        return (String) stringRedisTemplate.opsForHash().get(REDIS_KEY_PREFIX + redisKey, hashKey);
    }

    public void deleteMapValue(String redisKey, String hashKey) {
        stringRedisTemplate.opsForHash().delete(REDIS_KEY_PREFIX + redisKey, hashKey);
    }

    public void setListValue(String redisKey, String value) {
        stringRedisTemplate.opsForList().rightPush(REDIS_KEY_PREFIX + redisKey, value);
    }

    public String getListLeftValue(String redisKey) {
        return stringRedisTemplate.opsForList().index(REDIS_KEY_PREFIX + redisKey, 0);
    }

    public String popListValue(String redisKey) {
        return stringRedisTemplate.opsForList().leftPop(REDIS_KEY_PREFIX + redisKey);
    }

    public Long getListSize(String redisKey) {
        return stringRedisTemplate.opsForList().size(REDIS_KEY_PREFIX + redisKey);
    }

    public void removeListValue(String redisKey, String value) {
        stringRedisTemplate.opsForList().remove(REDIS_KEY_PREFIX + redisKey, 1, value);
    }

    public void setCaseParamValue(String redisKey, String value) {
        this.setKeyValue(redisKey, value, 1L, TimeUnit.DAYS);
    }

    public void setCaseParamMap(String redisKey, Map<String, String> map) {
        stringRedisTemplate.opsForHash().putAll(REDIS_KEY_PREFIX + redisKey, map);
        stringRedisTemplate.expire(REDIS_KEY_PREFIX + redisKey, 1, TimeUnit.DAYS);
    }

    public void setCaseParamList(String redisKey, List<String> list) {
        stringRedisTemplate.opsForList().rightPushAll(REDIS_KEY_PREFIX + redisKey, list);
        stringRedisTemplate.expire(REDIS_KEY_PREFIX + redisKey, 1, TimeUnit.DAYS);
    }

}
