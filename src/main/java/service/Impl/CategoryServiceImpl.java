package service.Impl;

import java.sql.SQLException;
import java.util.List;

import dao.CategoryDao;
import dto.CategoryDto;
import exception.EntityNotFoundException;
import exception.ErreurCodes;
import model.Category;
import service.CategoryService;

public class CategoryServiceImpl implements CategoryService {
	
	private CategoryDao categoryDao;

    public CategoryServiceImpl(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

	@Override
	public List<CategoryDto> findAllCategoriesDto() throws SQLException {

		List<Category> categories = categoryDao.findAllCategories();
        return CategoryDto.fromEntityList(categories);
	}

	@Override
	public void ajouterCategory(Category category) throws SQLException {
		// TODO Auto-generated method stub
		
		String code=genererCodeCategory(category.getParentId());
		category.setCodeCategory(code);
		categoryDao.saveCategory(category);
	}

	private String genererCodeCategory(Integer parentId) throws SQLException {
		
		if(parentId==null) {
			throw new EntityNotFoundException("Category parent ID null", ErreurCodes.CATEGORY_NOT_FOUND);
		}
		
		Category parent=categoryDao.findById(parentId);
		
		if(parent==null) {
			throw new EntityNotFoundException("Parent Not Exist", ErreurCodes.CATEGORY_NOT_FOUND);
		}
		
		String codeParent=parent.getCodeCategory();
		// les enfant commance par P01
		String prefixe;
		
		if("P00".equals(codeParent)) {
			prefixe="P01";
		}else {
			prefixe=codeParent;
		}
		
		if("P01".equals(codeParent)) {
			prefixe="P01";
		}else {
			prefixe=codeParent;
		}
		
		// creer liste des category existants
		List<Category> categories=categoryDao.findAllCategories();
		int numeroMax=0;
		
		for(Category category : categories) {
			if(parentId.equals(category.getParentId())
					&& category.getCodeCategory() !=null
					&& category.getCodeCategory().startsWith(prefixe)) {
				String code=category.getCodeCategory();
				String suffixe=code.substring(prefixe.length());
				if(suffixe.length()== 2 && suffixe.matches("\\d{2}")) {
					int numero= Integer.parseInt(suffixe);
					if(numero>numeroMax) {
						numeroMax=numero;
					}
				}
			}
		}
		
		int prochainNumero =numeroMax+1;
		if(prochainNumero>99) {
			throw new IllegalStateException("Le nombre maximum de sous-catégories est atteint.");
		}
		
		return prefixe+String.format("%02d", prochainNumero);
	}
	
}