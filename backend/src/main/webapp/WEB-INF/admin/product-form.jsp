<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${isEdit ? 'Правка товара' : 'Новый товар'}" scope="request"/>
<c:set var="activeNav" value="admin" scope="request"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page-container page-container--narrow">
    <nav class="breadcrumbs" aria-label="Хлебные крошки">
        <a href="<c:url value='/catalog'/>">Каталог</a>
        <span aria-hidden="true">/</span>
        <a href="<c:url value='/admin/products'/>">Админка</a>
        <span aria-hidden="true">/</span>
        <span><c:out value="${isEdit ? 'Правка товара' : 'Новый товар'}"/></span>
    </nav>

    <header class="page-head">
        <div>
            <span class="eyebrow">Админка</span>
            <h1><c:out value="${isEdit ? 'Правка товара' : 'Новый товар'}"/></h1>
        </div>
        <p>Все проверки выполняются на сервере. Если что-то не так — мы сохраним введённые значения и покажем ошибку.</p>
    </header>

    <%@ include file="/WEB-INF/jspf/alerts.jspf" %>

    <div class="form-card">
        <form class="admin-form" method="post"
              action="<c:url value='${isEdit ? "/admin/products/edit" : "/admin/products/new"}'/>"
              accept-charset="UTF-8">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${productId}">
            </c:if>

            <div class="field">
                <label for="name">Название товара</label>
                <input id="name" name="name" type="text" maxlength="100" required
                       placeholder="Например, Наушники"
                       value="<c:out value='${form.name}'/>">
                <span class="field__hint">От 1 до 100 символов. Название должно быть уникальным.</span>
            </div>

            <div class="form-row">
                <div class="field">
                    <label for="price">Цена, руб.</label>
                    <input id="price" name="price" type="text" inputmode="decimal" required
                           placeholder="150.00"
                           value="<c:out value='${form.price}'/>">
                    <span class="field__hint">Только точка, максимум 2 знака после неё. Больше 0 и до 1 000 000.</span>
                </div>
                <div class="field">
                    <label for="categoryId">Категория</label>
                    <select id="categoryId" name="categoryId" required>
                        <option value="">Выберите категорию</option>
                        <c:forEach var="category" items="${categories}">
                            <option value="${category.id}"
                                    <c:if test="${form.categoryId eq category.id.toString()}">selected</c:if>>
                                <c:out value="${category.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                    <span class="field__hint">Категория обязательна.</span>
                </div>
            </div>

            <div class="field">
                <label for="description">Описание</label>
                <textarea id="description" name="description" rows="6" maxlength="1000"
                          placeholder="Расскажите, чем хорош товар (необязательно)"><c:out value="${form.description}"/></textarea>
                <span class="field__hint">Необязательно, до 1000 символов. Если оставить пустым, на карточке будет «описания нет».</span>
            </div>

            <div class="form-actions">
                <a class="btn btn--ghost" href="<c:url value='/admin/products'/>">Отмена</a>
                <button class="btn btn--primary btn--large" type="submit">
                    <c:out value="${isEdit ? 'Сохранить изменения' : 'Добавить товар'}"/>
                    <span aria-hidden="true">→</span>
                </button>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>
