package com.code.engine.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class JsonTransformService {

    private static final Logger logger = LoggerFactory.getLogger(JsonTransformService.class);
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 将数据库查询结果转换为自定义JSON格式
     * @param data 数据库查询结果
     * @param template JSON转换模板
     * @return 转换后的JSON字符串
     */
    public String transformToJson(Map<String, Object> data, String template) {
        try {
            if (template == null || template.trim().isEmpty()) {
                // 如果没有模板，直接返回原始数据
                return objectMapper.writeValueAsString(data);
            }

            // 解析模板
            JsonNode templateNode = objectMapper.readTree(template);
            
            // 创建结果对象
            ObjectNode result = objectMapper.createObjectNode();
            
            // 递归处理模板
            processTemplate(templateNode, data, result);
            
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            logger.error("JSON转换失败", e);
            // 转换失败时返回原始数据
            try {
                return objectMapper.writeValueAsString(data);
            } catch (Exception ex) {
                logger.error("返回原始数据失败", ex);
                return "{}";
            }
        }
    }

    /**
     * 递归处理JSON模板
     */
    private void processTemplate(JsonNode template, Map<String, Object> data, ObjectNode result) {
        if (template.isObject()) {
            template.fields().forEachRemaining(entry -> {
                String key = entry.getKey();
                JsonNode value = entry.getValue();
                
                if (value.isTextual()) {
                    // 处理字符串值，支持变量替换
                    String processedValue = processStringValue(value.asText(), data);
                    result.put(key, processedValue);
                } else if (value.isObject()) {
                    // 递归处理嵌套对象
                    ObjectNode nestedObject = objectMapper.createObjectNode();
                    processTemplate(value, data, nestedObject);
                    result.set(key, nestedObject);
                } else if (value.isArray()) {
                    // 处理数组
                    result.set(key, processArray(value, data));
                } else {
                    // 直接复制其他类型的值
                    result.set(key, value);
                }
            });
        }
    }

    /**
     * 处理字符串值，支持变量替换和函数调用
     */
    private String processStringValue(String template, Map<String, Object> data) {
        if (template == null) {
            return "";
        }
        
        String result = template;
        
        // 处理函数调用 ${function()}
        result = processFunctions(result);
        
        // 支持 ${fieldName} 格式的变量替换
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            if (result.contains(placeholder)) {
                Object value = entry.getValue();
                String stringValue = value != null ? value.toString() : "";
                result = result.replace(placeholder, stringValue);
            }
        }
        
        return result;
    }

    /**
     * 处理函数调用
     */
    private String processFunctions(String template) {
        String result = template;
        
        // 处理时间戳函数 ${timestamp()}
        result = result.replaceAll("\\$\\{timestamp\\(\\)\\}", String.valueOf(System.currentTimeMillis()));
        
        // 处理当前时间函数 ${now()}
        result = result.replaceAll("\\$\\{now\\(\\)\\}", String.valueOf(System.currentTimeMillis()));
        
        // 处理当前日期函数 ${date()}
        result = result.replaceAll("\\$\\{date\\(\\)\\}", java.time.LocalDateTime.now().toString());
        
        // 处理当前日期格式化函数 ${dateFormat()}
        result = result.replaceAll("\\$\\{dateFormat\\(\\)\\}", 
            java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        return result;
    }

    /**
     * 处理数组
     */
    private JsonNode processArray(JsonNode arrayNode, Map<String, Object> data) {
        return arrayNode;
    }

    /**
     * 验证JSON模板格式
     */
    public boolean validateTemplate(String template) {
        try {
            if (template == null || template.trim().isEmpty()) {
                return true; // 空模板是有效的
            }
            objectMapper.readTree(template);
            return true;
        } catch (Exception e) {
            logger.warn("JSON模板格式无效: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取模板示例
     */
    public String getTemplateExample() {
        return "{\n" +
                "  \"id\": \"${id}\",\n" +
                "  \"name\": \"${name}\",\n" +
                "  \"timestamp\": \"${timestamp()}\",\n" +
                "  \"data\": {\n" +
                "    \"value\": \"${value}\",\n" +
                "    \"status\": \"${status}\"\n" +
                "  },\n" +
                "  \"metadata\": {\n" +
                "    \"source\": \"database\",\n" +
                "    \"processed_at\": \"${dateFormat()}\",\n" +
                "    \"created_time\": \"${timestamp()}\"\n" +
                "  }\n" +
                "}";
    }
}
