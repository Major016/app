package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.dto.contant.CommonConstant;
import com.google.common.hash.Hashing;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.UUID;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
public class EncryptUtils {

    private static final String KEY = "1234567890123456";

    private static final Logger log = LoggerFactory.getLogger(EncryptUtils.class);


    public static String aesEncrypt(String text) {
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            SecretKeySpec keySpec = new SecretKeySpec(KEY.getBytes(), "AES");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] encrypted = cipher.doFinal(text.getBytes());
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            log.error("加密失败：", e);
            throw new RuntimeException("加密失败");
        }
    }

    public static String aesDecrypt(String base64Encrypted) {
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            SecretKeySpec keySpec = new SecretKeySpec(KEY.getBytes(), "AES");
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] encrypted = Base64.getDecoder().decode(base64Encrypted);
            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted);
        } catch (Exception e) {
            throw new RuntimeException("解密失败");
        }
    }

    //输入字符串不同，生成唯一值，重复概率基本忽略
    public static String geneMd5(String input) {
        return Hashing.murmur3_32_fixed().hashString(input, UTF_8).toString();
    }

    public static String geneEntryParamKey(Long entryId, String paramName, Integer parameterized, String type) {
        String input = String.format("entry_param_%s_%s_%s_%s", entryId, paramName, type, parameterized);
        return geneMd5(System.currentTimeMillis()+input) + HTestAutoUtils.getUUIDPrefix();
    }

    public static void main(String[] args) {
        String s1 = geneMd5("1234567890");
        String s2 = geneMd5("1234567890");
        String s3= UUID.randomUUID().toString();
        String s4= UUID.randomUUID().toString().replace("-","");

        String s = "1qaz@WSX";
        System.out.println(aesEncrypt(s));
    }

    //生成唯一的key
    public static String geneKey(String name, String prefix) {
        String keyFormat = String.format(CommonConstant.GENE_KEY_FORMAT, prefix, HTestAutoUtils.getUUID(), name,System.currentTimeMillis());
        return prefix+geneMd5(keyFormat);
    }

}
