<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login Form</title>
</head>
<body>
    <h2>Login</h2>
    <form action="<%= request.getContextPath() %>/login" method="post">
        <p>Nom:<input type="text" id="anarana" name="anarana" required></p>
        <p>Mot De Passe:<input type="password" id="motDePasse" name="motDePasse" required></p>
        <input type="submit" value="Login">
    </form>
</body>
</html>