package com.ordering.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期时间工具类
 * 提供全局统一的日期时间格式化和解析方法
 * 所有模块中涉及日期时间的格式化操作都应使用此工具类，以确保格式一致性
 */
public class DateUtil {

    /** 日期时间格式：年-月-日 时:分:秒 */
    private static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 日期格式：年-月-日 */
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    /** 时间格式：时:分:秒 */
    private static final String TIME_PATTERN = "HH:mm:ss";

    /**
     * 将日期对象格式化为完整的日期时间字符串
     * 格式：yyyy-MM-dd HH:mm:ss
     *
     * @param date 日期对象
     * @return 格式化后的日期时间字符串，date为null时返回null
     */
    public static String formatDateTime(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_PATTERN);
        return sdf.format(date);
    }

    /**
     * 将日期对象格式化为日期字符串（不含时间部分）
     * 格式：yyyy-MM-dd
     *
     * @param date 日期对象
     * @return 格式化后的日期字符串，date为null时返回null
     */
    public static String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
        return sdf.format(date);
    }

    /**
     * 将日期对象格式化为时间字符串（不含日期部分）
     * 格式：HH:mm:ss
     *
     * @param date 日期对象
     * @return 格式化后的时间字符串，date为null时返回null
     */
    public static String formatTime(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(TIME_PATTERN);
        return sdf.format(date);
    }

    /**
     * 将日期时间字符串解析为日期对象
     * 输入格式：yyyy-MM-dd HH:mm:ss
     *
     * @param str 日期时间字符串
     * @return 解析后的日期对象，解析失败时返回null
     */
    public static Date parseDateTime(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_PATTERN);
            return sdf.parse(str);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 将日期字符串解析为日期对象
     * 输入格式：yyyy-MM-dd
     *
     * @param str 日期字符串
     * @return 解析后的日期对象，解析失败时返回null
     */
    public static Date parseDate(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
            return sdf.parse(str);
        } catch (ParseException e) {
            return null;
        }
    }
}
