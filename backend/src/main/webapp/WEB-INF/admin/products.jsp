<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Товары — админка" scope="request"/>
<c:set var="activeNav" value="admin" scope="request"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page-container">
    <nav class="breadcrumbs" aria-label="Хлебные крошки">
        <a href="<c:url value='/catalog'/>">Каталог</a>
        <span aria-hidden="true">/</span>
        <span>Админка</span>
    </nav>

    <header class="admin-head">
        <div>
            <span class="eyebrow">Админка</span>
            <h1>Товары</h1>
            <p>Управляйте витриной: добавляйте новинки, меняйте цены и описания.</p>
        </div>
        <div class="admin-head__actions">
            <a class="btn btn--ghost" href="<c:url value='/admin/orders'/>">Заказы</a>
            <a class="btn btn--primary" href="<c:url value='/admin/products/new'/>">+ Добавить товар</a>
        </div>
    </header>

    <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

    <c:choose>
        <c:when test="${empty products}">
            <div class="empty-state">
                <div class="empty-state__icon" aria-hidden="true">📦</div>
                <h2>Товаров пока нет</h2>
                <p>Добавьте первый товар — он сразу появится в каталоге.</p>
                <a class="btn btn--primary" href="<c:url value='/admin/products/new'/>">Добавить товар</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-card">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>Товар</th>
                        <th>Категория</th>
                        <th class="text-right">Цена</th>
                        <th class="text-right">Действия</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="product" items="${products}">
                        <tr>
                            <td>
                                <div class="table-product">
                                    <span class="table-product__mark" aria-hidden="true"></span>
                                    <div>
                                        <strong><c:out value="${product.name}"/></strong>
                                        <c:if test="${not empty product.description}">
                                            <span class="table-product__desc"><c:out value="${product.description}"/></span>
                                        </c:if>
                                    </div>
                                </div>
                            </td>
                            <td><span class="pill"><c:out value="${product.categoryName}"/></span></td>
                            <td class="text-right"><strong><c:out value="${product.priceFormatted}"/></strong></td>
                            <td class="text-right">
                                <div class="table-actions">
                                    <c:url var="editUrl" value="/admin/products/edit">
                                        <c:param name="id" value="${product.id}"/>
                                    </c:url>
                                    <a class="btn btn--small btn--ghost" href="${editUrl}">Править</a>
                                    <form method="post" action="<c:url value='/admin/products/delete'/>" accept-charset="UTF-8"
                                          data-confirm="Удалить товар? Это действие нельзя отменить.">
                                        <input type="hidden" name="id" value="${product.id}">
                                        <button class="btn btn--small btn--danger" type="submit">Удалить</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
