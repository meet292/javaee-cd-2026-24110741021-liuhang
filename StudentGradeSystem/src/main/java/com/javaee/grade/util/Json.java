package com.javaee.grade.util;

import java.util.Locale;

/**
 * 极简 JSON 输出工具：负责转义与数字格式化，避免引入第三方依赖。
 */
public final class Json {

    private Json() {
    }

    /** 转义字符串中的引号、反斜杠与控制字符。 */
    public static String esc(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(text.length() + 8);
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    /** 统一保留两位小数，且始终使用点号作为小数点。 */
    public static String num(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    /** 构造 "key":"value" 片段。 */
    public static String field(String key, String value) {
        return "\"" + esc(key) + "\":\"" + esc(value) + "\"";
    }

    /** 构造 "key":number 片段。 */
    public static String field(String key, double value) {
        return "\"" + esc(key) + "\":" + num(value);
    }
}
