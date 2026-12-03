package com.crowdfund.model;

import java.math.BigDecimal;

/**
 * A fundraising campaign.
 *
 * <p>Money is stored as {@link BigDecimal}, not {@code double}, so that amounts
 * never pick up rounding errors (0.1 + 0.2 problems). This was one of the
 * improvements requested in the review.</p>
 */
public class Campaign {

    private int id;
    private String title;
    private String description;
    private BigDecimal goalAmount;
    private BigDecimal raisedAmount;
    private String creatorEmail;
    private String status; // PENDING, APPROVED or REJECTED

    public Campaign(int id, String title, String description, BigDecimal goalAmount,
                    BigDecimal raisedAmount, String creatorEmail, String status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.goalAmount = goalAmount == null ? BigDecimal.ZERO : goalAmount;
        this.raisedAmount = raisedAmount == null ? BigDecimal.ZERO : raisedAmount;
        this.creatorEmail = creatorEmail;
        this.status = status;
    }

    /** Convenience constructor for a brand new campaign. */
    public Campaign(String title, String description, BigDecimal goalAmount, String creatorEmail) {
        this(0, title, description, goalAmount, BigDecimal.ZERO, creatorEmail, "PENDING");
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public BigDecimal getGoalAmount() { return goalAmount; }
    public BigDecimal getRaisedAmount() { return raisedAmount; }
    public String getCreatorEmail() { return creatorEmail; }
    public String getStatus() { return status; }

    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setGoalAmount(BigDecimal goalAmount) { this.goalAmount = goalAmount; }
    public void setRaisedAmount(BigDecimal raisedAmount) { this.raisedAmount = raisedAmount; }
    public void setStatus(String status) { this.status = status; }

    /** Progress as a percentage between 0 and 100. */
    public double getProgress() {
        if (goalAmount == null || goalAmount.signum() <= 0) {
            return 0;
        }
        double percent = raisedAmount.doubleValue() / goalAmount.doubleValue() * 100.0;
        return percent > 100 ? 100 : percent;
    }

    @Override
    public String toString() {
        return title + " (" + status + ")";
    }
}
