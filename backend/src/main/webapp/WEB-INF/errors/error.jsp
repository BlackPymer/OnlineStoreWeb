<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="statusCode" value="${empty requestScope['jakarta.servlet.error.status_code'] ? 500 : requestScope['jakarta.servlet.error.status_code']}" scope="request"/>
<c:set var="errorMessage" value="${requestScope['jakarta.servlet.error.message']}" scope="request"/>
<c:set var="pageTitle" value="${statusCode == 404 ? 'Не найдено' : (statusCode == 400 ? 'Некорректный запрос' : 'Ошибка')}" scope="request"/>
<c:set var="activeNav" value="" scope="request"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page-container">
    <section class="error-page">
        <span class="error-page__code"><c:out value="${statusCode}"/></span>
        <c:choose>
            <c:when test="${statusCode == 404}">
                <h1>Не найдено</h1>
                <p>Похоже, такой страницы нет. Возможно, товар удалён или ссылка устарела.</p>
            </c:when>
            <c:when test="${statusCode == 400}">
                <h1>Некорректный запрос</h1>
                <p><c:out value="${empty errorMessage ? 'Проверьте адрес и попробуйте ещё раз.' : errorMessage}"/></p>
            </c:when>
            <c:otherwise>
                <h1>Что-то пошло не так</h1>
                <p>Мы уже разбираемся. Попробуйте обновить страницу чуть позже.</p>
            </c:otherwise>
        </c:choose>
        <div class="error-page__actions">
            <a class="btn btn--primary btn--large" href="<c:url value='/catalog'/>">На главную <span aria-hidden="true">→</span></a>
            <a class="btn btn--ghost btn--large" href="<c:url value='/cart'/>">В корзину</a>
        </div>
    </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
