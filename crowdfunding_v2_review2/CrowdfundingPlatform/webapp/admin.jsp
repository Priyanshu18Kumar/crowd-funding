<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, com.crowdfund.model.User, com.crowdfund.model.Campaign" %>
<%
    User admin = (User) session.getAttribute("user");
    List<User> users = (List<User>) request.getAttribute("users");
    List<Campaign> campaigns = (List<Campaign>) request.getAttribute("campaigns");
    Map<String, String> settings = (Map<String, String>) request.getAttribute("settings");
    List<String> activity = (List<String>) request.getAttribute("activity");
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
    <title>CrowdFund - Admin Dashboard</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <div class="topbar">
        <h1>CrowdFund - Admin</h1>
        <div class="topbar-right">
            <span><%= admin.getName() %></span>
            <a class="btn small" href="<%= request.getContextPath() %>/logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <% if (error != null) { %><p class="message error"><%= error %></p><% } %>
        <% if (flashError != null) { %><p class="message error"><%= flashError %></p><% } %>
        <% if (flash != null) { %><p class="message ok"><%= flash %></p><% } %>

        <div class="card">
            <h2>User Management</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th></th></tr></thead>
                    <tbody>
                    <% for (User u : users) { %>
                    <tr>
                        <td><%= u.getId() %></td>
                        <td><%= u.getName() %></td>
                        <td><%= u.getEmail() %></td>
                        <td><%= u.getRole() %></td>
                        <td>
                            <form method="post" action="<%= request.getContextPath() %>/admin" class="inline">
                                <input type="hidden" name="action" value="deleteUser">
                                <input type="hidden" name="id" value="<%= u.getId() %>">
                                <button class="small danger" type="submit">Delete</button>
                            </form>
                        </td>
                    </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>

            <h3>Add a user</h3>
            <form method="post" action="<%= request.getContextPath() %>/admin" class="inline-form">
                <input type="hidden" name="action" value="addUser">
                <input type="text" name="name" placeholder="Name" required>
                <input type="email" name="email" placeholder="Email" required>
                <input type="password" name="password" placeholder="Password" required>
                <select name="role">
                    <option value="Admin">Admin</option>
                    <option value="Creator">Creator</option>
                    <option value="Contributor">Contributor</option>
                </select>
                <button class="small" type="submit">Add</button>
            </form>
        </div>

        <div class="card">
            <h2>Campaign Management</h2>
            <% if (campaigns.isEmpty()) { %>
            <p class="muted">No campaigns have been created yet.</p>
            <% } else { %>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>ID</th><th>Title</th><th>Goal</th><th>Raised</th><th>Status</th><th></th></tr></thead>
                    <tbody>
                    <% for (Campaign c : campaigns) { %>
                    <tr>
                        <td><%= c.getId() %></td>
                        <td><%= c.getTitle() %></td>
                        <td><%= c.getGoalAmount().toPlainString() %></td>
                        <td><%= c.getRaisedAmount().toPlainString() %></td>
                        <td><span class="badge <%= c.getStatus().toLowerCase() %>"><%= c.getStatus() %></span></td>
                        <td>
                            <% if ("PENDING".equals(c.getStatus())) { %>
                            <form method="post" action="<%= request.getContextPath() %>/admin" class="inline">
                                <input type="hidden" name="action" value="approve">
                                <input type="hidden" name="id" value="<%= c.getId() %>">
                                <button class="small" type="submit">Approve</button>
                            </form>
                            <form method="post" action="<%= request.getContextPath() %>/admin" class="inline">
                                <input type="hidden" name="action" value="reject">
                                <input type="hidden" name="id" value="<%= c.getId() %>">
                                <button class="small danger" type="submit">Reject</button>
                            </form>
                            <% } else { %><span class="muted">-</span><% } %>
                        </td>
                    </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
            <% } %>
        </div>

        <div class="card">
            <h2>System Settings</h2>
            <form method="post" action="<%= request.getContextPath() %>/admin">
                <input type="hidden" name="action" value="saveSettings">
                <% for (Map.Entry<String, String> entry : settings.entrySet()) { %>
                <div class="setting-row">
                    <label><%= entry.getKey() %></label>
                    <input type="text" name="setting_<%= entry.getKey() %>" value="<%= entry.getValue() %>">
                </div>
                <% } %>
                <button class="small" type="submit">Save settings</button>
            </form>
        </div>

        <div class="card">
            <h2>Activity Monitoring</h2>
            <% if (activity.isEmpty()) { %>
            <p class="muted">No activity yet.</p>
            <% } else { %>
            <ol>
                <% for (String line : activity) { %><li><%= line %></li><% } %>
            </ol>
            <% } %>
        </div>
    </div>
</body>
</html>
