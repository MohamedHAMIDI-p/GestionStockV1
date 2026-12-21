<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<!DOCTYPE html>
<html lang="fr">

<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>GestionStock - Articles</title>

<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/app.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/mouvements.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/articles.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/sidebar.css">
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

		<%@ include file="/WEB-INF/includes/sidebar.jspf"%>

		<main class="main-content">

			<%@ include file="/WEB-INF/includes/topbar.jspf"%>

			<section class="dashboard-content">

				<div class="panel">

					<div class="panel-header">

						<div id="">
							<h3>Trier Article Par Category</h3>
							<p>Ajouter Category</p>
							<div class="form-group recherche-articles">
								<form id="formCategory"	method="post"
									action="${pageContext.request.contextPath}/articlesCategorie">
									<input type="hidden" name="idCategorie" value="${idCategorie}" />
									<div class="form-grid">
										<div class="form-field">
											<label for="nomCategory">Nom Category</label>
											<input type="text" id="nomCategory" name="nomCategory"
													placeholder="Ex : PRODUIT" required="required"/>
										</div>
										<div class="form-field">
											<label for="parentCategory">Parent Category</label>
											<select id="parentCategory" name="parentCategory" required="required">
												<option value="">ListCategory</option>
												<c:forEach items="${categories}" var="cat">
													<option value="${cat.id}" ${cat.id == idCategorie ? 'selected' : ''}>
														<c:out value="${cat.nomCategory}"/>
														(<c:out value="${cat.codeCategory}"/>)
													</option>
												</c:forEach>
											</select>
										</div>
										<div class="form-field">
											<label for="dateDebut">Date Du Debut</label>
											<input type="date" id="dateDebut" name="dateDebut"/>
										</div>
										<div class="form-field">
											<label for="dateFin">Date Du Fin</label>
											<input type="date" id="dateFin" name="dateFin"/>
										</div>
										<div class="form-actions">
											<button	type="submit" class="btn-primary-mvt">Ajouter</button>
											<button	type="reset" class="btn-secondary-mvt">Reinitialiser</button>
										</div>
									</div>
								</form>
							</div>
						</div>

					</div>

					<div class="table-container" id="resultatsMouvements">
						<span class="compteur" id="compteurArticles"> <c:out
								value="${totalArticles}" /> article(s) &middot; Page <c:out
								value="${pageCourante}" /> / <c:out value="${nbPages}" />
						</span>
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

							<tbody id="tbodyArticles resultatsCategory">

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
										<td class="num"><fmt:formatNumber value="${a.prixVente}"
												minFractionDigits="2" maxFractionDigits="2" /></td>
										<td><c:out value="${a.stockActuel}" /></td>
										<td><a class="btn-detail" href="${urlDetail}">Emplacemnt</a>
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
										<a href="${urlPage}#resultatsMouvements"><c:out
												value="${p}" /></a>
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

				<%@ include file="/WEB-INF/includes/footer.jspf"%>

			</section>

		</main>

	</div>

<!-- Dialogue de confirmation -->
<div id="dialogConfirmation" class="modal-overlay" hidden>
    <div class="modal-box" role="dialog" aria-modal="true"
         aria-labelledby="titreConfirm">

        <h3 id="titreConfirm">Confirmer l'ajoute</h3>
        <p id="texteConfirm"></p>

        <div class="modal-actions">
            <button type="button" id="btnAnnuler" class="btn-secondary-mvt">
                Annuler
            </button>
            <button type="button" id="btnConfirmer" class="btn-primary-mvt">
                Confirmer
            </button>
        </div>

    </div>
</div>

<script>
(function () {

    var form       = document.getElementById("formCategory");
    var dialog     = document.getElementById("dialogConfirmation");
    var texte      = document.getElementById("texteConfirm");
    var btnOk      = document.getElementById("btnConfirmer");
    var btnAnnuler = document.getElementById("btnAnnuler");

    if (!form || !dialog) return;

    function ouvrir() {
        dialog.hidden = false;
        btnOk.focus();
    }

    function fermer() {
        dialog.hidden = true;
    }

    form.addEventListener("submit", function (event) {

        // Toujours intercepter : l'envoi se fait après confirmation
        event.preventDefault();

        // Champs obligatoires (nom, parent)
        if (!form.checkValidity()) {
            form.reportValidity();
            return;
        }

        // Cohérence des dates
        var debut = document.getElementById("dateDebut").value;
        var fin   = document.getElementById("dateFin").value;

        if (debut && fin && fin < debut) {
            alert("La date de fin doit être postérieure à la date de début.");
            return;
        }

        // Message récapitulatif (textContent : pas d'injection HTML)
        var nom    = document.getElementById("nomCategory").value.trim();
        var select = document.getElementById("parentCategory");
        var parent = select.options[select.selectedIndex].text
                         .replace(/\s+/g, " ").trim();

        texte.textContent = "Voulez-vous ajouter la catégorie « " + nom
            + " » sous le parent « " + parent + " » ?";

        ouvrir();
    });

    btnOk.addEventListener("click", function () {
        fermer();
        form.submit();   // n'appelle pas à nouveau l'écouteur "submit"
    });

    btnAnnuler.addEventListener("click", fermer);

    // Clic sur le fond sombre : annuler
    dialog.addEventListener("click", function (event) {
        if (event.target === dialog) fermer();
    });

    // Touche Échap : annuler
    document.addEventListener("keydown", function (event) {
        if (event.key === "Escape" && !dialog.hidden) fermer();
    });

})();
</script>