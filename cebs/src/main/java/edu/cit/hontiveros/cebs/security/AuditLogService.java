package edu.cit.hontiveros.cebs.security;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuditLogService {
    private static final Logger log = LoggerFactory.getLogger("AUDIT");

    public void log(Authentication authentication, String action, String resourceType, String resourceId, String outcome, String details) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("timestamp", Instant.now().toString());
        payload.put("user", authentication != null ? authentication.getName() : "anonymous");
        payload.put("roles", authentication != null ? authentication.getAuthorities().toString() : "[]");
        payload.put("action", action);
        payload.put("resourceType", resourceType);
        payload.put("resourceId", resourceId);
        payload.put("outcome", outcome);
        payload.put("details", details);

        HttpServletRequest request = currentRequest();
        if (request != null) {
            payload.put("method", request.getMethod());
            payload.put("path", request.getRequestURI());
            payload.put("ip", request.getRemoteAddr());
            payload.put("userAgent", request.getHeader("User-Agent"));
        }

        log.info(payload.toString());
    }

    private HttpServletRequest currentRequest() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletRequestAttributes) {
            return servletRequestAttributes.getRequest();
        }
        return null;
    }
}