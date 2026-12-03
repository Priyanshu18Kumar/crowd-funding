package com.crowdfund.web;

import com.crowdfund.db.UserDAO;
import com.crowdfund.exception.DataAccessException;
import com.crowdfund.exception.ValidationException;
import com.crowdfund.model.User;
import com.crowdfund.service.ActivityLogger;
import com.crowdfund.service.PasswordUtil;
import com.crowdfund.service.UserFactory;
import com.crowdfund.service.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Registers a new Creator or Contributor, storing a HASHED password. */
public class RegisterServlet extends HttpServlet {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String name = request.getParameter("name");
            Validator.requireText(name, "Name");
            String email = Validator.requireEmail(request.getParameter("email"));
            String password = request.getParameter("password");
            if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
                throw new ValidationException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
            }

            String role = request.getParameter("role");
            if (!"Creator".equals(role) && !"Contributor".equals(role)) {
                role = "Contributor";
            }
            if (userDAO.findByEmail(email) != null) {
                throw new ValidationException("That email is already registered.");
            }

            User user = UserFactory.create(role, 0, name.trim(), email, PasswordUtil.hash(password));
            userDAO.insert(user);
            ActivityLogger.getInstance().log("New " + role + " registered: " + email);

            response.sendRedirect(request.getContextPath() + "/login?registered=1");

        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        } catch (DataAccessException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}
