package com.crowdfund.web;

import com.crowdfund.db.ActivityLogDAO;
import com.crowdfund.db.CampaignDAO;
import com.crowdfund.db.SettingsDAO;
import com.crowdfund.db.UserDAO;
import com.crowdfund.exception.DataAccessException;
import com.crowdfund.model.Campaign;
import com.crowdfund.service.ActivityLogger;
import com.crowdfund.service.UserFactory;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * The admin dashboard.
 *  GET  /admin  -> loads users, campaigns, settings and the activity log, then
 *                  forwards to admin.jsp to be displayed
 *  POST /admin  -> performs one action (add user, delete user, approve, reject,
 *                  save settings) and then redirects back to GET /admin
 */
public class AdminServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final CampaignDAO campaignDAO = new CampaignDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();
    private final ActivityLogDAO activityLogDAO = new ActivityLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("users", userDAO.findAll());
            request.setAttribute("campaigns", campaignDAO.findAll());
            request.setAttribute("settings", settingsDAO.findAll());
            request.setAttribute("activity", activityLogDAO.findAll());
        } catch (DataAccessException e) {
            request.setAttribute("error", e.getMessage());
        }
        request.getRequestDispatcher("/admin.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("addUser".equals(action)) {
                addUser(request);
            } else if ("deleteUser".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                userDAO.delete(id);
                ActivityLogger.getInstance().log("Admin deleted user id " + id);
            } else if ("approve".equals(action) || "reject".equals(action)) {
                setCampaignStatus(request, action);
            } else if ("saveSettings".equals(action)) {
                saveSettings(request);
            }
        } catch (DataAccessException | NumberFormatException e) {
            // Something went wrong; just go back to the dashboard.
        }
        response.sendRedirect(request.getContextPath() + "/admin");
    }

    private void addUser(HttpServletRequest request) throws DataAccessException {
        String name = trim(request.getParameter("name"));
        String email = trim(request.getParameter("email"));
        String password = request.getParameter("password");
        String role = trim(request.getParameter("role"));

        if (name.isEmpty() || email.isEmpty() || password == null || password.isEmpty()) {
            return;
        }
        if (userDAO.findByEmail(email) != null) {
            return;
        }
        userDAO.insert(UserFactory.create(role, 0, name, email, password));
        ActivityLogger.getInstance().log("Admin added user: " + email);
    }

    private void setCampaignStatus(HttpServletRequest request, String action) throws DataAccessException {
        int id = Integer.parseInt(request.getParameter("id"));
        Campaign campaign = campaignDAO.findById(id);
        if (campaign == null) {
            return;
        }
        campaign.setStatus("approve".equals(action) ? "APPROVED" : "REJECTED");
        campaignDAO.update(campaign);
        ActivityLogger.getInstance().log("Campaign " + campaign.getStatus().toLowerCase() + ": " + campaign.getTitle());
    }

    private void saveSettings(HttpServletRequest request) throws DataAccessException {
        Map<String, String> current = settingsDAO.findAll();
        for (String key : current.keySet()) {
            String value = request.getParameter("setting_" + key);
            if (value != null) {
                settingsDAO.save(key, value.trim());
            }
        }
        ActivityLogger.getInstance().log("System settings updated");
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
