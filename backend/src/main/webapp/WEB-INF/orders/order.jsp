<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Заказ №${orderId}" scope="request"/>
<c:set var="activeNav" value="catalog" scope="request"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page-container">
    <nav class="breadcrumbs" aria-label="Хлебные крошки">
        <a href="<c:url value='/catalog'/>">Каталог</a>
        <span aria-hidden="true">/</span>
        <span>Заказ №<c:out value="${orderId}"/></span>
    </nav>

    <section class="order-success">
        <div class="order-success__icon" aria-hidden="true">✓</div>
        <span class="eyebrow">Заказ оформлен</span>
        <h1>Спасибо! Заказ №<c:out value="${orderId}"/></h1>
        <p class="order-success__meta">от <c:out value="${createdAtFormatted}"/></p>

        <div class="order-card">
            <div class="order-card__buyer">
                <div>
                    <span class="label">Покупатель</span>
                    <strong><c:out value="${buyerName}"/></strong>
                </div>
                <div>
                    <span class="label">Email</span>
                    <strong><c:out value="${buyerEmail}"/></strong>
                </div>
            </div>

            <div class="order-card__items">
                <c:forEach var="item" items="${items}">
                    <div class="order-line">
                        <div class="order-line__name">
                            <strong><c:out value="${item.productName}"/></strong>
                            <span>× <c:out value="${item.quantity}"/> по <c:out value="${item.priceFormatted}"/></span>
                        </div>
                        <div class="order-line__sum"><c:out value="${item.lineTotalFormatted}"/></div>
                    </div>
                </c:forEach>
            </div>

            <div class="order-card__total">
                <span>Итого</span>
                <strong><c:out value="${totalFormatted}"/></strong>
            </div>
        </div>

        <div class="order-success__actions">
            <a class="btn btn--primary btn--large" href="<c:url value='/catalog'/>">Продолжить покупки <span aria-hidden="true">→</span></a>
            <a class="btn btn--ghost btn--large" href="<c:url value='/cart'/>">Открыть корзину</a>
        </div>
    </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
