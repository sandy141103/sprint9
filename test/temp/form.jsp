<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Document</title>
</head>
<body>
    <div class="container">
        
        <form action="<%= request.getContextPath() %>/saveFile" method="POST">
            <p>Fichier</p>
            <input type="file" name="file">
            <button type="submit">Valider</button>
        </form>
    </div>
</body>
</html>