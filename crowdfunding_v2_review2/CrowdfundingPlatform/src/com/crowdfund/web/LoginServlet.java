package com.crowdfund.web;

import com.crowdfund.db.UserDAO;
import com.crowdfund.exception.DataAccessException;
import com.crowdfund.exception.ValidationException;
import com.crowdfund.model.User;
import com.crowdfund.service.ActivityLogger;
import com.crowdfund.service.PasswordUtil;
import com.crowdfund.service.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Handles login.
 *  GET  /login  -> shows the login page
 *  POST /login  -> validates input, checks the HASHED password, starts a session
 */
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String email = Validator.requireEmail(request.getParameter("email"));
            String password = request.getParameter("password");
            if (password == null || password.isEmpty()) {
                throw new ValidationException("Password is required.");
            }

            User user = userDAO.findByEmail(email);
            // Passwords are stored hashed, so we compare with PasswordUtil.verify.
            if (user == null || !PasswordUtil.verify(password, user.getPassword())) {
                throw new ValidationException("Invalid email or password.");
            }

            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            ActivityLogger.getInstance().log("User logged in: " + user.getEmail());

            response.sendRedirect(request.getContextPath() + dashboardFor(user.getRole()));

        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        } catch (DataAccessException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }

    static String dashboardFor(String role) {
        if ("Admin".equals(role)) {
            return "/admin";
        }
        if ("Creator".equals(role)) {
            return "/creator";
        }
        return "/contributor";
    }
}
