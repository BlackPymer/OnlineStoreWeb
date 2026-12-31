<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Заказы — админка" scope="request"/>
<c:set var="activeNav" value="admin" scope="request"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page-container">
    <nav class="breadcrumbs" aria-label="Хлебные крошки">
        <a href="<c:url value='/catalog'/>">Каталог</a>
        <span aria-hidden="true">/</span>
        <a href="<c:url value='/admin/products'/>">Админка</a>
        <span aria-hidden="true">/</span>
        <span>Заказы</span>
    </nav>

    <header class="admin-head">
        <div>
            <span class="eyebrow">Админка</span>
            <h1>Заказы</h1>
            <p>Все заказы магазина. Новые — сверху. Состав и суммы хранятся в снимке заказа.</p>
        </div>
        <div class="admin-head__actions">
            <a class="btn btn--ghost" href="<c:url value='/admin/products'/>">← К товарам</a>
        </div>
    </header>

    <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

    <c:choose>
        <c:when test="${empty orderList.orders}">
            <div class="empty-state">
                <div class="empty-state__icon" aria-hidden="true">🧾</div>
                <h2>Заказов пока нет</h2>
                <p>Как только покупатель оформит заказ, он появится здесь.</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="orders-list">
                <c:forEach var="order" items="${orderList.orders}">
                    <article class="admin-order">
                        <header class="admin-order__head">
                            <div>
                                <span class="eyebrow">Заказ</span>
                                <h2>№<c:out value="${order.id}"/></h2>
                            </div>
                            <div class="admin-order__date"><c:out value="${order.createdAtFormatted}"/></div>
                        </header>

                        <div class="admin-order__buyer">
                            <div><span class="label">Покупатель</span><strong><c:out value="${order.buyerName}"/></strong></div>
                            <div><span class="label">Email</span><strong><c:out value="${order.buyerEmail}"/></strong></div>
                        </div>

                        <div class="admin-order__items">
                            <c:forEach var="item" items="${order.items}">
                                <div class="order-line">
                                    <div class="order-line__name">
                                        <strong><c:out value="${item.productName}"/></strong>
                                        <span>× <c:out value="${item.quantity}"/> по <c:out value="${item.priceFormatted}"/></span>
                                    </div>
                                    <div class="order-line__sum"><c:out value="${item.lineTotalFormatted}"/></div>
                                </div>
                            </c:forEach>
                        </div>

                        <footer class="admin-order__total">
                            <span>Итого по заказу</span>
                            <strong><c:out value="${order.totalFormatted}"/></strong>
                        </footer>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
