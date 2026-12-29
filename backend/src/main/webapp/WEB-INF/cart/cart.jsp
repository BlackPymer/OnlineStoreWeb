<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Корзина</title>
</head>
<body>
<h1>Корзина</h1>

<c:if test="${not empty flash}">
    <p class="flash"><c:out value="${flash}"/></p>
</c:if>

<c:if test="${not empty errors}">
    <ul class="errors">
        <c:forEach var="error" items="${errors}">
            <li><c:out value="${error}"/></li>
        </c:forEach>
    </ul>
</c:if>

<c:choose>
    <c:when test="${cartEmpty}">
        <p>корзина пуста</p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
            <tr>
                <th>Название</th>
                <th>Цена</th>
                <th>Количество</th>
                <th>Сумма</th>
                <th></th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${items}">
                <tr>
                    <td><c:out value="${item.name}"/></td>
                    <td><c:out value="${item.priceFormatted}"/></td>
                    <td>
                        <form method="post"
                              action="${pageContext.request.contextPath}/cart/update"
                              accept-charset="UTF-8" style="display:inline">
                            <input type="hidden" name="productId" value="${item.productId}">
                            <input type="text" inputmode="numeric" name="quantity"
                                   value="${item.quantity}" size="4">
                            <button type="submit">изменить</button>
                        </form>
                    </td>
                    <td><c:out value="${item.lineTotalFormatted}"/></td>
                    <td>
                        <form method="post"
                              action="${pageContext.request.contextPath}/cart/remove"
                              accept-charset="UTF-8" style="display:inline">
                            <input type="hidden" name="productId" value="${item.productId}">
                            <button type="submit">убрать</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>

        <p>Итого: <c:out value="${totalFormatted}"/></p>

        <h2>Оформление заказа</h2>
        <form method="post"
              action="${pageContext.request.contextPath}/checkout"
              accept-charset="UTF-8">
            <p>
                <label>Имя:
                    <input type="text" name="buyerName" maxlength="100"
                           value="${fn:escapeXml(form.buyerName)}">
                </label>
            </p>
            <p>
                <label>Email:
                    <input type="text" name="email"
                           value="${fn:escapeXml(form.email)}">
                </label>
            </p>
            <button type="submit">оформить</button>
        </form>
    </c:otherwise>
</c:choose>
</body>
</html>
