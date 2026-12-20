package dao.Impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import dao.CategoryDao;
import model.Category;

public class CategoryDaoIpml implements CategoryDao {
	
	@Override
	public List<Category> findAllCategories() throws SQLException {
		// TODO Auto-generated method stub

		
		List<Category> listCategory=new ArrayList<Category>();
		String sql="select * from category ORDER BY id";
		try(Connection cn=util.utilConnexion.getConn();
				PreparedStatement ps=cn.prepareStatement(sql);
				ResultSet rs=ps.executeQuery()){
			
						while(rs.next()) {
							
							Category category=new Category();
							
							category.setId(rs.getInt("id"));
							category.setNomCategory(rs.getString("nomCategory"));
							category.setCodeCategory(rs.getString("codeCategory"));
							
							int parentId = rs.getInt("parent_id");
							
							if(rs.wasNull()) {
								category.setParentId(null);
							}else {
								category.setParentId(parentId);
							}
							category.setDateDebutValidite(
									rs.getTimestamp("dateDebutValidite")
									);
							category.setDateFinValidite(
									rs.getTimestamp("dateFinValidite")
									);
							category.setDateCreation(
									rs.getTimestamp("dateCreation")
									);
							category.setDateModification(
									rs.getTimestamp("dateModification")
									);
							category.setEnfants(new ArrayList<>());
							listCategory.add(category);
						}
		}
		
		for(Category enfant : listCategory) {
			if(enfant.getParentId()!=null) {
				for(Category parent : listCategory) {
					if(parent.getId()==enfant.getParentId()) {
						enfant.setParent(parent);
						parent.getEnfants().add(enfant);
					}
				}
			}
		}
		
		return listCategory;
	}

	@Override
	public Category findById(int id) throws SQLException {
		// TODO Auto-generated method stub
		
		String sql="select * from category where id = ?";
		try(Connection cn=util.utilConnexion.getConn();
				PreparedStatement ps=cn.prepareStatement(sql)){
			ps.setInt(1, id);
			try(ResultSet rs=ps.executeQuery()){
				return rs.next() ? mapCategory(rs) : null;
			}
		}
	}

	@Override
	public Category findBycodeCategory(String codeCategory) throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void saveCategory(Category category) throws SQLException {
		// TODO Auto-generated method stub
		
		String sql="INSERT INTO category (nomCategory, codeCategory, parent_id,dateDebutValidite, dateFinValidite) VALUES (?,?,?,?,?)";
		try(Connection cn=util.utilConnexion.getConn();
				PreparedStatement ps=cn.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
			ps.setString(1, category.getNomCategory());
			ps.setString(2, category.getCodeCategory());
			if(category.getParentId()==null) {
				ps.setNull(3, java.sql.Types.INTEGER);
			}else {
				ps.setInt(3, category.getParentId());
			}
			ps.setDate(4,
					new Date(category.getDateDebutValidite().getTime()));
			ps.setDate(5,
					new Date(category.getDateFinValidite().getTime()));
			ps.executeUpdate();
		}
		
	}

	@Override
	public void updateCategory(Category category) throws SQLException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void deleteCategory(int id) throws SQLException {
		// TODO Auto-generated method stub
		
	}


	private Category mapCategory(ResultSet rs) throws SQLException 
	{
		Category category= new Category();
		category.setId(rs.getInt("id"));
		category.setNomCategory(rs.getString("nomCategory"));
		category.setCodeCategory(rs.getString("codeCategory"));
		int parentId=rs.getInt("parent_id");
		if(rs.wasNull()) {
			category.setParentId(null);
		}else {
			category.setParentId(parentId);
		}
		category.setDateDebutValidite(rs.getTimestamp("dateDebutValidite"));
		category.setDateFinValidite(rs.getTimestamp("dateFinValidite"));
		category.setDateCreation(rs.getTimestamp("dateCreation"));
		category.setDateModification(rs.getTimestamp("dateModification"));
		return category;
	}

}
