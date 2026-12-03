package com.crowdfund.web;

import com.crowdfund.db.CampaignDAO;
import com.crowdfund.db.ContributionDAO;
import com.crowdfund.exception.DataAccessException;
import com.crowdfund.exception.ValidationException;
import com.crowdfund.model.Campaign;
import com.crowdfund.model.Contribution;
import com.crowdfund.model.User;
import com.crowdfund.service.ActivityLogger;
import com.crowdfund.service.Validator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The campaign creator dashboard. */
public class CreatorServlet extends HttpServlet {

    private final CampaignDAO campaignDAO = new CampaignDAO();
    private final ContributionDAO contributionDAO = new ContributionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        try {
            List<Campaign> campaigns = campaignDAO.findByCreator(user.getEmail());
            request.setAttribute("campaigns", campaigns);

            Map<Integer, Integer> counts = new HashMap<>();
            Map<Integer, BigDecimal> totals = new HashMap<>();
            for (Campaign campaign : campaigns) {
                List<Contribution> contributions = contributionDAO.findByCampaign(campaign.getId());
                BigDecimal total = BigDecimal.ZERO;
                for (Contribution contribution : contributions) {
                    total = total.add(contribution.getAmount());
                }
                counts.put(campaign.getId(), contributions.size());
                totals.put(campaign.getId(), total);
            }
            request.setAttribute("contributionCount", counts);
            request.setAttribute("contributionTotal", totals);

        } catch (DataAccessException e) {
            request.setAttribute("error", e.getMessage());
        }
        request.getRequestDispatcher("/creator.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        String action = request.getParameter("action");
        try {
            if ("create".equals(action)) {
                createCampaign(request, user);
            } else if ("update".equals(action)) {
                postUpdate(request, user);
            }
        } catch (ValidationException e) {
            request.getSession().setAttribute("flashError", e.getMessage());
        } catch (DataAccessException e) {
            request.getSession().setAttribute("flashError", e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/creator");
    }

    private void createCampaign(HttpServletRequest request, User user)
            throws ValidationException, DataAccessException {
        String title = request.getParameter("title");
        Validator.requireText(title, "Title");
        String description = request.getParameter("description");
        Validator.requireText(description, "Description");
        BigDecimal goal = Validator.parseAmount(request.getParameter("goalAmount"), "Goal amount");

        campaignDAO.insert(new Campaign(title.trim(), description.trim(), goal, user.getEmail()));
        ActivityLogger.getInstance().log("Campaign created: " + title + " by " + user.getEmail());
        request.getSession().setAttribute("flash", "Campaign created. It is now waiting for admin approval.");
    }

    private void postUpdate(HttpServletRequest request, User user)
            throws ValidationException, DataAccessException {
        int id = Validator.parseId(request.getParameter("campaignId"), "Campaign ID");
        String message = request.getParameter("message");
        Validator.requireText(message, "Message");

        Campaign campaign = campaignDAO.findById(id);
        if (campaign == null || !campaign.getCreatorEmail().equalsIgnoreCase(user.getEmail())) {
            throw new ValidationException("Campaign not found or not yours.");
        }
        campaignDAO.addUpdate(id, message.trim());
        ActivityLogger.getInstance().log("Progress update posted on: " + campaign.getTitle());
        request.getSession().setAttribute("flash", "Progress update posted.");
    }
}
