import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.annotation.WebFilter;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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

        if (path.equals("/")) {
            HttpSession session = req.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                res.sendRedirect(req.getContextPath() + "/login.html");
                return;
            }
        }

        if (path.equals("/api/single-star") || path.equals("/api/single-movie")) {
            String method = req.getMethod();
            HttpSession session = req.getSession(false);

            if ("GET".equalsIgnoreCase(method)) {
                if (session == null || session.getAttribute("userId") == null) {
                    res.sendRedirect(req.getContextPath() + "/login.html");
                    return;
                }
                chain.doFilter(request, response);
                return;
            }

            if ("POST".equalsIgnoreCase(method)) {
                if (session == null || session.getAttribute("employeeEmail") == null) {
                    res.sendRedirect(req.getContextPath() + "/_dashboard/login.html");
                    return;
                }
                chain.doFilter(request, response);
                return;
            }
        }

        if (path.startsWith("/_dashboard")) {
            HttpSession session = req.getSession(false);
            if (session == null || session.getAttribute("employeeEmail") == null) {
                res.sendRedirect(req.getContextPath() + "/_dashboard/login.html");
            } else {
                chain.doFilter(request, response);
            }
            return;
        }

        if (path.startsWith("/api/database-metadata")) {
            HttpSession session = req.getSession(false);
            if (session == null || session.getAttribute("employeeEmail") == null) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            } else {
                chain.doFilter(request, response);
            }
            return;
        }

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            res.sendRedirect(req.getContextPath() + "/login.html");
        }
        else {
            chain.doFilter(request, response);
        }
    }
}
