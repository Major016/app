package cn.caijiajia.htestauto.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author chenxiao
 * @date 2024/3/7
 */
public class DateTimeUtils {

    private DateTimeUtils() {}

    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static final String DATE_TIME_MS_FORMAT = "yyyy-MM-dd HH:mm:ss.SSS";

    /** 输入时间戳格式化为日期-时间格式的字符串
     * @param timestamp 时间戳，毫秒
     * @return 示例: 2022-10-01 12:00:00
     * */
    public static String formatTimeStampToDatetime(Long timestamp) {
        if (timestamp == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_TIME_FORMAT);
        return sdf.format(new Date(timestamp));
    }

    /** 输入时间戳格式化为日期格式的字符串
     * @param timestamp 时间戳，毫秒
     * @return 示例: 2022-10-01
     * */
    public static String formatTimeStampToDate(Long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
        return sdf.format(new Date(timestamp));
    }

    public static String formatTimeStampToDateMs(Long timestamp) {
        if (timestamp == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_TIME_MS_FORMAT);
        return sdf.format(new Date(timestamp));
    }

    /** 输入时间戳格式化为日期-时间格式的字符串
     * @param timestamp 时间戳，毫秒
     * @return 示例: 2022-10-01 12:00:00
     * */
    public static Date formatTimeStampToDatetimeDate(Long timestamp) {
        return new Date(timestamp);
    }

    /**
     * 两个Date时间间隔秒数
     */
    public static Long getTimeInterval(Date startTime, Date endTime) {
        if (startTime == null || endTime == null) {
            return null;
        }
        return (endTime.getTime() - startTime.getTime()) / 1000;
    }

    /** 输入时间戳格式化为日期-时间格式的字符串
     * @param dateTime Date 类型
     * @return 示例: 2022-10-01 12:00:00
     * */
    public static String formatDateToDateString(Date dateTime) {
        if (dateTime == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_TIME_FORMAT);
        return sdf.format(dateTime);
    }
}
