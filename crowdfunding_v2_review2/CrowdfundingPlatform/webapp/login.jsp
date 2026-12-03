<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CrowdFund - Login</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <div class="topbar">
        <div>
            <h1>CrowdFund</h1>
            <p class="tagline">Create campaigns, support causes, track progress</p>
        </div>
    </div>

    <div class="container">
        <div class="two-col">
            <div class="card">
                <h2>Login</h2>
                <%
                    String error = (String) request.getAttribute("error");
                    if (error != null) {
                %>
                <p class="message error"><%= error %></p>
                <%  } %>
                <%  if (request.getParameter("registered") != null) { %>
                <p class="message ok">Registration successful! You can now log in.</p>
                <%  } %>
                <form method="post" action="<%= request.getContextPath() %>/login">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" placeholder="you@example.com" required>

                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" placeholder="Your password" required>

                    <button type="submit">Login</button>
                </form>
                <p class="hint">Default admin: admin@crowd.com / admin123</p>
            </div>

            <div class="card">
                <h2>Register</h2>
                <form method="post" action="<%= request.getContextPath() %>/register">
                    <label for="name">Name</label>
                    <input type="text" id="name" name="name" placeholder="Your full name" required>

                    <label for="regEmail">Email</label>
                    <input type="email" id="regEmail" name="email" placeholder="you@example.com" required>

                    <label for="regPassword">Password</label>
                    <input type="password" id="regPassword" name="password" placeholder="At least 6 characters" required>

                    <label for="role">I am a</label>
                    <select id="role" name="role">
                        <option value="Creator">Campaign Creator</option>
                        <option value="Contributor">Contributor</option>
                    </select>

                    <button type="submit">Register</button>
                </form>
            </div>
        </div>
    </div>
</body>
</html>
