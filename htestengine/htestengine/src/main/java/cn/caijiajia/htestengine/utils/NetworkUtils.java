package cn.caijiajia.htestengine.utils;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
public class NetworkUtils {

    private NetworkUtils() {}

    /** 获取本机ip */
    public static String getLocalIp() {
        try {
            InetAddress address = InetAddress.getLocalHost();
            return address.getHostAddress();
        } catch (UnknownHostException e) {
            return null;
        }
    }
}
