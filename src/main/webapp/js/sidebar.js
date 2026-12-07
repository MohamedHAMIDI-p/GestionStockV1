
document.addEventListener("DOMContentLoaded", function () {

    const boutons = document.querySelectorAll(".menu-toggle");

    boutons.forEach(function (bouton) {

        const menuId = bouton.getAttribute("aria-controls");
        const menu = document.getElementById(menuId);

        if (!menu) return;

        // Synchroniser l'état initial avec le JSP
        const ouvert = bouton.getAttribute("aria-expanded") === "true";

        menu.classList.toggle("collapsed", !ouvert);

        // Gestion ouverture / fermeture
        bouton.addEventListener("click", function () {

            const actuellementOuvert =
                bouton.getAttribute("aria-expanded") === "true";

            const nouvelEtat = !actuellementOuvert;

            bouton.setAttribute(
                "aria-expanded",
                String(nouvelEtat)
            );

            menu.classList.toggle(
                "collapsed",
                !nouvelEtat
            );

        });

    });

});
