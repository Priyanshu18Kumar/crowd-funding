package com.crowdfund.tests;

import com.crowdfund.db.CampaignDAO;
import com.crowdfund.db.ContributionDAO;
import com.crowdfund.db.DatabaseInitializer;
import com.crowdfund.db.UserDAO;
import com.crowdfund.exception.DataAccessException;
import com.crowdfund.exception.ValidationException;
import com.crowdfund.model.Campaign;
import com.crowdfund.model.User;
import com.crowdfund.service.ContributionService;
import com.crowdfund.service.PasswordUtil;
import com.crowdfund.service.UserFactory;
import com.crowdfund.service.Validator;

import java.math.BigDecimal;

/**
 * A small automated test suite (no external framework needed).
 *
 * <p>Run it with the embedded database:</p>
 * <pre>
 *   java -cp "out:lib/*" -Ddb.url="jdbc:h2:mem:test;MODE=MySQL;DB_CLOSE_DELAY=-1" \
 *        -Ddb.user=sa -Ddb.password= com.crowdfund.tests.TestRunner
 * </pre>
 *
 * <p>It checks password hashing, input validation, BigDecimal money handling,
 * and that a contribution is written inside a transaction and rolled back
 * cleanly when something goes wrong.</p>
 */
public class TestRunner {

    private static int pass = 0;
    private static int fail = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            pass++;
            System.out.println("PASS  " + name);
        } else {
            fail++;
            System.out.println("FAIL  " + name);
        }
    }

    public static void main(String[] args) throws Exception {
        DatabaseInitializer.ensureSchema();

        // ---- 1. password hashing ----
        String hash = PasswordUtil.hash("secret123");
        check("hash is not the plain password", !hash.equals("secret123"));
        check("correct password verifies", PasswordUtil.verify("secret123", hash));
        check("wrong password is rejected", !PasswordUtil.verify("wrong", hash));
        check("same password hashes differently (random salt)",
                !PasswordUtil.hash("secret123").equals(hash));

        // ---- 2. validation ----
        check("valid amount accepted",
                Validator.parseAmount("100.50", "Amount").compareTo(new BigDecimal("100.50")) == 0);
        check("negative amount rejected", throwsValidation(() -> Validator.parseAmount("-5", "Amount")));
        check("three decimals rejected", throwsValidation(() -> Validator.parseAmount("1.234", "Amount")));
        check("bad email rejected", throwsValidation(() -> Validator.requireEmail("not-an-email")));

        // ---- 3. data set-up ----
        UserDAO userDAO = new UserDAO();
        CampaignDAO campaignDAO = new CampaignDAO();
        ContributionDAO contributionDAO = new ContributionDAO();
        ContributionService service = new ContributionService();

        userDAO.insert(UserFactory.create("Creator", 0, "Ravi", "ravi@x.com", PasswordUtil.hash("123456")));
        campaignDAO.insert(new Campaign("Save the School", "roof", new BigDecimal("50000.00"), "ravi@x.com"));
        int campaignId = campaignDAO.findByCreator("ravi@x.com").get(0).getId();

        Campaign campaign = campaignDAO.findById(campaignId);
        campaign.setStatus("APPROVED");
        campaignDAO.update(campaign);

        // ---- 4. contribution inside a transaction ----
        service.contribute(campaignId, "sita@x.com", new BigDecimal("10000.00"));
        Campaign after = campaignDAO.findById(campaignId);
        check("contribution row inserted", contributionDAO.findByCampaign(campaignId).size() == 1);
        check("campaign total updated",
                after.getRaisedAmount().compareTo(new BigDecimal("10000.00")) == 0);
        check("BigDecimal keeps exact value", after.getRaisedAmount().toPlainString().equals("10000.00"));

        // ---- 5. rollback: contributing to a campaign that is not approved ----
        campaignDAO.insert(new Campaign("Pending One", "x", new BigDecimal("100.00"), "ravi@x.com"));
        int pendingId = campaignDAO.findByCreator("ravi@x.com").get(1).getId();
        BigDecimal pendingBefore = campaignDAO.findById(pendingId).getRaisedAmount();

        boolean threw = false;
        try {
            service.contribute(pendingId, "sita@x.com", new BigDecimal("10.00"));
        } catch (DataAccessException e) {
            threw = true;
        }
        check("contribution to a pending campaign is rejected", threw);
        check("no contribution row was written", contributionDAO.findByCampaign(pendingId).isEmpty());
        check("pending campaign total unchanged",
                campaignDAO.findById(pendingId).getRaisedAmount().compareTo(pendingBefore) == 0);

        // ---- 6. rollback when the second step fails ----
        // An amount too big for DECIMAL(12,2) makes the INSERT fail. Both the
        // insert and the total update must be rolled back together.
        int rowsBefore = contributionDAO.findByCampaign(campaignId).size();
        BigDecimal raisedBefore = campaignDAO.findById(campaignId).getRaisedAmount();

        boolean failed = false;
        try {
            service.contribute(campaignId, "x@y.com", new BigDecimal("99999999999.99"));
        } catch (DataAccessException e) {
            failed = true;
        }
        check("oversized contribution fails", failed);
        check("rollback: no extra contribution row",
                contributionDAO.findByCampaign(campaignId).size() == rowsBefore);
        check("rollback: campaign total unchanged",
                campaignDAO.findById(campaignId).getRaisedAmount().compareTo(raisedBefore) == 0);

        // ---- 7. default admin is seeded with a hashed password ----
        User admin = userDAO.findByEmail("admin@crowd.com");
        check("default admin exists", admin != null);
        check("admin password is hashed and verifies",
                admin != null && PasswordUtil.verify("admin123", admin.getPassword()));

        System.out.println("\n" + pass + " passed, " + fail + " failed");
        System.exit(fail == 0 ? 0 : 1);
    }

    private interface Thrower {
        void run() throws ValidationException;
    }

    private static boolean throwsValidation(Thrower thrower) {
        try {
            thrower.run();
            return false;
        } catch (ValidationException e) {
            return true;
        }
    }
}
