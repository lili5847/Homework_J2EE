package com.example;

import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

@WebFilter("/*")
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        HttpSession session = req.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("loggedUser") != null;
        boolean open = path.startsWith("/login.xhtml")
                || path.startsWith("/jakarta.faces.resource");
        
        if (loggedIn && path.startsWith("/users.xhtml")
                && !"SUPER_ADMIN".equals(session.getAttribute("role"))) {
            res.sendRedirect(req.getContextPath() + "/dashboard.xhtml");
            return;
        }
        
        if (loggedIn || open) {
            chain.doFilter(request, response);
        } else {
            res.sendRedirect(req.getContextPath() + "/login.xhtml");
        }
    }
}