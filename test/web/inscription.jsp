<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Inscription Form</title>
    <style>
        .error {
            color: red;
            font-size: 0.9em;
        }
    </style>
</head>
<body>
    <h2>Inscription</h2>
    <form action="<%= request.getContextPath() %>/inscrire" method="post">

        <label for="emp.nom">Nom:</label><br>
        <input type="text" id="emp.nom" name="emp.nom" value="<%= request.getParameter("emp.nom") != null ? request.getParameter("emp.nom") : "" %>"><br>
        <span class="error"><%= request.getAttribute("error_emp.nom") != null ? request.getAttribute("error_emp.nom") : "" %></span><br><br>

        <label for="emp.prenom">Prenom:</label><br>
        <input type="text" id="emp.prenom" name="emp.prenom" value="<%= request.getParameter("emp.prenom") != null ? request.getParameter("emp.prenom") : "" %>"><br>
        <span class="error"><%= request.getAttribute("error_emp.prenom") != null ? request.getAttribute("error_emp.prenom") : "" %></span><br><br>

        <label for="emp.age">Age:</label><br>
        <input type="text" id="emp.age" name="emp.age" value="<%= request.getParameter("emp.age") != null ? request.getParameter("emp.age") : "" %>"><br>
        <span class="error"><%= request.getAttribute("error_emp.age") != null ? request.getAttribute("error_emp.age") : "" %></span><br><br>

        <label for="emp.dtn">Naissance:</label><br>
        <input type="text" id="emp.dtn" name="emp.dtn" value="<%= request.getParameter("emp.dtn") != null ? request.getParameter("emp.dtn") : "" %>"><br>
        <span class="error"><%= request.getAttribute("error_emp.dtn") != null ? request.getAttribute("error_emp.dtn") : "" %></span><br><br>

        <label for="emp.email">Email:</label><br>
        <input type="text" id="emp.email" name="emp.email" value="<%= request.getParameter("emp.email") != null ? request.getParameter("emp.email") : "" %>"><br>
        <span class="error"><%= request.getAttribute("error_emp.email") != null ? request.getAttribute("error_emp.email") : "" %></span><br><br>

        <label for="emp.dateEntree">Date Entree:</label><br>
        <input type="text" id="emp.dateEntree" name="emp.dateEntree" value="<%= request.getParameter("emp.dateEntree") != null ? request.getParameter("emp.dateEntree") : "" %>"><br>
        <span class="error"><%= request.getAttribute("error_emp.dateEntree") != null ? request.getAttribute("error_emp.dateEntree") : "" %></span><br><br>

        <label for="ville.nom">Ville:</label><br>
        <input type="text" id="ville.nom" name="ville.nom" value="<%= request.getParameter("ville.nom") != null ? request.getParameter("ville.nom") : "" %>"><br>
        <span class="error"><%= request.getAttribute("error_ville.nom") != null ? request.getAttribute("error_ville.nom") : "" %></span><br><br>

        <label for="ville.district">District:</label><br>
        <input type="text" id="ville.district" name="ville.district" value="<%= request.getParameter("ville.district") != null ? request.getParameter("ville.district") : "" %>"><br>
        <span class="error"><%= request.getAttribute("error_ville.district") != null ? request.getAttribute("error_ville.district") : "" %></span><br><br>

        <input type="submit" value="Inscrire">
    </form>
</body>
</html>
