package com.example.onlinebookstorebackend.config;

import com.example.onlinebookstorebackend.common.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    // 不需要登录的接口
    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/user/login",
            "/api/user/register",
            "/api/user/public",
            "/api/books/search"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // 如果是公开接口，直接放行
        String uri = request.getRequestURI();
        if (PUBLIC_PATHS.contains(uri)) {
            return true;
        }

        // 从 session 获取 currentUser
        CurrentUser currentUser = (CurrentUser) request.getSession().getAttribute("currentUser");

        if (currentUser == null) {
            writeUnauthorized(response);
            return false;
        }

        // ✅ 放到 request 里，让 @RequestAttribute 注入
        request.setAttribute("currentUser", currentUser);

        return true;
    }

    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"code\":401,\"msg\":\"未登录\"}");
    }
}
