package dao;

import java.sql.SQLException;
import java.util.List;

import model.Category;

public interface CategoryDao {
	
	List<Category> findAllCategories() throws SQLException;
	Category findById(int id) throws SQLException;
	Category findBycodeCategory(String codeCategory) throws SQLException;
	void saveCategory(Category category) throws SQLException;
	void updateCategory(Category category) throws SQLException;
	void deleteCategory(int id) throws SQLException;
}
