package cn.caijiajia.htestengine.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/25
 */
public class FileStreamUtils {

    private static final Logger log = LoggerFactory.getLogger(FileStreamUtils.class);

    public static List<String> readInputStreamToString(InputStream inputStream) {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            List<String> lines = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
            return lines;
        } catch (IOException e) {
            log.error("读取输入流错误: ", e);
            return Collections.emptyList();
        }
    }
}
