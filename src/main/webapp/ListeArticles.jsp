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

  <link rel="stylesheet"
      href="${pageContext.request.contextPath}/css/app.css">
<link rel="stylesheet"
      href="${pageContext.request.contextPath}/css/mouvements.css">
<link rel="stylesheet"
      href="${pageContext.request.contextPath}/css/articles.css">
</head>

<body>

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
							<div class="form-group recherche-articles">

								<form id="rechercheForm">

									<select name="typeRecherche" id="typeRecherche">
										<option value="code">Code Article</option>
										<option value="designation">Désignation</option>
										<option value="categorie">Catégorie</option>
										<option value="fournisseur">Fournisseur</option>
									</select> <input type="text" name="valeur" id="valeur"
										placeholder="Saisir votre recherche ..." autocomplete="off" />

								</form>

							</div>

						</div>

                    <span class="compteur" id="compteurArticles">
                        <c:out value="${totalArticles}" /> article(s)
                        &middot;
                        Page <c:out value="${pageCourante}" />
                        / <c:out value="${nbPages}" />
                    </span>

                </div>

                <c:choose>

                    <c:when test="${empty articles}">
                        <p class="empty-row">Aucun article à afficher.</p>
                    </c:when>

                    <c:otherwise>

                        <div class="table-container" id="resultatsMouvements">

                            <table class="table-liste">

                                <thead>
                                    <tr>
                                        <th>Code</th>
                                        <th>Désignation</th>
                                        <th>Catégorie</th>
                                        <th>Fournisseur</th>
                                        <th class="num">Prix de vente</th>
                                        <th>TVA</th>
                                        <th>Stock actuel</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>

                                <tbody id="tbodyArticles">

                                    <c:forEach items="${articles}" var="a">

                                        <c:url var="urlDetail" value="/article">
                                            <c:param name="codeArticle"
                                                     value="${a.codeArticle}" />
                                        </c:url>

                                        <tr>
                                            <td>
                                                <c:out value="${a.codeArticle}" />
                                            </td>

                                            <td>
                                                <c:out value="${a.designation}" />
                                            </td>

                                            <td>
                                                <c:out value="${a.nomCategory}" />
                                            </td>

                                            <td>
                                                <c:out value="${a.nomFournisseur}" />
                                            </td>

                                            <td class="num">
                                                <fmt:formatNumber
                                                    value="${a.prixVente}"
                                                    minFractionDigits="2"
                                                    maxFractionDigits="2" />
                                            </td>

                                            <td>
                                                <c:out value="${a.tvaArt.taux}" />%
                                            </td>

                                            <td>
                                                <c:out value="${a.stockActuel}" />
                                            </td>

                                            <td>
                                                <a class="btn-detail"
                                                   href="${urlDetail}">
                                                    Détails
                                                </a>
                                            </td>
                                        </tr>

                                    </c:forEach>

                                </tbody>

                            </table>

                        </div>
                         
                       <c:if test="${nbPages > 1}">

                            <div class="pagination" id="paginationServlet">

                                <%-- Page précédente --%>

                                <c:choose>

                                    <c:when test="${pageCourante > 1}">

                                        <c:url var="urlPrec" value="/articles">
                                            <c:param name="page"
                                                     value="${pageCourante - 1}" />
                                        </c:url>

                                        <a href="${urlPrec}#resultatsMouvements">
                                            &laquo; Précédent
                                        </a>

                                    </c:when>

                                    <c:otherwise>
                                        <span class="desactive">
                                            &laquo; Précédent
                                        </span>
                                    </c:otherwise>

                                </c:choose>

                                <%-- Numéros des pages --%>

                                <c:forEach begin="1" end="${nbPages}" var="p">

                                    <c:choose>

                                        <c:when test="${p == pageCourante}">
                                            <span class="actif">
                                                <c:out value="${p}" />
                                            </span>
                                        </c:when>

                                        <c:otherwise>

                                            <c:url var="urlPage" value="/articles">
                                                <c:param name="page" value="${p}" />
                                            </c:url>

                                            <a href="${urlPage}#resultatsMouvements">
                                                <c:out value="${p}" />
                                            </a>

                                        </c:otherwise>

                                    </c:choose>

                                </c:forEach>

                                <%-- Page suivante --%>

                                <c:choose>

                                    <c:when test="${pageCourante < nbPages}">

                                        <c:url var="urlSuiv" value="/articles">
                                            <c:param name="page"
                                                     value="${pageCourante + 1}" />
                                        </c:url>

                                        <a href="${urlSuiv}#resultatsMouvements">
                                            Suivant &raquo;
                                        </a>

                                    </c:when>

                                    <c:otherwise>
                                        <span class="desactive">
                                            Suivant &raquo;
                                        </span>
                                    </c:otherwise>

                                </c:choose>

                            </div>

                        </c:if>

							<!-- Pagination AJAX -->
							<div class="pagination" id="paginationAjax"
								style="display: none;"></div>

						</c:otherwise>

                </c:choose>

            </div>

            <%@ include file="/WEB-INF/includes/footer.jspf" %>

        </section>

    </main>

</div>
</body>
<script>
const inputRecherche = document.getElementById("valeur");
const typeRecherche = document.getElementById("typeRecherche");

const paginationServlet = document.getElementById("paginationServlet");

const paginationAjax = document.getElementById("paginationAjax");

const tbody = document.getElementById("tbodyArticles");
const compteur = document.getElementById("compteurArticles");
const pagination = document.getElementById("paginationArticles");

const contextPath = "${pageContext.request.contextPath}";

const TAILLE_PAGE = 5;

let tousLesArticles = [];
let pageCourante = 1;
let temporisateur = null;
let requeteEnCours = null;

// 1. Recherche AJAX
function rechercherArticles() {

    const valeur = inputRecherche.value.trim();
    const type = typeRecherche.value;

    // Recherche vide : revenir à la pagination Servlet
    if (valeur === "") {

        window.location.href =
            contextPath + "/articles#resultatsMouvements";

        return;
    }

    // Recherche avec texte : pagination AJAX
    if (paginationServlet) {
        paginationServlet.style.display = "none";
    }

    paginationAjax.style.display = "flex";

    pageCourante = 1;

    // Annuler la précédente requête si nécessaire
    if (requeteEnCours) {
        requeteEnCours.abort();
    }

    requeteEnCours = new AbortController();

    const url = contextPath + "/articles?format=json"
        + "&typeRecherche=" + encodeURIComponent(type)
        + "&valeur=" + encodeURIComponent(valeur);

    fetch(url, {
        signal: requeteEnCours.signal
    })
    .then(response => {

        if (!response.ok) {
            throw new Error("Erreur lors de la recherche");
        }

        return response.json();

    })
    .then(articles => {

        tousLesArticles = articles;

        // Afficher les résultats et la pagination
        afficherArticles();

    })
    .catch(erreur => {

        if (erreur.name !== "AbortError") {
            console.error("Erreur AJAX :", erreur);
        }

    });
}


// 2. Afficher les articles de la page courante
function afficherArticles() {

    tbody.innerHTML = "";
    paginationAjax.innerHTML = "";

    const total = tousLesArticles.length;

    const nbPages = Math.ceil(total / TAILLE_PAGE);

    // Sécurité
    if (pageCourante > nbPages && nbPages > 0) {
        pageCourante = nbPages;
    }

    const debut = (pageCourante - 1) * TAILLE_PAGE;
    const fin = Math.min(debut + TAILLE_PAGE, total);

    // Mettre à jour le compteur
    compteur.textContent =
        total + " article(s) · Page "
        + (total === 0 ? 0 : pageCourante)
        + " / " + Math.max(1, nbPages);

    // Aucun résultat
    if (total === 0) {

        const ligne = document.createElement("tr");
        const cellule = document.createElement("td");

        cellule.colSpan = 8;
        cellule.textContent = "Aucun article à afficher.";

        ligne.appendChild(cellule);
        tbody.appendChild(ligne);

        return;
    }

    // Afficher uniquement les articles de la page
    const articlesPage = tousLesArticles.slice(debut, fin);

    articlesPage.forEach(article => {

        const ligne = document.createElement("tr");

        function ajouterCellule(valeur) {

            const td = document.createElement("td");

            td.textContent = valeur ?? "";

            ligne.appendChild(td);

            return td;
        }

        ajouterCellule(article.codeArticle);

        ajouterCellule(article.designation);

        ajouterCellule(article.nomCategory);

        ajouterCellule(article.nomFournisseur);

        const prix = Number(article.prixVente);

        ajouterCellule(
            Number.isFinite(prix)
                ? prix.toLocaleString("fr-FR", {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2
                })
                : ""
        );

        ajouterCellule(
            article.tvaArt?.taux != null
                ? article.tvaArt.taux + "%"
                : ""
        );

        ajouterCellule(article.stockActuel);

        // Bouton détails
        const celluleAction = document.createElement("td");

        const lien = document.createElement("a");

        lien.className = "btn-detail";
        lien.textContent = "Détails";

        lien.href = contextPath + "/article?codeArticle="
            + encodeURIComponent(article.codeArticle);

        celluleAction.appendChild(lien);

        ligne.appendChild(celluleAction);

        tbody.appendChild(ligne);

    });

    // Générer la pagination
    afficherPagination(nbPages);
}


// 3. Générer la pagination dynamique
function afficherPagination(nbPages) {

    paginationAjax.innerHTML = "";

    if (nbPages <= 1) {
        return;
    }

    // Bouton précédent
    creerBouton(
        "« Précédent",
        pageCourante - 1,
        pageCourante === 1
    );

    // Numéros des pages
    for (let p = 1; p <= nbPages; p++) {

        const bouton = document.createElement("button");

        bouton.type = "button";
        bouton.textContent = p;

        if (p === pageCourante) {
            bouton.classList.add("actif");
        }

        bouton.addEventListener("click", function() {

            pageCourante = p;

            afficherArticles();

        });

        paginationAjax.appendChild(bouton);
    }

    // Bouton suivant
    creerBouton(
        "Suivant »",
        pageCourante + 1,
        pageCourante === nbPages
    );
}


// 4. Créer les boutons précédent et suivant
function creerBouton(texte, page, desactive) {

    const bouton = document.createElement("button");

    bouton.type = "button";
    bouton.textContent = texte;

    bouton.disabled = desactive;

    bouton.addEventListener("click", function() {

        if (desactive) return;

        pageCourante = page;

        afficherArticles();

    });

    paginationAjax.appendChild(bouton);
}


// 5. Recherche automatique pendant la saisie
inputRecherche.addEventListener("input", function() {

    clearTimeout(temporisateur);

    temporisateur = setTimeout(function() {

        rechercherArticles();

    }, 300);

});


// 6. Changement du type de recherche
typeRecherche.addEventListener("change", function() {

    rechercherArticles();

});


// 7. Empêcher le rechargement du formulaire
document.getElementById("rechercheForm")
    .addEventListener("submit", function(e) {

        e.preventDefault();

        clearTimeout(temporisateur);

        rechercherArticles();

    });
</script>
</html>