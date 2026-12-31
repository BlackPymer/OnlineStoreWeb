<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${product.name}" scope="request"/>
<c:set var="activeNav" value="catalog" scope="request"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page-container">
    <nav class="breadcrumbs" aria-label="Хлебные крошки">
        <a href="<c:url value='/catalog'/>">Каталог</a>
        <span aria-hidden="true">/</span>
        <a href="<c:url value='/catalog/${product.categoryId}'/>"><c:out value="${product.categoryName}"/></a>
        <span aria-hidden="true">/</span>
        <span><c:out value="${product.name}"/></span>
    </nav>

    <article class="product-detail">
        <div class="product-detail__visual" aria-hidden="true">
            <span class="product-detail__category"><c:out value="${product.categoryName}"/></span>
            <div class="product-detail__shape">
                <span class="product-detail__keys"></span>
            </div>
            <span class="product-detail__note">Клава и Мышь · подобрано с любовью</span>
        </div>

        <div class="product-detail__info">
            <span class="eyebrow"><c:out value="${product.categoryName}"/></span>
            <h1><c:out value="${product.name}"/></h1>
            <p class="product-detail__price"><c:out value="${product.priceFormatted}"/></p>
            <div class="product-detail__availability">
                <span class="dot" aria-hidden="true"></span> В наличии в каталоге
            </div>

            <div class="product-detail__description">
                <h2>Описание</h2>
                <c:choose>
                    <c:when test="${empty product.description}">
                        <p class="muted">описания нет</p>
                    </c:when>
                    <c:otherwise>
                        <p><c:out value="${product.description}"/></p>
                    </c:otherwise>
                </c:choose>
            </div>

            <form class="add-to-cart" method="post" action="<c:url value='/cart/add'/>" accept-charset="UTF-8">
                <input type="hidden" name="productId" value="${product.id}">
                <div class="qty-field">
                    <label for="quantity">Количество</label>
                    <div class="qty-control">
                        <button class="qty-btn" type="button" data-qty-step="-1" aria-label="Уменьшить количество">−</button>
                        <input id="quantity" name="quantity" type="number" min="1" max="100" value="1" inputmode="numeric" required>
                        <button class="qty-btn" type="button" data-qty-step="1" aria-label="Увеличить количество">+</button>
                    </div>
                </div>
                <button class="btn btn--primary btn--large btn--full" type="submit">В корзину <span aria-hidden="true">→</span></button>
            </form>

            <ul class="product-detail__facts">
                <li><span>Категория</span><strong><c:out value="${product.categoryName}"/></strong></li>
                <li><span>Количество в заказе</span><strong>от 1 до 100</strong></li>
                <li><span>Цена</span><strong>фиксируется при оформлении</strong></li>
            </ul>
        </div>
    </article>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
