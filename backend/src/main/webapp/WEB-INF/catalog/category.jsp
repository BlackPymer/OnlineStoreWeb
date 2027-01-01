<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${empty categoryName ? 'Категория' : categoryName}" scope="request"/>
<c:set var="activeNav" value="catalog" scope="request"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page-container">
    <nav class="breadcrumbs" aria-label="Хлебные крошки">
        <a href="<c:url value='/catalog'/>">Каталог</a>
        <span aria-hidden="true">/</span>
        <span><c:out value="${empty categoryName ? 'Категория' : categoryName}"/></span>
    </nav>

    <header class="page-head">
        <div>
            <span class="eyebrow">Категория</span>
            <h1><c:out value="${empty categoryName ? 'Товары категории' : categoryName}"/></h1>
        </div>
        <p>Цены обновляются автоматически — вы всегда видите актуальную стоимость.</p>
    </header>

    <c:choose>
        <c:when test="${empty products}">
            <div class="empty-state">
                <div class="empty-state__icon" aria-hidden="true">🎧</div>
                <h2>В этой категории пока нет товаров</h2>
                <p>Мы уже готовим пополнение. А пока можно заглянуть в другие разделы.</p>
                <a class="btn btn--primary" href="<c:url value='/catalog'/>">Все категории</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="product-grid">
                <c:forEach var="product" items="${products}">
                    <c:url var="productUrl" value="/catalog/${categoryId}">
                        <c:param name="productId" value="${product.id}"/>
                    </c:url>
                    <article class="product-card">
                        <a class="product-card__media" href="${productUrl}" aria-label="Открыть товар <c:out value='${product.name}'/>">
                            <span class="product-card__badge"><c:out value="${product.categoryName}"/></span>
                            <span class="product-card__art" aria-hidden="true">
                                <span class="product-card__keys"></span>
                            </span>
                        </a>
                        <div class="product-card__body">
                            <h3><a href="${productUrl}"><c:out value="${product.name}"/></a></h3>
                            <c:if test="${not empty product.description}">
                                <p class="product-card__desc"><c:out value="${product.description}"/></p>
                            </c:if>
                            <div class="product-card__footer">
                                <span class="price"><c:out value="${product.priceFormatted}"/></span>
                                <a class="btn btn--small btn--primary" href="${productUrl}">Подробнее <span aria-hidden="true">→</span></a>
                            </div>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
