package service;

import java.sql.SQLException;
import java.util.List;

import dto.CategoryDto;
import model.Category;

public interface CategoryService {
	
	public List<CategoryDto> findAllCategoriesDto() throws SQLException;
	void ajouterCategory(Category category) throws SQLException;

}
