<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <title>Товары категории</title>
</head>
<body>
<p><a href="<c:url value='/catalog'/>">Каталог</a></p>
<h1>Товары категории</h1>

<c:choose>
    <c:when test="${empty products}">
        <p>в этой категории пока нет товаров</p>
    </c:when>
    <c:otherwise>
        <ul>
            <c:forEach var="product" items="${products}">
                <c:url var="productUrl" value="/catalog/${categoryId}">
                    <c:param name="productId" value="${product.id}"/>
                </c:url>
                <li>
                    <a href="${productUrl}"><c:out value="${product.name}"/></a>
                    — <c:out value="${product.priceFormatted}"/>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>
</body>
</html>
