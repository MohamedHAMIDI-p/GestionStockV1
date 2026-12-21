package web;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.Impl.ArticleDaoImpl;
import dto.ArticleDto;
import service.ArticleService;
import service.Impl.ArticleServiceImpl;
import util.pageLire;

@WebServlet(name = "articlesCategorie",urlPatterns = "/articlesCategorie")
public class ArticlesParCategorieServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int TAILLE_PAGE = 5;

    private ArticleService articleService;

    @Override
    public void init() throws ServletException {
        articleService = new ArticleServiceImpl(new ArticleDaoImpl());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("idCategorie");

        // Pas de catégorie : retour à la liste complète
        if (idParam == null || idParam.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/accueil");
            return;
        }

        try {
            int idCategorie = Integer.parseInt(idParam.trim());

            List<ArticleDto> articleDtos =
                    articleService.findByCategorie(idCategorie);

            int total = articleDtos.size();
            int nbPages = Math.max(1, (int) Math.ceil(total / (double) TAILLE_PAGE));
            int page = pageLire.lireEntier(req.getParameter("page"), 1);
            page = Math.min(Math.max(page, 1), nbPages);
            int debut = (page - 1) * TAILLE_PAGE;
            int fin = Math.min(debut + TAILLE_PAGE, total);

            req.setAttribute("articles", articleDtos.subList(debut, fin));
            req.setAttribute("totalArticles", total);
            req.setAttribute("pageCourante", page);
            req.setAttribute("nbPages", nbPages);
            req.setAttribute("idCategorie", idCategorie);
            req.setAttribute("activePage", "emplacements");
            req.setAttribute("titrePage", "Emplacements articles");

            req.getRequestDispatcher("/EmplacemtSArticle.jsp").forward(req, resp);

        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "idCategorie invalide");
        } catch (SQLException e) {
            log("Erreur lors du chargement des articles par catégorie", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}