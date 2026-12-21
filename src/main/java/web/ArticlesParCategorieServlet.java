package web;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.Impl.ArticleDaoImpl;
import dao.Impl.CategoryDaoIpml;
import dto.ArticleDto;
import model.Category;
import service.ArticleService;
import service.CategoryService;
import service.Impl.ArticleServiceImpl;
import service.Impl.CategoryServiceImpl;
import util.JsonUtil;
import util.pageLire;

@WebServlet(name = "articlesCategorie",urlPatterns = "/articlesCategorie")
public class ArticlesParCategorieServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int TAILLE_PAGE = 5;

    private ArticleService articleService;
    private CategoryService categoryService;

    @Override
    public void init() throws ServletException {
        articleService = new ArticleServiceImpl(new ArticleDaoImpl());
        categoryService = new CategoryServiceImpl(new CategoryDaoIpml());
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
            req.setAttribute("categories", categoryService.findAllCategoriesDto());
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
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
    		throws ServletException, IOException {

    	request.setCharacterEncoding("UTF-8");
    	String nom=request.getParameter("nomCategory");
    	String parent=request.getParameter("parentCategory");
    	String debut=request.getParameter("dateDebut");
    	String fin=request.getParameter("dateFin");
    	
    	try {
    	if(nom==null || nom.trim().isEmpty()) {
    		JsonUtil.repondreJson(response, 
    				HttpServletResponse.SC_BAD_REQUEST, 
    				JsonUtil.erreurJson("Nom vide", "CATEGORY_CREATE_ERROR"));
    		return;
    	}
    	
    	int parentId=Integer.parseInt(parent.trim());
    	
    	Category c=new Category();
    	c.setNomCategory(nom);
    	c.setParentId(parentId);
    	
    	if(debut != null && !debut.isEmpty()) {
    		c.setDateDebutValidite(Date.valueOf(debut));
    	}
    	if(fin !=null && !fin.isEmpty()) {
    		c.setDateFinValidite(Date.valueOf(fin));
    	}
    	categoryService.ajouterCategory(c);
    	
    	response.sendRedirect(request.getContextPath()+"/articlesCategorie?idCategorie=" + parentId);
    	}catch (Exception e) {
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