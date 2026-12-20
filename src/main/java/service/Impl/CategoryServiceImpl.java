package service.Impl;

import java.sql.SQLException;
import java.util.List;

import dao.ArticleDao;
import dao.CategoryDao;
import dto.CategoryDto;
import model.Article;
import model.Category;
import service.CategoryService;

public class CategoryServiceImpl implements CategoryService {
	
	private CategoryDao categoryDao;
	private ArticleDao articleDao;

    public CategoryServiceImpl(CategoryDao categoryDao,ArticleDao articleDao) {
        this.categoryDao = categoryDao;
        this.articleDao=articleDao;
    }

	@Override
	public List<CategoryDto> findAllCategoriesDto() throws SQLException {

		List<Category> categories = categoryDao.findAllCategories();
        return CategoryDto.fromEntityList(categories);
	}
	
	public String genererCodeCategory(Integer parentId) throws SQLException {

	    if (parentId == null) {
	        throw new IllegalArgumentException(
	            "Une catégorie doit avoir un parent."
	        );
	    }

	    // Récupérer le parent
	    Category parent = categoryDao.findById(parentId);

	    if (parent == null) {
	        throw new IllegalArgumentException(
	            "La catégorie parent n'existe pas."
	        );
	    }

	    String codeParent = parent.getCodeCategory();

	    // Cas particulier : les enfants de RACINE commencent par P01
	    String prefixe;

	    if ("P00".equals(codeParent)) {
	        prefixe = "P01";
	    } else {
	        prefixe = codeParent;
	    }

	    // Récupérer les catégories existantes
	    List<Category> categories = categoryDao.findAllCategories();

	    int numeroMax = 0;

	    for (Category category : categories) {

	        // Vérifier que la catégorie appartient au parent concerné
	        if (parentId.equals(category.getParentId())
	                && category.getCodeCategory() != null
	                && category.getCodeCategory().startsWith(prefixe)) {

	            String code = category.getCodeCategory();

	            // Extraire les deux derniers chiffres
	            String suffixe = code.substring(prefixe.length());

	            if (suffixe.length() == 2 && suffixe.matches("\\d{2}")) {

	                int numero = Integer.parseInt(suffixe);

	                if (numero > numeroMax) {
	                    numeroMax = numero;
	                }
	            }
	        }
	    }

	    // Incrémenter le dernier numéro
	    int prochainNumero = numeroMax + 1;

	    if (prochainNumero > 99) {
	        throw new IllegalStateException(
	            "Le nombre maximum de sous-catégories est atteint."
	        );
	    }

	    return prefixe + String.format("%02d", prochainNumero);
	}

	public void ajouterCategory(Category category) throws SQLException {

	    String code = genererCodeCategory(category.getParentId());

	    category.setCodeCategory(code);

	    categoryDao.saveCategory(category);
	}
}