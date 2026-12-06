<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Produit</title></head>
<body>
<h1>${empty produit.id ? 'Nouveau produit' : 'Modifier le produit'}</h1>

<form method="post" action="${ctx}/produits">
  <c:if test="${not empty produit.id}">
    <input type="hidden" name="id" value="${produit.id}">
  </c:if>

  <p>Nom : <input type="text" name="nom" value="<c:out value='${produit.nom}'/>">
     <span style="color:red">${erreurs.nom}</span></p>
  <p>Description : <input type="text" name="description" value="<c:out value='${produit.description}'/>">
     <span style="color:red">${erreurs.description}</span></p>
  <p>Prix : <input type="text" name="prix" value="<c:out value='${produit.prix}'/>">
     <span style="color:red">${erreurs.prix}</span></p>
  <p>Stock : <input type="text" name="stock" value="<c:out value='${produit.stock}'/>">
     <span style="color:red">${erreurs.stock}</span></p>

  <button type="submit">Enregistrer</button>
  <a href="${ctx}/produits">Annuler</a>
</form>
</body>
</html>