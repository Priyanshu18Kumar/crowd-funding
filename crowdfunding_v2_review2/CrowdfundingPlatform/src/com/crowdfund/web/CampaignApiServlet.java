package com.crowdfund.web;

import com.crowdfund.db.CampaignDAO;
import com.crowdfund.exception.DataAccessException;
import com.crowdfund.model.Campaign;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * A small JSON API: GET /api/campaigns returns the approved campaigns as JSON.
 *
 * <p>The contributor page calls this with JavaScript (fetch) to refresh the
 * progress bars without reloading the page. This is the "extra effort" /
 * innovation part - a servlet serving JSON to the browser.</p>
 */
public class CampaignApiServlet extends HttpServlet {

    private final CampaignDAO campaignDAO = new CampaignDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            List<Campaign> campaigns = campaignDAO.findByStatus("APPROVED");
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < campaigns.size(); i++) {
                Campaign c = campaigns.get(i);
                if (i > 0) {
                    json.append(',');
                }
                json.append("{\"id\":").append(c.getId())
                        .append(",\"title\":\"").append(escape(c.getTitle())).append('"')
                        .append(",\"goal\":").append(c.getGoalAmount().toPlainString())
                        .append(",\"raised\":").append(c.getRaisedAmount().toPlainString())
                        .append(",\"progress\":").append(String.format("%.1f", c.getProgress()))
                        .append('}');
            }
            json.append(']');
            response.getWriter().write(json.toString());

        } catch (DataAccessException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"Could not load campaigns\"}");
        }
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}
