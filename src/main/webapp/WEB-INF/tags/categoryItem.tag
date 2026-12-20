
<%@ tag body-content="empty" %>
<%@ attribute name="category" required="true" type="dto.CategoryDto" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="my" tagdir="/WEB-INF/tags" %>

<li>
    <strong>
        <c:out value="${category.nomCategory}"/>
    </strong>

    <span>
        (<c:out value="${category.codeCategory}"/>)
    </span>

    <c:if test="${not empty category.enfants}">
        <ul>
            <c:forEach var="enfant" items="${category.enfants}">
                <my:categoryItem category="${enfant}"/>
            </c:forEach>
        </ul>
    </c:if>
</li>
