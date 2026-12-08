<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Erreur base de données</title>
</head>
<body>
    <h2>Problème d'accès à la base de données</h2>
    <p>Une erreur est survenue lors de la communication avec la base de données. Veuillez réessayer plus tard.</p>
    <p>
        <a href="${pageContext.request.contextPath}/produits">Retour à la liste des produits</a>
    </p>
</body>
</html>