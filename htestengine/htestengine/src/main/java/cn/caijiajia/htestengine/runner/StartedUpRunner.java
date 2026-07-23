package cn.caijiajia.htestengine.runner;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.time.LocalDateTime;
import java.util.Enumeration;
import java.util.Objects;

/**
 * 工具类
 */
@Slf4j
@Profile({"local", "dev", "sit"})
@Component
public class StartedUpRunner implements ApplicationRunner ,Ordered{
    private static final String NOT_SET = "[Not Set]";
    @Autowired
    private Environment env;
    @Autowired
    private ConfigurableApplicationContext context;

    @Override
    public void run(ApplicationArguments args) {
        if (context.isActive()) {
            showApplicationSummary();
            log.info(" __    ___   _      ___   _     ____ _____  ____ ");
            log.info("/ /`  / / \\ | |\\/| | |_) | |   | |_   | |  | |_  ");
            log.info("\\_\\_, \\_\\_/ |_|  | |_|   |_|__ |_|__  |_|  |_|__ ");
            log.info("                                                      ");
            log.info("{}启动完毕，时间：{}" , env.getProperty("spring.application.name","系统"),LocalDateTime.now());
        }
    }

    private void showApplicationSummary() {
        String protocol = StringUtils.hasText(env.getProperty("server.ssl.key-store")) ? "https" : "http";
        String nodeId = env.getProperty("spring.application.nodeId",env.getProperty("nodeId"));
        if (!StringUtils.hasText(nodeId)) {
            nodeId = NOT_SET;
        }
        try {
            log.info("\n----------------------------------------------------------\n\t" +
                            "Application '{}' is running! \n\t" +
                            "Access URLs:\n\t" +
                            " - Local: {}://localhost:{}\n\t" +
                            " - External: {}://{}:{}\n\t" +
                            "Runtime Parameters: \n\t" +
                            " - nodeId: {}\n\t" +
                            "Active Profile(s): {}\n" +
                            "----------------------------------------------------------",
                    env.getProperty("spring.application.name"), protocol, env.getProperty("server.port"), protocol,
                    getHostAddress(), env.getProperty("server.port"),
                    nodeId,env.getActiveProfiles());
        } catch (Exception e) {
            log.warn(e.getMessage());
        }

    }

    public String getHostAddress() throws SocketException {
        InetAddress candidateAddress = null;
        // 遍历所有的网络接口
        for (Enumeration<?> ifaces = NetworkInterface.getNetworkInterfaces(); ifaces.hasMoreElements(); ) {
            NetworkInterface iface = (NetworkInterface) ifaces.nextElement();
            // 在所有的接口下再遍历IP
            for (Enumeration<?> inetAddrs = iface.getInetAddresses(); inetAddrs.hasMoreElements(); ) {
                InetAddress inetAddr = (InetAddress) inetAddrs.nextElement();
                if (!inetAddr.isLoopbackAddress()) {
                    // 排除loopback类型地址
                    if (inetAddr.isSiteLocalAddress()) {
                        // 如果是site-local地址，就是它了
                        return inetAddr.getHostAddress();
                    } else if (Objects.isNull(candidateAddress)) {
                        // site-local类型的地址未被发现，先记录候选地址
                        candidateAddress = inetAddr;
                    }
                }
            }
        }
        if (Objects.nonNull(candidateAddress)) {
            return candidateAddress.getHostAddress();
        }
        // 如果没有发现 non-loopback地址.只能用最次选的方案
        return "127.0.0.1";
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
