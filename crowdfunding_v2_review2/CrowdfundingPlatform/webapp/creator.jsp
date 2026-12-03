<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.math.BigDecimal, com.crowdfund.model.User, com.crowdfund.model.Campaign" %>
<%
    User creator = (User) session.getAttribute("user");
    List<Campaign> campaigns = (List<Campaign>) request.getAttribute("campaigns");
    Map<Integer, Integer> counts = (Map<Integer, Integer>) request.getAttribute("contributionCount");
    Map<Integer, BigDecimal> totals = (Map<Integer, BigDecimal>) request.getAttribute("contributionTotal");
    String error = (String) request.getAttribute("error");
    String flash = (String) session.getAttribute("flash");
    String flashError = (String) session.getAttribute("flashError");
    if (flash != null) session.removeAttribute("flash");
    if (flashError != null) session.removeAttribute("flashError");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CrowdFund - Creator Dashboard</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <div class="topbar">
        <h1>CrowdFund - Creator</h1>
        <div class="topbar-right">
            <span><%= creator.getName() %></span>
            <a class="btn small" href="<%= request.getContextPath() %>/logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <% if (error != null) { %><p class="message error"><%= error %></p><% } %>
        <% if (flashError != null) { %><p class="message error"><%= flashError %></p><% } %>
        <% if (flash != null) { %><p class="message ok"><%= flash %></p><% } %>

        <div class="card">
            <h2>Create a Campaign</h2>
            <form method="post" action="<%= request.getContextPath() %>/creator">
                <input type="hidden" name="action" value="create">
                <label for="title">Title</label>
                <input type="text" id="title" name="title" placeholder="e.g. Save the School" required>

                <label for="description">Description</label>
                <input type="text" id="description" name="description" placeholder="What is this campaign for?" required>

                <label for="goalAmount">Goal amount</label>
                <input type="number" id="goalAmount" name="goalAmount" min="1" step="0.01" placeholder="50000.00" required>

                <button type="submit">Create Campaign</button>
            </form>
        </div>

        <div class="card">
            <h2>My Campaigns</h2>
            <% if (campaigns.isEmpty()) { %>
            <p class="muted">You have not created any campaigns yet.</p>
            <% } else { %>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>ID</th><th>Title</th><th>Goal</th><th>Raised</th><th>Progress</th><th>Status</th></tr></thead>
                    <tbody>
                    <% for (Campaign c : campaigns) { %>
                    <tr>
                        <td><%= c.getId() %></td>
                        <td><%= c.getTitle() %></td>
                        <td><%= c.getGoalAmount().toPlainString() %></td>
                        <td><%= c.getRaisedAmount().toPlainString() %></td>
                        <td><%= String.format("%.1f", c.getProgress()) %>%</td>
                        <td><span class="badge <%= c.getStatus().toLowerCase() %>"><%= c.getStatus() %></span></td>
                    </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
            <% } %>
        </div>

        <div class="card">
            <h2>Post a Progress Update</h2>
            <form method="post" action="<%= request.getContextPath() %>/creator">
                <input type="hidden" name="action" value="update">
                <label for="campaignId">Campaign ID</label>
                <input type="number" id="campaignId" name="campaignId" min="1" placeholder="1" required>

                <label for="message">Message</label>
                <input type="text" id="message" name="message" placeholder="e.g. Half the roof is fixed" required>

                <button type="submit">Post update</button>
            </form>
        </div>

        <div class="card">
            <h2>Campaign Analytics</h2>
            <% if (campaigns.isEmpty()) { %><p class="muted">No campaigns yet.</p><% } %>
            <% for (Campaign c : campaigns) { %>
            <div class="analytic">
                <h4><%= c.getTitle() %>
                    <span class="badge <%= c.getStatus().toLowerCase() %>"><%= c.getStatus() %></span></h4>
                <p>Contributors: <strong><%= counts.get(c.getId()) %></strong></p>
                <p>Total raised: <strong><%= totals.get(c.getId()).toPlainString() %></strong>
                    of <%= c.getGoalAmount().toPlainString() %></p>
                <div class="progress">
                    <div class="bar" style="width:<%= String.format("%.1f", c.getProgress()) %>%"></div>
                </div>
            </div>
            <% } %>
        </div>
    </div>
</body>
</html>
