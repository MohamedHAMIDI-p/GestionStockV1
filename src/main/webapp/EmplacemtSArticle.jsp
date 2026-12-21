<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>GestionStock - Articles</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/mouvements.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/articles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/sidebar.css">
</head>

<body>

<%-- Servlet utilisée par la pagination et URL de retour (recherche vidée) --%>
<c:choose>
    <c:when test="${not empty idCategorie}">
        <c:set var="servletListe" value="/articlesCategorie" />
        <c:url var="urlRetour" value="/articlesCategorie">
            <c:param name="idCategorie" value="${idCategorie}" />
        </c:url>
    </c:when>
    <c:otherwise>
        <c:set var="servletListe" value="/articlesCategorie" />
        <c:url var="urlRetour" value="/articlesCategorie" />
    </c:otherwise>
</c:choose>

<div class="app-container">

    <%@ include file="/WEB-INF/includes/sidebar.jspf" %>

    <main class="main-content">

        <%@ include file="/WEB-INF/includes/topbar.jspf" %>

        <section class="dashboard-content">

            <div class="panel">

                <div class="panel-header">

                    <div id="resultatsMouvements">
                        <h3>Liste des articles</h3>
                        <p>Consultation des articles enregistrés</p>
                        <br>
                        <%-- <div class="form-group recherche-articles">
                            <form id="rechercheForm">
                                <select name="typeRecherche" id="typeRecherche">
                                    <option value="code">Code Article</option>
                                    <option value="designation">Désignation</option>
                                    <option value="categorie">Catégorie</option>
                                </select>
                                <input type="text" name="valeur" id="valeur"
                                       placeholder="Saisir votre recherche ..."
                                       autocomplete="off" />
                            </form>
                        </div>--%>
                    </div>

                    <span class="compteur" id="compteurArticles">
                        <c:out value="${totalArticles}" /> article(s)
                        &middot;
                        Page <c:out value="${pageCourante}" />
                        / <c:out value="${nbPages}" />
                    </span>

                </div>

                <div class="table-container">

                    <table class="table-liste">

                        <thead>
                            <tr>
                                <th>Code</th>
                                <th>Désignation</th>
                                <th>Catégorie</th>
                                <th>Code catégorie</th>
                                <th class="num">Prix de vente</th>
                                <th>Stock actuel</th>
                                <th>Action</th>
                            </tr>
                        </thead>

                        <tbody id="tbodyArticles">

                            <c:if test="${empty articles}">
                                <tr>
                                    <td colspan="7">Aucun article à afficher.</td>
                                </tr>
                            </c:if>

                            <c:forEach items="${articles}" var="a">

                                <c:url var="urlDetail" value="/article">
                                    <c:param name="codeArticle" value="${a.codeArticle}" />
                                </c:url>

                                <tr>
                                    <td><c:out value="${a.codeArticle}" /></td>
                                    <td><c:out value="${a.designation}" /></td>
                                    <td><c:out value="${a.nomCategory}" /></td>
                                    <td><c:out value="${a.codeCategory}" /></td>
                                    <td class="num">
                                        <fmt:formatNumber value="${a.prixVente}"
                                                          minFractionDigits="2"
                                                          maxFractionDigits="2" />
                                    </td>
                                    <td><c:out value="${a.stockActuel}" /></td>
                                    <td>
                                        <a class="btn-detail" href="${urlDetail}">Détails</a>
                                    </td>
                                </tr>

                            </c:forEach>

                        </tbody>

                    </table>

                </div>

                <%-- Pagination SERVEUR --%>
                <c:if test="${nbPages > 1}">

                    <div class="pagination" id="paginationServlet">

                        <c:choose>
                            <c:when test="${pageCourante > 1}">
                                <c:url var="urlPrec" value="${servletListe}">
                                    <c:if test="${not empty idCategorie}">
                                        <c:param name="idCategorie" value="${idCategorie}" />
                                    </c:if>
                                    <c:param name="page" value="${pageCourante - 1}" />
                                </c:url>
                                <a href="${urlPrec}#resultatsMouvements">&laquo; Précédent</a>
                            </c:when>
                            <c:otherwise>
                                <span class="desactive">&laquo; Précédent</span>
                            </c:otherwise>
                        </c:choose>

                        <c:forEach begin="1" end="${nbPages}" var="p">
                            <c:choose>
                                <c:when test="${p == pageCourante}">
                                    <span class="actif"><c:out value="${p}" /></span>
                                </c:when>
                                <c:otherwise>
                                    <c:url var="urlPage" value="${servletListe}">
                                        <c:if test="${not empty idCategorie}">
                                            <c:param name="idCategorie" value="${idCategorie}" />
                                        </c:if>
                                        <c:param name="page" value="${p}" />
                                    </c:url>
                                    <a href="${urlPage}#resultatsMouvements"><c:out value="${p}" /></a>
                                </c:otherwise>
                            </c:choose>
                        </c:forEach>

                        <c:choose>
                            <c:when test="${pageCourante < nbPages}">
                                <c:url var="urlSuiv" value="${servletListe}">
                                    <c:if test="${not empty idCategorie}">
                                        <c:param name="idCategorie" value="${idCategorie}" />
                                    </c:if>
                                    <c:param name="page" value="${pageCourante + 1}" />
                                </c:url>
                                <a href="${urlSuiv}#resultatsMouvements">Suivant &raquo;</a>
                            </c:when>
                            <c:otherwise>
                                <span class="desactive">Suivant &raquo;</span>
                            </c:otherwise>
                        </c:choose>

                    </div>

                </c:if>

                <%-- Pagination AJAX (recherche) --%>
                <div class="pagination" id="paginationAjax" style="display: none;"></div>

            </div>

            <%@ include file="/WEB-INF/includes/footer.jspf" %>

        </section>

    </main>

</div>

<script>
const inputRecherche = document.getElementById("valeur");
const typeRecherche  = document.getElementById("typeRecherche");

const paginationServlet = document.getElementById("paginationServlet");
const paginationAjax    = document.getElementById("paginationAjax");

const tbody    = document.getElementById("tbodyArticles");
const compteur = document.getElementById("compteurArticles");

const contextPath = "${pageContext.request.contextPath}";

// Page rechargée quand la recherche est vidée (garde la catégorie)
const urlRetour = "${urlRetour}#resultatsMouvements";

const TAILLE_PAGE = 5;

let tousLesArticles = [];
let pageAjax = 1;
let temporisateur = null;
let requeteEnCours = null;

// 1. Recherche AJAX
function rechercherArticles() {

    const valeur = inputRecherche.value.trim();
    const type = typeRecherche.value;

    if (valeur === "") {
        window.location.href = urlRetour;
        return;
    }

    if (paginationServlet) {
        paginationServlet.style.display = "none";
    }
    paginationAjax.style.display = "flex";

    pageAjax = 1;

    if (requeteEnCours) {
        requeteEnCours.abort();
    }
    requeteEnCours = new AbortController();