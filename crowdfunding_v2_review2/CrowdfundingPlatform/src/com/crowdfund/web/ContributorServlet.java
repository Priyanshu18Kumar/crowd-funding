package com.crowdfund.web;

import com.crowdfund.db.CampaignDAO;
import com.crowdfund.db.ContributionDAO;
import com.crowdfund.db.UserDAO;
import com.crowdfund.exception.DataAccessException;
import com.crowdfund.exception.ValidationException;
import com.crowdfund.model.Campaign;
import com.crowdfund.model.Contribution;
import com.crowdfund.model.User;
import com.crowdfund.service.ActivityLogger;
import com.crowdfund.service.ContributionService;
import com.crowdfund.service.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * The contributor dashboard.
 *  GET  /contributor -> loads approved campaigns, this user's contributions
 *  POST /contributor -> contributes (inside a transaction) or updates profile
 */
public class ContributorServlet extends HttpServlet {

    private final CampaignDAO campaignDAO = new CampaignDAO();
    private final ContributionDAO contributionDAO = new ContributionDAO();
    private final UserDAO userDAO = new UserDAO();
    private final ContributionService contributionService = new ContributionService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        try {
            List<Campaign> approved = campaignDAO.findByStatus("APPROVED");
            request.setAttribute("campaigns", approved);

            List<Contribution> contributions = contributionDAO.findByContributor(user.getEmail());
            BigDecimal total = BigDecimal.ZERO;
            for (Contribution contribution : contributions) {
                total = total.add(contribution.getAmount());
            }
            request.setAttribute("contributions", contributions);
            request.setAttribute("total", total);

            List<String> updates = new ArrayList<>();
            for (Campaign campaign : approved) {
                List<String> messages = campaignDAO.findUpdates(campaign.getId());
                if (!messages.isEmpty()) {
                    updates.add(campaign.getTitle() + ":");
                    for (String message : messages) {
                        updates.add("   - " + message);
                    }
                }
            }
            request.setAttribute("updates", updates);

        } catch (DataAccessException e) {
            request.setAttribute("error", e.getMessage());
        }
        request.getRequestDispatcher("/contributor.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        String action = request.getParameter("action");
        try {
            if ("contribute".equals(action)) {
                contribute(request, user);
            } else if ("profile".equals(action)) {
                updateProfile(request, user);
            }
        } catch (ValidationException e) {
            request.getSession().setAttribute("flashError", e.getMessage());
        } catch (DataAccessException e) {
            request.getSession().setAttribute("flashError", e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/contributor");
    }

    private void contribute(HttpServletRequest request, User user)
            throws ValidationException, DataAccessException {
        int campaignId = Validator.parseId(request.getParameter("campaignId"), "Campaign ID");
        BigDecimal amount = Validator.parseAmount(request.getParameter("amount"), "Amount");

        // This runs inside a transaction: insert contribution + update total together.
        contributionService.contribute(campaignId, user.getEmail(), amount);

        ActivityLogger.getInstance().log("Contribution of " + amount + " by " + user.getEmail());
        request.getSession().setAttribute("flash", "Contribution of " + amount + " confirmed. Thank you!");
    }

    private void updateProfile(HttpServletRequest request, User user)
            throws ValidationException, DataAccessException {
        String name = request.getParameter("name");
        Validator.requireText(name, "Name");
        String email = Validator.requireEmail(request.getParameter("email"));

        User existing = userDAO.findByEmail(email);
        if (existing != null && existing.getId() != user.getId()) {
            throw new ValidationException("That email is already in use.");
        }
        user.setName(name.trim());
        user.setEmail(email);
        userDAO.update(user);
        ActivityLogger.getInstance().log("Profile updated: " + email);
        request.getSession().setAttribute("flash", "Profile updated.");
    }
}
