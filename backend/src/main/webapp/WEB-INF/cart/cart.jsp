<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Корзина" scope="request"/>
<c:set var="activeNav" value="cart" scope="request"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page-container">
    <nav class="breadcrumbs" aria-label="Хлебные крошки">
        <a href="<c:url value='/catalog'/>">Каталог</a>
        <span aria-hidden="true">/</span>
        <span>Корзина</span>
    </nav>

    <header class="page-head">
        <div>
            <span class="eyebrow">Ваш заказ</span>
            <h1>Корзина</h1>
        </div>
        <p>Проверьте состав, укажите имя и email — остальное мы сделаем сами.</p>
    </header>

    <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

    <c:choose>
        <c:when test="${cartEmpty}">
            <div class="empty-state empty-state--cart">
                <div class="empty-state__icon" aria-hidden="true">🛒</div>
                <h2>Корзина пуста</h2>
                <p>Добавьте что-нибудь из каталога — здесь появятся товары, суммы и итог.</p>
                <a class="btn btn--primary btn--large" href="<c:url value='/catalog'/>">Перейти в каталог <span aria-hidden="true">→</span></a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="cart-layout">
                <section class="cart-items" aria-label="Товары в корзине">
                    <c:forEach var="item" items="${items}">
                        <article class="cart-item">
                            <div class="cart-item__art" aria-hidden="true">
                                <span></span>
                            </div>
                            <div class="cart-item__main">
                                <h2><c:out value="${item.name}"/></h2>
                                <p class="cart-item__unit">Цена за штуку: <strong><c:out value="${item.priceFormatted}"/></strong></p>
                                <div class="cart-item__controls">
                                    <form class="qty-form" method="post" action="<c:url value='/cart/update'/>" accept-charset="UTF-8">
                                        <input type="hidden" name="productId" value="${item.productId}">
                                        <label class="sr-only" for="quantity-${item.productId}">Количество для <c:out value="${item.name}"/></label>
                                        <div class="qty-control qty-control--small">
                                            <input id="quantity-${item.productId}" name="quantity" type="number" min="1" max="100"
                                                   value="${item.quantity}" inputmode="numeric" required>
                                        </div>
                                        <button class="btn btn--ghost btn--small" type="submit">Обновить</button>
                                    </form>
                                    <form method="post" action="<c:url value='/cart/remove'/>" accept-charset="UTF-8">
                                        <input type="hidden" name="productId" value="${item.productId}">
                                        <button class="btn btn--text btn--small" type="submit">Убрать</button>
                                    </form>
                                </div>
                            </div>
                            <div class="cart-item__total">
                                <span>Сумма</span>
                                <strong><c:out value="${item.lineTotalFormatted}"/></strong>
                            </div>
                        </article>
                    </c:forEach>
                </section>

                <aside class="cart-summary">
                    <div class="cart-summary__head">
                        <span class="eyebrow">Итого</span>
                        <div class="cart-summary__total">
                            <span>К оплате</span>
                            <strong><c:out value="${totalFormatted}"/></strong>
                        </div>
                    </div>

                    <div class="cart-summary__divider"></div>

                    <h2>Оформление заказа</h2>
                    <p class="muted">Цены зафиксируются в момент оформления. Покупателя узнаём по email — без регистрации и паролей.</p>

                    <form class="checkout-form" method="post" action="<c:url value='/checkout'/>" accept-charset="UTF-8">
                        <div class="field">
                            <label for="buyerName">Имя</label>
                            <input id="buyerName" name="buyerName" type="text" maxlength="100" autocomplete="name"
                                   placeholder="Как к вам обращаться"
                                   value="<c:out value='${form.buyerName}'/>" required>
                        </div>
                        <div class="field">
                            <label for="email">Email</label>
                            <input id="email" name="email" type="email" autocomplete="email"
                                   placeholder="you@example.com"
                                   value="<c:out value='${form.email}'/>" required>
                        </div>
                        <button class="btn btn--primary btn--large btn--full" type="submit">Оформить заказ <span aria-hidden="true">→</span></button>
                    </form>
                    <p class="cart-summary__note">Нажимая «Оформить заказ», вы соглашаетесь на обработку контактных данных для связи по заказу.</p>
                    <a class="back-link" href="<c:url value='/catalog'/>">← Продолжить покупки</a>
                </aside>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
