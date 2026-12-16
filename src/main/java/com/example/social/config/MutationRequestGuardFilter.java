package com.example.social.config;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class MutationRequestGuardFilter extends OncePerRequestFilter {

    private static final String REST_CLIENT_HEADER = "X-Requested-With";
    private static final String REST_CLIENT_VALUE = "REST-Client";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (isMutation(request) && !REST_CLIENT_VALUE.equals(request.getHeader(REST_CLIENT_HEADER))) {
            writeForbidden(response, "State-changing requests require X-Requested-With: REST-Client");
            return;
        }

        if (isMutation(request) && isCrossOrigin(request)) {
            writeForbidden(response, "Cross-origin state-changing requests are not allowed");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isMutation(HttpServletRequest request) {
        return switch (request.getMethod()) {
            case "POST", "PUT", "PATCH", "DELETE" -> true;
            default -> false;
        };
    }

    private boolean isCrossOrigin(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin == null) {
            return false;
        }

        try {
            URI originUri = new URI(origin);
            int originPort = effectivePort(originUri.getScheme(), originUri.getPort());
            int requestPort = effectivePort(request.getScheme(), request.getServerPort());
            return !originUri.getScheme().equalsIgnoreCase(request.getScheme())
                    || !originUri.getHost().equalsIgnoreCase(request.getServerName())
                    || originPort != requestPort;
        } catch (URISyntaxException | NullPointerException exception) {
            return true;
        }
    }

    private int effectivePort(String scheme, int port) {
        if (port >= 0) {
            return port;
        }
        return "https".equalsIgnoreCase(scheme) ? 443 : 80;
    }

    private void writeForbidden(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
