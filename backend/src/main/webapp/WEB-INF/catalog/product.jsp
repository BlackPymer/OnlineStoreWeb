<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <title><c:out value="${product.name}"/></title>
</head>
<body>
<p>
    <a href="<c:url value='/catalog'/>">Каталог</a> /
    <a href="<c:url value='/catalog/${product.categoryId}'/>"><c:out value="${product.categoryName}"/></a>
</p>

<h1><c:out value="${product.name}"/></h1>
<p>Цена: <c:out value="${product.priceFormatted}"/></p>
<p>Категория: <c:out value="${product.categoryName}"/></p>
<p>
    Описание:
    <c:choose>
        <c:when test="${empty product.description}">описания нет</c:when>
        <c:otherwise><c:out value="${product.description}"/></c:otherwise>
    </c:choose>
</p>

<form method="post" action="<c:url value='/cart/add'/>" accept-charset="UTF-8">
    <input type="hidden" name="productId" value="${product.id}">
    <label>Количество:
        <input type="text" inputmode="numeric" name="quantity" value="1" size="4">
    </label>
    <button type="submit">в корзину</button>
</form>
</body>
</html>
