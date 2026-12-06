<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Produits</title></head>
<body>
<h1>Produits</h1>

<c:if test="${not empty sessionScope.flash}">
  <p style="color:green"><c:out value="${sessionScope.flash}"/></p>
  <c:remove var="flash" scope="session"/>
</c:if>

<form method="get" action="${ctx}/produits">
  <input type="text" name="q" value="<c:out value='${q}'/>" placeholder="Rechercher par nom">
  <select name="tri">
    <option value="nom"       ${tri == 'nom'       ? 'selected' : ''}>Nom</option>
    <option value="prix"      ${tri == 'prix'      ? 'selected' : ''}>Prix croissant</option>
    <option value="prix_desc" ${tri == 'prix_desc' ? 'selected' : ''}>Prix décroissant</option>
    <option value="stock"     ${tri == 'stock'     ? 'selected' : ''}>Stock</option>
  </select>
  <button type="submit">Rechercher</button>
</form>

<p><a href="${ctx}/produits?action=new">Nouveau produit</a></p>

<table border="1" cellpadding="6">
  <tr><th>ID</th><th>Nom</th><th>Description</th><th>Prix</th><th>Stock</th><th>Actions</th></tr>
  <c:forEach var="p" items="${produits}">
    <tr>
      <td>${p.id}</td>
      <td><c:out value="${p.nom}"/></td>
      <td><c:out value="${p.description}"/></td>
      <td><fmt:formatNumber value="${p.prix}" minFractionDigits="2" maxFractionDigits="2"/></td>
      <td>${p.stock}</td>
      <td>
        <a href="${ctx}/produits?action=edit&id=${p.id}">Modifier</a>
        <form method="post" action="${ctx}/produits?action=delete" style="display:inline">
          <input type="hidden" name="id" value="${p.id}">
          <button type="submit" onclick="return confirm('Supprimer ?')">Supprimer</button>
        </form>
      </td>
    </tr>
  </c:forEach>
</table>
<c:if test="${empty produits}"><p>Aucun produit.</p></c:if>
</body>
</html>