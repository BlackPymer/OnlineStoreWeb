<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Каталог" scope="request"/>
<c:set var="activeNav" value="catalog" scope="request"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="hero">
    <div class="container hero-grid">
        <div class="hero-copy">
            <span class="eyebrow">Компьютерная периферия</span>
            <h1>Техника, которая <span class="accent">на своём месте</span></h1>
            <p class="hero-lead">Клавиатуры, мыши, мониторы и звук — собрали только то, чем пользуемся сами и готовы рекомендовать.</p>
            <div class="hero-actions">
                <a class="btn btn--primary btn--large" href="#categories">Открыть категории</a>
                <a class="btn btn--ghost btn--large" href="<c:url value='/cart'/>">Перейти в корзину</a>
            </div>
            <div class="hero-stats" aria-label="Преимущества магазина">
                <div><strong><c:out value="${categories.size()}"/></strong><span>категории</span></div>
                <div><strong>100%</strong><span>живые цены</span></div>
                <div><strong>24/7</strong><span>приём заказов</span></div>
            </div>
        </div>
        <div class="hero-visual" aria-hidden="true">
            <div class="hero-visual__glow"></div>
            <div class="hero-visual__card hero-visual__card--back">
                <span>мониторы</span><span class="hero-visual__line"></span><span>аудио</span>
            </div>
            <div class="hero-visual__card hero-visual__card--front">
                <span class="hero-visual__eyebrow">Клава и Мышь</span>
                <div class="keyboard-art">
                    <span></span><span></span><span></span><span></span><span></span><span></span>
                    <span></span><span></span><span></span><span></span><span></span><span></span>
                    <span></span><span></span><span class="keyboard-art__space"></span><span></span>
                </div>
                <p>периферия, которая радует каждый день</p>
            </div>
        </div>
    </div>
</section>

<section class="section" id="categories">
    <div class="container">
        <div class="section-head">
            <div>
                <span class="eyebrow">Витрина</span>
                <h2>Категории</h2>
            </div>
            <p>Выберите категорию — покажем, что внутри.</p>
        </div>

        <c:choose>
            <c:when test="${empty categories}">
                <div class="empty-state">
                    <div class="empty-state__icon" aria-hidden="true">📦</div>
                    <h3>Категорий пока нет</h3>
                    <p>Загляните чуть позже — витрина скоро наполнится.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="category-grid">
                    <c:forEach var="category" items="${categories}">
                        <a class="category-card" href="<c:url value='/catalog/${category.id}'/>">
                            <span class="category-card__spark" aria-hidden="true"></span>
                            <div class="category-card__top">
                                <span class="category-card__icon" aria-hidden="true">◈</span>
                                <span class="category-card__arrow" aria-hidden="true">↗</span>
                            </div>
                            <h3><c:out value="${category.name}"/></h3>
                            <p class="category-card__count">Товаров: <strong><c:out value="${category.productsCount}"/></strong></p>
                            <span class="category-card__more">Смотреть категорию</span>
                        </a>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<section class="perk-strip">
    <div class="container perk-grid">
        <div class="perk">
            <span class="perk__icon" aria-hidden="true">✦</span>
            <div><strong>Актуальные цены</strong><p>Цена фиксируется в момент оформления заказа.</p></div>
        </div>
        <div class="perk">
            <span class="perk__icon" aria-hidden="true">⌁</span>
            <div><strong>Без регистрации</strong><p>Оформление занимает меньше минуты.</p></div>
        </div>
        <div class="perk">
            <span class="perk__icon" aria-hidden="true">✳</span>
            <div><strong>История заказов</strong><p>Все покупки сохраняются и остаются неизменными.</p></div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
