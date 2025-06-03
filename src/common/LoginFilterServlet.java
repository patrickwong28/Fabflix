package common;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

@WebFilter("/*")
public class LoginFilterServlet implements Filter {
    private final Set<String> allowedPaths = new HashSet<>();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        allowedPaths.add("/login.html");
        allowedPaths.add("/api/login");
        allowedPaths.add("/login.js");
        allowedPaths.add("/_dashboard/login.html");
        allowedPaths.add("/_dashboard/login.js");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // e.g URL = http://locahost:8080/example/index.html
        // path = /index.html
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (allowedPaths.contains(path)) {
            chain.doFilter(request, response);
            return;
        }

        String token = JwtUtil.getCookieValue(req, "jwtToken");
        Claims claims = JwtUtil.validateToken(token);


        if (path.equals("/")) {
            if (claims == null || claims.get("userId", Integer.class) == null) {
                res.sendRedirect(req.getContextPath() + "/login.html");
                return;
            }
        }

        if (path.equals("/api/single-star") || path.equals("/api/single-movie")) {
            String method = req.getMethod();

            if ("GET".equalsIgnoreCase(method)) {
                if (claims == null || claims.get("userId", Integer.class) == null) {
                    res.sendRedirect(req.getContextPath() + "/login.html");
                    return;
                }
                req.setAttribute("claims", claims);
                chain.doFilter(request, response);
                return;
            }

            if ("POST".equalsIgnoreCase(method)) {
                if (claims == null || claims.get("employeeEmail", String.class) == null) {
                    res.sendRedirect(req.getContextPath() + "/_dashboard/login.html");
                    return;
                }
                req.setAttribute("claims", claims);
                chain.doFilter(request, response);
                return;
            }
        }

        if (path.startsWith("/_dashboard")) {
            if (claims == null || claims.get("employeeEmail", String.class) == null) {
                res.sendRedirect(req.getContextPath() + "/_dashboard/login.html");
            } else {
                req.setAttribute("claims", claims);
                chain.doFilter(request, response);
            }
            return;
        }

        if (path.startsWith("/api/database-metadata")) {
            if (claims == null || claims.get("employeeEmail", String.class) == null) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            } else {
                req.setAttribute("claims", claims);
                chain.doFilter(request, response);
            }
            return;
        }

        if (claims == null || claims.get("userId", Integer.class) == null) {
            res.sendRedirect(req.getContextPath() + "/login.html");
        }
        else {
            req.setAttribute("claims", claims);
            chain.doFilter(request, response);
        }
    }
}
