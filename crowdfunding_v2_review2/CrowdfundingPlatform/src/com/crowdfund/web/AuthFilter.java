package com.crowdfund.web;

import com.crowdfund.model.User;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * A filter that runs before the three dashboards.
 * It makes sure the visitor is logged in AND has the right role for that page.
 * This is part of the Servlet API and is a good place to keep security checks
 * in one spot instead of repeating them in every servlet.
 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("user");

        if (user == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        String path = httpRequest.getServletPath();
        String role = user.getRole();

        boolean allowed = ("/admin".equals(path) && "Admin".equals(role))
                || ("/creator".equals(path) && "Creator".equals(role))
                || ("/contributor".equals(path) && "Contributor".equals(role));

        if (!allowed) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + LoginServlet.dashboardFor(role));
            return;
        }

        chain.doFilter(request, response);
    }
}
