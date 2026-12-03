<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CrowdFund - Something went wrong</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <div class="topbar">
        <h1>CrowdFund</h1>
    </div>
    <div class="container">
        <div class="card">
            <h2>Something went wrong</h2>
            <p>Sorry, the page could not be loaded. Please go back and try again.</p>
            <p class="muted">If this keeps happening, check that the database is running.</p>
            <a class="btn" href="<%= request.getContextPath() %>/login">Back to login</a>
        </div>
    </div>
</body>
</html>
