package com.api.gateway.config;

import org.springframework.lang.NonNull;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.api.gateway.service.AuditLogService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuditInterceptor implements HandlerInterceptor{
    private final AuditLogService auditLogService;

    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            Exception ex
    ) throws Exception {
        
        String username = "ANONYMOUS";
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated() 
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            username = authentication.getName();
        }

        String method = request.getMethod();       
        String uri = request.getRequestURI();      
        int status = response.getStatus();        

        auditLogService.logAction(username, method, uri, status);
    }
}
