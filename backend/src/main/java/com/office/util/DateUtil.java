package com.office.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 全局时间格式化工具类
 * 统一处理系统中所有的时间格式化操作
 */
public class DateUtil {

    /** 日期时间格式：yyyy-MM-dd HH:mm:ss */
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    /** 日期格式：yyyy-MM-dd */
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    /** 年月格式：yyyy-MM */
    public static final String MONTH_FORMAT = "yyyy-MM";

    /**
     * 将日期格式化为日期时间字符串
     * @param date 日期对象
     * @return 格式化后的字符串，如 2026-03-01 12:30:00
     */
    public static String formatDateTime(Date date) {
        if (date == null) return null;
        return new SimpleDateFormat(DATETIME_FORMAT).format(date);
    }

    /**
     * 将日期格式化为日期字符串
     * @param date 日期对象
     * @return 格式化后的字符串，如 2026-03-01
     */
    public static String formatDate(Date date) {
        if (date == null) return null;
        return new SimpleDateFormat(DATE_FORMAT).format(date);
    }

    /**
     * 将日期格式化为年月字符串
     * @param date 日期对象
     * @return 格式化后的字符串，如 2026-03
     */
    public static String formatMonth(Date date) {
        if (date == null) return null;
        return new SimpleDateFormat(MONTH_FORMAT).format(date);
    }

    /**
     * 将字符串解析为日期对象
     * @param dateStr 日期字符串
     * @return 日期对象
     */
    public static Date parseDateTime(String dateStr) {
        try {
            return new SimpleDateFormat(DATETIME_FORMAT).parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 生成编号，格式：前缀 + 年月日 + 序号
     * @param prefix 编号前缀
     * @param seq 序号
     * @return 编号字符串
     */
    public static String generateNo(String prefix, long seq) {
        String dateStr = new SimpleDateFormat("yyyyMMdd").format(new Date());
        return prefix + dateStr + String.format("%03d", seq);
    }
}
