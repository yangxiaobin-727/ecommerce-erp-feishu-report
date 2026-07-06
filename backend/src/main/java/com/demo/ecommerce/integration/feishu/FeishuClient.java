package com.demo.ecommerce.integration.feishu;

import org.springframework.stereotype.Component;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class FeishuClient {

    private final RestClient restClient = RestClient.create();

    public void sendText(String webhook, String text) {
        Map<String, Object> response = restClient.post()
                .uri(webhook)
                .body(Map.of("msg_type", "text", "content", Map.of("text", text)))
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {
                });
        if (response == null) {
            throw new IllegalStateException("飞书接口未返回结果");
        }
        Object code = response.containsKey("code") ? response.get("code") : response.get("StatusCode");
        if (code != null && !"0".equals(String.valueOf(code))) {
            Object message = response.containsKey("msg") ? response.get("msg") : response.get("StatusMessage");
            throw new IllegalStateException("飞书推送失败：" + message);
        }
    }
}
