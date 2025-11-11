package com.szz.cardecision.service;

import com.szz.cardecision.entity.Consultation;
import com.szz.cardecision.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
public class DashScopeLLMProvider implements LLMProvider {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    @Value("${dashscope.api-key:${qwen.api-key:${dashscope.api.key:${qwen.api.key:}}}}")
    private String apiKeyProp;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String name() { return "Ali DashScope"; }

    @Override
    public String generateAdvice(User user, Consultation c) {
        String apiKey = (apiKeyProp != null && !apiKeyProp.isBlank()) ? apiKeyProp : System.getenv("DASHSCOPE_API_KEY");
        String prompt = buildPrompt(user, c);
        if (apiKey == null || apiKey.isBlank()) {
            return "[DashScope] 未配置 API Key，返回演示建议：\n" + demoAdvice(prompt);
        }

        try {
            // Use messages format per latest API and JSON serialize to escape control characters
            Map<String, Object> bodyMap = new HashMap<>();
            bodyMap.put("model", "qwen-turbo");
            Map<String, Object> input = new HashMap<>();
            input.put("messages", List.of(Map.of("role", "user", "content", prompt)));
            bodyMap.put("input", input);
            String bodyJson = objectMapper.writeValueAsString(bodyMap);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation"))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(bodyJson, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                // Very simple extraction; in real use parse JSON to get content
                return "[DashScope] " + Optional.ofNullable(response.body()).orElse("(empty)");
            } else {
                return "[DashScope] 调用失败: HTTP " + response.statusCode() + "\n" + response.body();
            }
        } catch (Exception ex) {
            return "[DashScope] 异常: " + ex.getMessage();
        }
    }

    private String buildPrompt(User user, Consultation c) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是资深汽车顾问，请根据以下信息给出购车建议，包含车型推荐、理由、预算匹配、优缺点、注意事项：\n");
        sb.append("用户偏好: 预算").append(user.getBudgetMin()).append("-").append(user.getBudgetMax())
                .append(", 车身类型: ").append(nullToEmpty(user.getPreferredBodyType())).append("\n");
        sb.append("咨询需求: 预算").append(c.getBudgetMin()).append("-").append(c.getBudgetMax())
                .append(", 类型: ").append(nullToEmpty(c.getBodyType()))
                .append(", 场景: ").append(nullToEmpty(c.getScenes()))
                .append(", 燃料: ").append(nullToEmpty(c.getFuelType()))
                .append(", 品牌偏好: ").append(nullToEmpty(c.getBrandPreference())).append("\n");
        sb.append("请结构化输出：1)推荐车型列表 2)对比分析 3)预算建议 4)购车注意事项\n");
        return sb.toString();
    }

    private String nullToEmpty(String s) { return s == null ? "" : s; }
    private String demoAdvice(String prompt) {
        return "基于提示：\n" + prompt + "\n- 推荐：紧凑型SUV与混动车型\n- 对比：空间/能耗/售后\n- 预算：建议预留10%上牌与保险\n- 注意：关注电池质保与残值";
    }
}