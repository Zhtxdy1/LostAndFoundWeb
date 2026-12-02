package com.example.lostandfound.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * JSON 工具类 (纯序列化/反序列化，不依赖 Web 容器)
 */
public class JsonUtil
{
    private static final ObjectMapper MAPPER = new ObjectMapper();

    static
    {
        // 注册 JavaTimeModule 处理日期
        JavaTimeModule javaTimeModule = new JavaTimeModule();

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(Constants.DATE_TIME_PATTERN);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(Constants.DATE_PATTERN);

        // 序列化
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(dateTimeFormatter));
        javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer(dateFormatter));

        // 反序列化
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(dateTimeFormatter));
        javaTimeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(dateFormatter));

        MAPPER.registerModule(javaTimeModule);
        MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 忽略未知属性，防止前端传了多余的字段导致报错
        MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * 将对象转为 JSON 字符串
     */
    public static String toJson(Object obj) throws IOException
    {
        return MAPPER.writeValueAsString(obj);
    }

    /**
     * 将 JSON 字符串解析为对象
     */
    public static <T> T parseObject(String json, Class<T> clazz) throws IOException
    {
        return MAPPER.readValue(json, clazz);
    }

    /**
     * 统一输出 JSON 格式到 HttpServletResponse (用于 Servlet)
     * @param response HttpServletResponse
     * @param code     状态码 (0为成功)
     * @param message  提示信息
     * @param data     业务数据
     */
    public static void sendJson(jakarta.servlet.http.HttpServletResponse response, int code, String message, Object data)
    {
        response.setContentType("application/json;charset=UTF-8");
        // 构造统一返回体
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("code", code);
        result.put("message", message);
        result.put("data", data);
        result.put("timestamp", java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        try (java.io.PrintWriter out = response.getWriter())
        {
            out.print(MAPPER.writeValueAsString(result));
        }
        catch (java.io.IOException e)
        {
            e.printStackTrace();
        }
    }

    /**
     * 统一输出成功 JSON
     */
    public static void sendSuccess(jakarta.servlet.http.HttpServletResponse response, Object data)
    {
        sendJson(response, 0, "成功", data);
    }

    /**
     * 统一输出分页 JSON
     */
    public static void sendPage(jakarta.servlet.http.HttpServletResponse response, java.util.List<?> list, int total, int page, int pageSize)
    {
        int totalPages = (int) Math.ceil((double) total / pageSize);
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("list", list);
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        data.put("totalPages", totalPages);
        sendSuccess(response, data);
    }

    /**
     * 统一输出失败 JSON
     */
    public static void sendError(jakarta.servlet.http.HttpServletResponse response, int code, String message)
    {
        sendJson(response, code, message, null);
    }

    // ========== 测试方法 ==========
    public static void main(String[] args) throws Exception
    {
        // 简单测试日期序列化
        System.out.println("当前时间: " + toJson(LocalDateTime.now()));
        System.out.println("当前日期: " + toJson(LocalDate.now()));

        // 测试自定义对象转 JSON
        UserTest u = new UserTest(1, "张三");
        System.out.println("测试对象: " + toJson(u));
    }

    // 内部临时测试类
    static class UserTest
    {
        public int id;
        public String name;
        public UserTest(int id, String name)
        {
            this.id = id;
            this.name = name;
        }
    }
}