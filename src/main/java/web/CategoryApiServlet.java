package web;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.ArticleDao;
import dao.CategoryDao;
import dao.Impl.ArticleDaoImpl;
import dao.Impl.CategoryDaoIpml;
import dto.ArticleDto;
import dto.CategoryDto;
import service.ArticleService;
import service.CategoryService;
import service.Impl.ArticleServiceImpl;
import service.Impl.CategoryServiceImpl;
import util.JsonUtil;

@WebServlet("/emplacements")
public class CategoryApiServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CategoryService categoryService;
    private ArticleService articleService;

    @Override
    public void init() throws ServletException {

        CategoryDao categoryDao = new CategoryDaoIpml();
        categoryService = new CategoryServiceImpl(categoryDao);

        ArticleDao articleDao = new ArticleDaoImpl();
        articleService = new ArticleServiceImpl(articleDao);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String idParam = request.getParameter("idCategorie");

        try {

            // =====================================================
            // CAS 1 : articles d'une catégorie (et de ses enfants)
            // URL : /emplacements?idCategorie=2
            // =====================================================
            if (idParam != null && !idParam.trim().isEmpty()) {

                int idCategorie = Integer.parseInt(idParam.trim());

                List<ArticleDto> articles =
                        articleService.findByCategorie(idCategorie);

                response.getWriter().write(JsonUtil.toPrettyJson(articles));
                return;
            }

            // =====================================================
            // CAS 2 : arbre des catégories (menu)
            // URL : /emplacements
            // =====================================================
            List<CategoryDto> categories =
                    categoryService.findAllCategoriesDto();

            CategoryDto racine = null;

            for (CategoryDto category : categories) {
                if (Integer.valueOf(1).equals(category.getId())) {
                    racine = category;
                    break;
                }
            }

            if (racine == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write(
                    "{\"erreur\":\"Catégorie racine introuvable\"}"
                );
                return;
            }

            response.getWriter().write(JsonUtil.toPrettyJson(racine));

        } catch (NumberFormatException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                "{\"erreur\":\"idCategorie invalide\"}"
            );

        } catch (SQLException e) {

            getServletContext().log(
                "Erreur lors du chargement des données", e
            );

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(
                "{\"erreur\":\"Erreur serveur lors du chargement des données\"}"
            );
        }
    }
}