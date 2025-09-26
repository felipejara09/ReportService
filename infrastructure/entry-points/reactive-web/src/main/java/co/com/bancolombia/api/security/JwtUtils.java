package co.com.bancolombia.api.security;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

public final class JwtUtils {
    private static final ObjectMapper M = new ObjectMapper();
    public static boolean hasAdminRole(String authHeader) {
        var claims = decode(authHeader);
        var role = String.valueOf(claims.getOrDefault("role",""));
        return "1".equals(role) || "ADMIN".equalsIgnoreCase(role);
    }
    static Map<String,Object> decode(String auth) {
        if (auth == null || !auth.startsWith("Bearer ")) return Map.of();
        try {
            var p = auth.substring(7).split("\\.");
            var json = new String(Base64.getUrlDecoder().decode(p[1] + "=="), StandardCharsets.UTF_8);
            return M.readValue(json, Map.class);
        } catch (Exception e) { return Map.of(); }
    }
}
