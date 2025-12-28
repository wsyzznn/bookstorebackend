package com.example.onlinebookstorebackend.dto;

import lombok.Data;

@Data
public class LoginResponseDTO {
    private Long id;
    private String username;
    private String email;
    private String role;
    private String avatar = null;  // 添加avatar字段
    private String token;

    // 设置token
    public void setSessionId(String sessionId) {
        this.token = "JSESSIONID-" + sessionId.substring(0, 8);  // 示例格式
    }

    // 返回用户ID
    public Long getUserId() {
        return id;
    }
}
