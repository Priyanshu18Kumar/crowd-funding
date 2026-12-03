package com.crowdfund.service;

import com.crowdfund.db.CampaignDAO;
import com.crowdfund.db.ContributionDAO;
import com.crowdfund.db.DBConnection;
import com.crowdfund.exception.DataAccessException;
import com.crowdfund.model.Campaign;
import com.crowdfund.model.Contribution;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Handles the "contribute to a campaign" business operation inside a single
 * database TRANSACTION.
 *
 * <p>Two things must happen together: the contribution row is inserted, and the
 * campaign's raised total is increased. If either step fails, both are rolled
 * back, so the numbers can never disagree. This directly addresses the review
 * comment about JDBC transaction management.</p>
 */
public class ContributionService {

    private final CampaignDAO campaignDAO = new CampaignDAO();
    private final ContributionDAO contributionDAO = new ContributionDAO();

    public void contribute(int campaignId, String contributorEmail, BigDecimal amount)
            throws DataAccessException {

        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            connection.setAutoCommit(false); // start a transaction

            Campaign campaign = campaignDAO.findById(connection, campaignId);
            if (campaign == null || !"APPROVED".equals(campaign.getStatus())) {
                connection.rollback();
                throw new DataAccessException("Campaign not found or not open for contribution.");
            }

            Contribution contribution = new Contribution(0, campaignId, campaign.getTitle(),
                    contributorEmail, amount, LocalDate.now().toString());

            contributionDAO.insert(connection, contribution);      // step 1
            campaignDAO.addRaisedAmount(connection, campaignId, amount); // step 2

            connection.commit(); // both steps succeeded

        } catch (SQLException e) {
            rollbackQuietly(connection);
            throw new DataAccessException("Could not process contribution: " + e.getMessage(), e);
        } catch (DataAccessException e) {
            rollbackQuietly(connection);
            throw e;
        } finally {
            closeQuietly(connection);
        }
    }

    private void rollbackQuietly(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException ignored) {
                // nothing more we can do
            }
        }
    }

    private void closeQuietly(Connection connection) {
        if (connection != null) {
            try {
                connection.setAutoCommit(true);
                connection.close();
            } catch (SQLException ignored) {
                // nothing more we can do
            }
        }
    }
}
