package dao.Impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.ArticleDao;
import dto.ArticleDetailDto;
import dto.ArticleDto;
import exception.TvaArticle;
import model.Article;

public class ArticleDaoImpl implements ArticleDao {

	@Override
	public void saveArticle(Article a) throws SQLException {

		String sql="INSERT INTO article (codeArticle,designation,idCategory,idFournisseur,dateCreation,dateModification,prixAchatArticle,prixVenteArticle,prixRevient,tvaArticle,stockActuel) VALUES (?,?,?,?,NOW(), NOW(),?,?,?,?,?)";
		Connection cn=util.utilConnexion.getConn();
		PreparedStatement ps = cn.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);
		ps.setString(1, a.getCodeArticle());
		ps.setString(2, a.getDesignation());
		ps.setInt(3, a.getIdCategory());
		ps.setInt(4, a.getIdFournisseur());
		//ps.setTimestamp(5, (Timestamp) a.getDateCreation());
		//ps.setTimestamp(6, (Timestamp) a.getDateModification());
		ps.setDouble(5, a.getPrixAchatArticle());
		ps.setDouble(6, a.getPrixVenteArticle());
		ps.setDouble(7, a.getPrixRevient());
		ps.setDouble(8, a.getTvaArticle().getTaux());
		ps.setInt(9, a.getStockActuel());
		ps.executeUpdate();
		ResultSet keys=ps.getGeneratedKeys();
		if(keys.next()) {
			a.setId(keys.getInt(1));
		}
		ps.close();
	}

	@Override 
	public Article FindArticlebyCodeArticle(String codeArticle) throws SQLException {
		
		String sql="select * from article where codeArticle = ?";
		try(Connection cn=util.utilConnexion.getConn();
		PreparedStatement ps =cn.prepareStatement(sql))
		{	
		ps.setString(1, codeArticle);
		try (ResultSet rs =ps.executeQuery())
		{
			return rs.next()? mapArticle(rs): null;
		}
		}
	}

	@Override
	public ArticleDetailDto FindArtDetbyCodeArticle(String codeArticle) throws SQLException {

		String sql="SELECT a.codeArticle, a.designation, a.prixAchatArticle, a.prixVenteArticle, "
				+ "a.prixRevient, a.tvaArticle,a.stockActuel, a.dateCreation, a.dateModification, "
				+ "c.nomCategory,f.cnuf, f.nomFournisseur , a.idFournisseur "
				+ "FROM article a "
				+ "LEFT JOIN category c ON a.idCategory = c.id "
				+ "LEFT JOIN fournisseur f ON a.idFournisseur = f.id "
				+ "WHERE a.codeArticle = ? ";
		try (Connection cn=util.utilConnexion.getConn();
				PreparedStatement ps=cn.prepareStatement(sql))
		{
			ps.setString(1,codeArticle );
			try (ResultSet rs=ps.executeQuery())
				{
				if(rs.next()) {
					ArticleDetailDto a=new ArticleDetailDto();
					a.setCodeArticle(rs.getString("codeArticle"));
					a.setDesignation(rs.getString("designation"));
					a.setPrixAchatArticle(rs.getDouble("prixAchatArticle"));
					a.setPrixVenteArticle(rs.getDouble("prixVenteArticle"));
					a.setPrixRevient(rs.getDouble("prixRevient"));
					a.setTvaArticle(TvaArticle.fromTaux(rs.getInt("tvaArticle")));
					a.setDateCreation(rs.getTimestamp("dateCreation"));
					a.setDateModification(rs.getTimestamp("dateModification"));
					a.setNomCategory(rs.getString("nomCategory"));
					a.setCnufFournisseur(rs.getString("cnuf"));
					a.setNomFournisseur(rs.getString("nomFournisseur"));
					a.setStockActuel(rs.getInt("stockActuel"));
					a.setIdFournisseur(rs.getInt("idFournisseur"));
					
					return a;
	
				}
				return null;
				}
		}
	}
	@Override
	public List<Article> findAllArticle() throws SQLException {
		
		List<Article> listArticle=new ArrayList<Article>();
		String sql="select * from article order by codeArticle asc";
		try (Connection cn=util.utilConnexion.getConn();
				PreparedStatement ps=cn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()){
					while(rs.next()) {
						listArticle.add(mapArticle(rs));
					}
				}
		return listArticle;
	}

	@Override
	public List<ArticleDto> findAllArticleDto() throws SQLException {

		List<ArticleDto> lisArtdto = new ArrayList<ArticleDto>();
		String sql="SELECT a.codeArticle, a.designation, "
	            + "a.prixVenteArticle, a.tvaArticle, "
				+"a.stockActuel,"
	            + "f.cnuf,c.nomCategory, f.nomFournisseur "
	            + "FROM article a "
	            + "LEFT JOIN category c ON a.idCategory = c.id "
	            + "LEFT JOIN fournisseur f ON a.idFournisseur = f.id "
	            + "ORDER BY a.codeArticle ASC";
		
		try (Connection cn=util.utilConnexion.getConn();
				PreparedStatement ps =cn.prepareStatement(sql);
						ResultSet rs=ps.executeQuery()){
			while(rs.next()) {
				ArticleDto artDto = new ArticleDto();
				artDto.setCodeArticle(rs.getString("codeArticle"));
				artDto.setDesignation(rs.getString("designation"));
				artDto.setPrixVente(rs.getDouble("prixVenteArticle"));
				artDto.setTvaArt(TvaArticle.fromTaux(rs.getInt("tvaArticle")));
				artDto.setCnufFournisseur(rs.getString("cnuf"));
				artDto.setNomCategory(rs.getString("nomCategory"));
				artDto.setNomFournisseur(rs.getString("nomFournisseur"));
				artDto.setStockActuel(rs.getInt("stockActuel"));
				lisArtdto.add(artDto);
			}
		}
		
		return lisArtdto;
	}
	
	
	@Override
	public List<ArticleDto> rechercherArticles(String type, String valeur)
	        throws SQLException {

	    String colonne;

	    switch (type) {

	        case "code":
	            colonne = "a.codeArticle";
	            break;

	        case "designation":
	            colonne = "a.designation";
	            break;

	        case "categorie":
	            colonne = "c.nomCategory";
	            break;

	        case "fournisseur":
	            colonne = "f.nomFournisseur";
	            break;

	        default:
	            throw new IllegalArgumentException("Critère de recherche invalide");
	    }

	    String sql = "SELECT a.codeArticle, a.designation, "
	            + "a.prixVenteArticle, a.tvaArticle, a.stockActuel, "
	            + "f.cnuf, c.nomCategory, f.nomFournisseur "
	            + "FROM article a "
	            + "LEFT JOIN category c ON a.idCategory = c.id "
	            + "LEFT JOIN fournisseur f ON a.idFournisseur = f.id "
	            + "WHERE " + colonne + " LIKE ? "
	            + "ORDER BY a.codeArticle ASC";

	    List<ArticleDto> liste = new ArrayList<>();

	    try (Connection cn = util.utilConnexion.getConn();
	         PreparedStatement ps = cn.prepareStatement(sql)) {

	        ps.setString(1, "%" + valeur + "%");

	        try (ResultSet rs = ps.executeQuery()) {

	            while (rs.next()) {

	                ArticleDto dto = new ArticleDto();

	                dto.setCodeArticle(rs.getString("codeArticle"));
	                dto.setDesignation(rs.getString("designation"));
	                dto.setPrixVente(rs.getDouble("prixVenteArticle"));
	                dto.setTvaArt(TvaArticle.fromTaux(rs.getInt("tvaArticle")));
	                dto.setCnufFournisseur(rs.getString("cnuf"));
	                dto.setNomCategory(rs.getString("nomCategory"));
	                dto.setNomFournisseur(rs.getString("nomFournisseur"));
	                dto.setStockActuel(rs.getInt("stockActuel"));

	                liste.add(dto);
	            }
	        }
	    }

	    return liste;
	}

	@Override
	public List<ArticleDto> findByCategorieRecursive(int idCategorie) throws SQLException {

		String sql = "WITH RECURSIVE cat_tree AS ( "
		           + "  SELECT id FROM category WHERE id = ? "
		           + "  UNION ALL "
		           + "  SELECT c.id FROM category c "
		           + "  INNER JOIN cat_tree ct ON c.parent_id = ct.id ) "
		           + "SELECT a.id, a.codeArticle, a.designation, a.idCategory, "
		           + "       c.nomCategory, c.codeCategory, "
		           + "       a.prixVenteArticle, a.stockActuel "
		           + "FROM article a INNER JOIN category c ON c.id = a.idCategory "
		           + "WHERE a.idCategory IN (SELECT id FROM cat_tree) "
		           + "ORDER BY a.codeArticle";

	    List<ArticleDto> liste = new ArrayList<>();

	    try (Connection cn = util.utilConnexion.getConn();
	         PreparedStatement ps = cn.prepareStatement(sql)) {

	        ps.setInt(1, idCategorie);

	        try (ResultSet rs = ps.executeQuery()) {
	            while (rs.next()) {
	                ArticleDto a = new ArticleDto();
	                a.setIdArticle((rs.getInt("id")));;
	                a.setCodeArticle(rs.getString("codeArticle"));
	                a.setDesignation(rs.getString("designation"));
	                a.setIdCategory(rs.getInt("idCategory"));
	                a.setNomCategory(rs.getString("nomCategory"));
	                a.setCodeCategory(rs.getString("codeCategory"));
	                a.setPrixVente(rs.getDouble("prixVenteArticle"));
	                a.setStockActuel(rs.getInt("stockActuel"));
	                liste.add(a);
	            }
	        }
	    }
	    return liste;
	}
	
	
	@Override
	public void updateArticle(Article a) {
		
	}

	@Override
	public void deleteArticle(int idArticle) {
		
	}
	
	private Article mapArticle(ResultSet rs) throws SQLException {
		
		Article a=new Article();
		a.setId(rs.getInt("id"));
		a.setCodeArticle(rs.getString("codeArticle"));
		a.setDesignation(rs.getString("designation"));
		a.setIdCategory(rs.getInt("idCategory"));
		a.setIdFournisseur(rs.getInt("idFournisseur"));
		a.setDateCreation(rs.getTimestamp("dateCreation"));
		a.setDateModification(rs.getTimestamp("dateModification"));
		a.setPrixAchatArticle(rs.getDouble("prixAchatArticle"));
		a.setPrixVenteArticle(rs.getDouble("prixVenteArticle"));
		a.setPrixRevient(rs.getDouble("prixRevient"));
		a.setTvaArticle(TvaArticle.fromTaux(rs.getInt("tvaArticle")));
		a.setStockActuel(rs.getInt("stockActuel"));
		return a;
		
	}
	
}
