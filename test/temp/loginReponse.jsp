<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login Employe</title>
</head>
<body>
    <h1>Login Employe</h1>
    <p><strong>Id Utilisateur : </strong><%= request.getSession().getAttribute("idUtilisateur") %></p>
    <p><strong>Nom : </strong> ${nom}</p>
    <p><strong>Mot de passe : </strong> ${motDePasse}</p>
    <form action="<%= request.getContextPath() %>/deconnexion" method="get">
        <input type="submit" value="Deconnexion">
    </form>
</body>
</html>
