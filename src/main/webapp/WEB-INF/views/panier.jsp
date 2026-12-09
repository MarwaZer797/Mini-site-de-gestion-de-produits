<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Mon Panier</title>
</head>
<body>
<h1>Mon Panier</h1>

<c:if test="${not empty sessionScope.flash}">
    <p style="color: red; font-weight: bold;">${sessionScope.flash}</p>
    <c:remove var="flash" scope="session" />
</c:if>

<p><a href="${pageContext.request.contextPath}/produits">Retour au catalogue</a></p>

<c:choose>
    <c:when test="${empty lignes}">
        <p>Votre panier est vide.</p>
    </c:when>
    <c:otherwise>
        <table border="1" cellpadding="6">
            <thead>
                <tr>
                    <th>Produit</th>
                    <th>Prix unitaire</th>
                    <th>Quantité</th>
                    <th>Sous-total</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="ligne" items="${lignes}">
                    <tr>
                        <td>${ligne.produit.nom}</td>
                        <td>${ligne.produit.prix} DH</td>
                        <td>${ligne.quantite}</td>
                        <td>${ligne.sousTotal} DH</td>
                        <td>
                            <form action="${pageContext.request.contextPath}/panier" method="post" style="display:inline;">
                                <input type="hidden" name="action" value="retirer" />
                                <input type="hidden" name="produitId" value="${ligne.produit.id}" />
                                <button type="submit">Retirer</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <h3>Total : ${total} DH</h3>

        <form action="${pageContext.request.contextPath}/panier" method="post">
            <input type="hidden" name="action" value="commander" />
            <button type="submit">Commander</button>
        </form>
    </c:otherwise>
</c:choose>
</body>
</html>