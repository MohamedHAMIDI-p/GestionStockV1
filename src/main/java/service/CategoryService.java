package service;

import java.sql.SQLException;
import java.util.List;

import dto.CategoryDto;

public interface CategoryService {
	
	public List<CategoryDto> findAllCategoriesDto() throws SQLException;

}
