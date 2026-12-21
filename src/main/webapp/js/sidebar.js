document.addEventListener("DOMContentLoaded", function () {

    // =========================================
    // 1. GESTION DES MENUS PRINCIPAUX
    // =========================================

    var boutons = document.querySelectorAll(".menu-toggle");

    boutons.forEach(function (bouton) {

        var menuId = bouton.getAttribute("aria-controls");
        var menu = document.getElementById(menuId);

        if (!menu) return;

        var ouvert = bouton.getAttribute("aria-expanded") === "true";
        menu.classList.toggle("collapsed", !ouvert);

        bouton.addEventListener("click", function (event) {
            event.preventDefault();

            var nouvelEtat = bouton.getAttribute("aria-expanded") !== "true";

            bouton.setAttribute("aria-expanded", String(nouvelEtat));
            menu.classList.toggle("collapsed", !nouvelEtat);
        });
    });


    // =========================================
    // 2. ELEMENTS DU MENU CATEGORIES
    // =========================================

    var toggleCategories    = document.getElementById("toggleCategories");
    var categoriesContainer = document.getElementById("categoriesContainer");
    var categoriesList      = document.getElementById("categoriesList");
    var categoriesArrow     = document.getElementById("categoriesArrow");

    var categoriesChargees = false;

    // Catégorie présente dans l'URL (/articlesCategorie?idCategorie=X)
    var idCategorieUrl =
        new URLSearchParams(window.location.search).get("idCategorie");

    if (!toggleCategories || !categoriesContainer || !categoriesList) {
        console.warn("Menu des categories introuvable.");
        return;
    }


    // =========================================
    // 3. OUVRIR / FERMER EMPLACEMENTS ARTICLES
    // =========================================

    function ouvrirMenuCategories() {

        categoriesContainer.classList.remove("collapsed");
        toggleCategories.setAttribute("aria-expanded", "true");

        if (categoriesArrow) categoriesArrow.textContent = "▲";

        if (!categoriesChargees) chargerCategories();
    }

    function fermerMenuCategories() {

        categoriesContainer.classList.add("collapsed");
        toggleCategories.setAttribute("aria-expanded", "false");

        if (categoriesArrow) categoriesArrow.textContent = "▼";
    }

    toggleCategories.addEventListener("click", function (event) {

        event.preventDefault();

        if (categoriesContainer.classList.contains("collapsed")) {
            ouvrirMenuCategories();
        } else {
            fermerMenuCategories();
        }
    });

    // Arrivée depuis une sélection de catégorie : on ouvre le menu
    if (idCategorieUrl) {
        ouvrirMenuCategories();
    }


    // =========================================
    // 4. RECUPERATION DES CATEGORIES
    // =========================================

    function chargerCategories() {

        var url = window.contextPath + "/emplacements";

        categoriesList.innerHTML =
            "<li class='category-loading'>Chargement des categories...</li>";

        fetch(url, {
            method: "GET",
            headers: { "Accept": "application/json" }
        })

        .then(function (response) {
            if (!response.ok) {
                throw new Error("Erreur HTTP : " + response.status);
            }
            return response.json();
        })

        .then(function (racine) {

            categoriesList.innerHTML = "";
            afficherCategorie(racine, categoriesList);
            categoriesChargees = true;

            // Restaurer la catégorie sélectionnée après redirection
            if (idCategorieUrl) {
                restaurerSelection(idCategorieUrl);
            }
        })

        .catch(function (error) {

            console.error("Erreur AJAX :", error);

            categoriesList.innerHTML = "";

            var li = document.createElement("li");
            li.className = "category-error";
            li.textContent = "Impossible de charger les categories.";
            categoriesList.appendChild(li);

            categoriesChargees = false;
        });
    }


    // =========================================
    // 5. AFFICHAGE RECURSIF DES CATEGORIES
    // =========================================

    function afficherCategorie(category, parentElement) {

        var li = document.createElement("li");
        li.className = "category-item";

        var possedeEnfants =
            Array.isArray(category.enfants) && category.enfants.length > 0;

        // Lien de la catégorie (le nom dans un <span>)
        var lien = document.createElement("a");
        lien.href = "#";
        lien.className = "category-link";
        lien.dataset.id = category.id;

        var nom = document.createElement("span");
        nom.textContent = category.nomCategory + " (" + category.codeCategory + ")";
        lien.appendChild(nom);

        li.appendChild(lien);

        // ---------- AVEC ENFANTS ----------
        if (possedeEnfants) {

            var fleche = document.createElement("span");
            fleche.className = "category-arrow";
            fleche.textContent = "▶";
            lien.appendChild(fleche);

            var ul = document.createElement("ul");
            ul.className = "category-children collapsed";

            category.enfants.forEach(function (enfant) {
                afficherCategorie(enfant, ul);
            });

            li.appendChild(ul);

            lien.addEventListener("click", function (event) {

                event.preventDefault();

                // Fermer les autres branches (hors ancêtres de celle-ci)
                fermerAutresBranches(lien);

                // Ouvrir cette branche
                ul.classList.remove("collapsed");
                fleche.textContent = "▼";

                selectionnerCategorie(lien);
                chargerArticlesParCategorie(category.id);
            });
        }

        // ---------- SANS ENFANTS ----------
        else {

            lien.addEventListener("click", function (event) {

                event.preventDefault();

                fermerAutresBranches(lien);

                selectionnerCategorie(lien);
                chargerArticlesParCategorie(category.id);
            });
        }

        parentElement.appendChild(li);
    }


    // =========================================
    // 6. SELECTION ET BRANCHES OUVERTES
    // =========================================

    // Referme toutes les branches, sauf les ancêtres du lien actif
    function fermerAutresBranches(lienActif) {

        var aGarder = [];
        var u = lienActif.closest("ul.category-children");

        while (u) {
            aGarder.push(u);
            u = u.parentElement.closest("ul.category-children");
        }

        categoriesList.querySelectorAll("ul.category-children")
            .forEach(function (ul) {

                if (aGarder.indexOf(ul) !== -1) return;

                ul.classList.add("collapsed");

                var f = ul.parentElement.querySelector(
                    ":scope > .category-link > .category-arrow");
                if (f) f.textContent = "▶";
            });
    }

    function selectionnerCategorie(lien) {

        document.querySelectorAll(".category-link.selected")
            .forEach(function (element) {
                element.classList.remove("selected");
            });

        lien.classList.add("selected");
    }

    // Rouvre les branches parentes et sélectionne la catégorie de l'URL
    function restaurerSelection(id) {

        var lien = categoriesList.querySelector(
            ".category-link[data-id='" + id + "']");

        if (!lien) return;

        selectionnerCategorie(lien);

        // Ouvrir tous les sous-menus ancêtres
        var ul = lien.closest("ul.category-children");

        while (ul) {

            ul.classList.remove("collapsed");

            var fleche = ul.parentElement.querySelector(
                ":scope > .category-link > .category-arrow");

            if (fleche) fleche.textContent = "▼";

            ul = ul.parentElement.closest("ul.category-children");
        }

        // Ouvrir aussi la catégorie elle-même si elle a des enfants
        var sousMenu = lien.parentElement.querySelector(
            ":scope > ul.category-children");

        if (sousMenu) {
            sousMenu.classList.remove("collapsed");
            var f = lien.querySelector(".category-arrow");
            if (f) f.textContent = "▼";
        }
    }


    // =========================================
    // 7. AFFICHER LES ARTICLES D'UNE CATEGORIE
    // =========================================

    var TAILLE_PAGE_CAT = 5;

    function chargerArticlesParCategorie(idCategorie) {

        var tbody = document.getElementById("tbodyArticles");
        var surPageCategorie =
            /\/articlesCategorie$/.test(window.location.pathname);
        var urlPage = window.contextPath
            + "/articlesCategorie?idCategorie=" + encodeURIComponent(idCategorie);

        // Autre page : navigation classique
        if (!tbody || !surPageCategorie) {
            window.location.href = urlPage;
            return;
        }

        fetch(window.contextPath + "/emplacements?idCategorie="
              + encodeURIComponent(idCategorie), {
            headers: { "Accept": "application/json" }
        })
        .then(function (response) {
            if (!response.ok) throw new Error("Erreur HTTP : " + response.status);
            return response.json();
        })
        .then(function (articles) {

            // Vider la recherche éventuelle
            var champ = document.getElementById("valeur");
            if (champ) champ.value = "";

            afficherListeCategorie(articles, 1);

            // Garder une URL rechargeable
            history.replaceState(null, "", urlPage);
        })
        .catch(function (error) {
            console.error("Erreur chargement articles par categorie :", error);
            window.location.href = urlPage;   // repli
        });
    }

    function afficherListeCategorie(articles, page) {

        var tbody      = document.getElementById("tbodyArticles");
        var compteur   = document.getElementById("compteurArticles");
        var pagServeur = document.getElementById("paginationServlet");
        var pagAjax    = document.getElementById("paginationAjax");

        var total   = articles.length;
        var nbPages = Math.max(1, Math.ceil(total / TAILLE_PAGE_CAT));
        page = Math.min(Math.max(page, 1), nbPages);

        var debut = (page - 1) * TAILLE_PAGE_CAT;
        var fin   = Math.min(debut + TAILLE_PAGE_CAT, total);

        // Compteur
        if (compteur) {
            compteur.textContent = total + " article(s) · Page "
                + (total === 0 ? 0 : page) + " / " + nbPages;
        }

        // Tableau
        tbody.innerHTML = "";

        if (total === 0) {
            var tr0 = document.createElement("tr");
            var td0 = document.createElement("td");
            td0.colSpan = 7;
            td0.textContent = "Aucun article à afficher.";
            tr0.appendChild(td0);
            tbody.appendChild(tr0);
        }

        articles.slice(debut, fin).forEach(function (a) {

            var tr = document.createElement("tr");

            function cellule(texte, classe) {
                var td = document.createElement("td");
                if (classe) td.className = classe;
                td.textContent =
                    (texte === null || texte === undefined) ? "" : texte;
                tr.appendChild(td);
            }

            cellule(a.codeArticle);
            cellule(a.designation);
            cellule(a.nomCategory);
            cellule(a.codeCategory);

            var prix = Number(a.prixVente);
            cellule(isFinite(prix)
                ? prix.toLocaleString("fr-FR", {
                      minimumFractionDigits: 2, maximumFractionDigits: 2 })
                : "", "num");

            cellule(a.stockActuel);

            var tdAction = document.createElement("td");
            var lienDetail = document.createElement("a");
            lienDetail.className = "btn-detail";
            lienDetail.textContent = "Détails";
            lienDetail.href = window.contextPath + "/article?codeArticle="
                + encodeURIComponent(a.codeArticle);
            tdAction.appendChild(lienDetail);
            tr.appendChild(tdAction);

            tbody.appendChild(tr);
        });

        // Pagination (côté navigateur)
        if (pagServeur) pagServeur.style.display = "none";

        if (pagAjax) {

            pagAjax.innerHTML = "";

            if (nbPages > 1) {

                pagAjax.style.display = "flex";

                var creerBouton = function (texte, cible, desactive, actif) {
                    var b = document.createElement("button");
                    b.type = "button";
                    b.textContent = texte;
                    b.disabled = desactive;
                    if (actif) b.classList.add("actif");
                    b.addEventListener("click", function () {
                        if (!desactive) afficherListeCategorie(articles, cible);
                    });
                    pagAjax.appendChild(b);
                };

                creerBouton("« Précédent", page - 1, page === 1, false);

                for (var p = 1; p <= nbPages; p++) {
                    creerBouton(String(p), p, false, p === page);
                }

                creerBouton("Suivant »", page + 1, page === nbPages, false);

            } else {
                pagAjax.style.display = "none";
            }
        }
    }

});