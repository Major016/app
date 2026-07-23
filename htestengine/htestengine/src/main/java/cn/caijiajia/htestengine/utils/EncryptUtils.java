package cn.caijiajia.htestengine.utils;

import com.google.common.hash.Hashing;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * @author chenxiao
 * @date 2024/3/31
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

    public static String geneMd5(String input) {
        return Hashing.murmur3_32_fixed().hashString(input, UTF_8).toString();
    }

    public static void main(String[] args) {
        String s= "sit_user_d1146cc_73dfbc";
        System.out.println(aesEncrypt(s));
    }

}
