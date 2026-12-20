package web;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.CategoryDao;
import dao.Impl.CategoryDaoIpml;
import dto.CategoryDto;

import service.CategoryService;
import service.Impl.CategoryServiceImpl;
import util.JsonUtil;

@WebServlet(name = "categories",urlPatterns = "/categories")
public class CategoryServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CategoryService categoryService;

    @Override
    public void init() throws ServletException {
        CategoryDao categoryDao = new CategoryDaoIpml();
        categoryService = new CategoryServiceImpl(categoryDao);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // Récupérer toutes les catégories sous forme de DTO
            List<CategoryDto> categories =
                    categoryService.findAllCategoriesDto();

            // Chercher la catégorie racine
            CategoryDto racine = null;

            for (CategoryDto category : categories) {
                if (Integer.valueOf(1).equals(category.getId())) {
                    racine = category;
                }
            }

            if (racine == null) {
                throw new ServletException(
                        "La catégorie racine est introuvable."
                );
            }

            // Transformer l'arbre en JSON
            //String jsonCategories = JsonUtil.toPrettyJson(racine);

            // Envoyer le JSON à la JSP
            //request.setAttribute("jsonCategories", jsonCategories);
            
            request.setAttribute("racine", racine);

            request.getRequestDispatcher("Category.jsp").forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur lors de la récupération des catégories.", e
            );
        }
    }
}