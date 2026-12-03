<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.math.BigDecimal, com.crowdfund.model.User, com.crowdfund.model.Campaign, com.crowdfund.model.Contribution" %>
<%
    User contributor = (User) session.getAttribute("user");
    List<Campaign> campaigns = (List<Campaign>) request.getAttribute("campaigns");
    List<Contribution> contributions = (List<Contribution>) request.getAttribute("contributions");
    BigDecimal total = (BigDecimal) request.getAttribute("total");
    List<String> updates = (List<String>) request.getAttribute("updates");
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
    <title>CrowdFund - Contributor Dashboard</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <div class="topbar">
        <h1>CrowdFund - Contributor</h1>
        <div class="topbar-right">
            <span><%= contributor.getName() %></span>
            <a class="btn small" href="<%= request.getContextPath() %>/logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <% if (error != null) { %><p class="message error"><%= error %></p><% } %>
        <% if (flashError != null) { %><p class="message error"><%= flashError %></p><% } %>
        <% if (flash != null) { %><p class="message ok"><%= flash %></p><% } %>

        <div class="card">
            <h2>Campaigns Open for Contribution</h2>
            <p class="hint">Progress updates automatically every few seconds.</p>
            <% if (campaigns.isEmpty()) { %><p class="muted">No campaigns are open right now.</p><% } %>
            <% for (Campaign c : campaigns) { %>
            <div class="analytic" data-campaign-id="<%= c.getId() %>">
                <h4><%= c.getTitle() %></h4>
                <p><%= c.getDescription() %></p>
                <p>Goal: <%= c.getGoalAmount().toPlainString() %> |
                    Raised: <strong id="raised-<%= c.getId() %>"><%= c.getRaisedAmount().toPlainString() %></strong></p>
                <div class="progress">
                    <div class="bar" id="bar-<%= c.getId() %>" style="width:<%= String.format("%.1f", c.getProgress()) %>%"></div>
                </div>
                <form method="post" action="<%= request.getContextPath() %>/contributor" class="inline-form">
                    <input type="hidden" name="action" value="contribute">
                    <input type="hidden" name="campaignId" value="<%= c.getId() %>">
                    <input type="number" name="amount" placeholder="Amount" min="0.01" step="0.01" required>
                    <button class="small" type="submit">Contribute</button>
                </form>
            </div>
            <% } %>
        </div>

        <div class="card">
            <h2>My Contributions</h2>
            <% if (contributions.isEmpty()) { %>
            <p class="muted">You have not contributed to any campaign yet.</p>
            <% } else { %>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Campaign</th><th>Amount</th><th>Date</th></tr></thead>
                    <tbody>
                    <% for (Contribution con : contributions) { %>
                    <tr>
                        <td><%= con.getCampaignTitle() %></td>
                        <td><%= con.getAmount().toPlainString() %></td>
                        <td><%= con.getDate() %></td>
                    </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
            <% } %>
            <p>Total contributed: <strong><%= total.toPlainString() %></strong></p>
        </div>

        <div class="card">
            <h2>Campaign Updates</h2>
            <% if (updates.isEmpty()) { %><p class="muted">No campaign updates yet.</p><% } %>
            <% for (String line : updates) { %><p><%= line %></p><% } %>
        </div>

        <div class="card">
            <h2>Manage Profile</h2>
            <form method="post" action="<%= request.getContextPath() %>/contributor">
                <input type="hidden" name="action" value="profile">
                <label for="name">Name</label>
                <input type="text" id="name" name="name" value="<%= contributor.getName() %>" required>

                <label for="email">Email</label>
                <input type="email" id="email" name="email" value="<%= contributor.getEmail() %>" required>

                <button type="submit">Save</button>
            </form>
        </div>
    </div>

    <script>
        // Refresh the campaign progress bars from the JSON API every 5 seconds.
        async function refreshProgress() {
            try {
                const res = await fetch('<%= request.getContextPath() %>/api/campaigns');
                if (!res.ok) return;
                const campaigns = await res.json();
                for (const c of campaigns) {
                    const bar = document.getElementById('bar-' + c.id);
                    const raised = document.getElementById('raised-' + c.id);
                    if (bar) bar.style.width = c.progress + '%';
                    if (raised) raised.textContent = Number(c.raised).toFixed(2);
                }
            } catch (e) {
                // network hiccup - just try again next time
            }
        }
        setInterval(refreshProgress, 5000);
    </script>
</body>
</html>
