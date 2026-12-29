<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <title>Каталог</title>
</head>
<body>
<h1>Каталог</h1>

<c:choose>
    <c:when test="${empty categories}">
        <p>категорий пока нет</p>
    </c:when>
    <c:otherwise>
        <ul>
            <c:forEach var="category" items="${categories}">
                <li>
                    <a href="<c:url value='/catalog/${category.id}'/>">
                        <c:out value="${category.name}"/>
                    </a>
                    — <c:out value="${category.productsCount}"/> товаров
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>
</body>
</html>
