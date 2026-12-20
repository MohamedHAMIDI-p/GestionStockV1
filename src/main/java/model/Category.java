package model;

import java.util.Date;
import java.util.List;

public class Category extends AbstractEntity {

	private static final long serialVersionUID = 1L;
	
	private String codeCategory;
	private String nomCategory;
	
	private Integer parentId;
	
	private Date dateDebutValidite;
	private Date dateFinValidite;
	
	private Category parent;
	private List<Category> enfants;
	
	public Category() {}

	public Category(String nomCategory, Integer parentId,Date dateDebutValidite, Date dateFinValidite) {
		this.nomCategory = nomCategory;
		this.parentId = parentId;
		this.dateDebutValidite = dateDebutValidite;
		this.dateFinValidite = dateFinValidite;
	}
	
	public Category(int id, Date dateCreation, Date dateModification, String nomCategory, Integer parentId,
			Date dateDebutValidite, Date dateFinValidite) {
		super(id, dateCreation, dateModification);
		this.nomCategory = nomCategory;
		this.parentId = parentId;
		this.dateDebutValidite = dateDebutValidite;
		this.dateFinValidite = dateFinValidite;
	}



	public String getCodeCategory() {
		return codeCategory;
	}

	public void setCodeCategory(String codeCategory) {
		this.codeCategory = codeCategory;
	}

	public String getNomCategory() {
		return nomCategory;
	}

	public void setNomCategory(String nomCategory) {
		this.nomCategory = nomCategory;
	}

	public Integer getParentId() {
		return parentId;
	}

	public void setParentId(Integer parentId) {
		this.parentId = parentId;
	}

	public Date getDateDebutValidite() {
		return dateDebutValidite;
	}

	public void setDateDebutValidite(Date dateDebutValidite) {
		this.dateDebutValidite = dateDebutValidite;
	}

	public Date getDateFinValidite() {
		return dateFinValidite;
	}

	public void setDateFinValidite(Date dateFinValidite) {
		this.dateFinValidite = dateFinValidite;
	}

	public Category getParent() {
		return parent;
	}

	public void setParent(Category parent) {
		this.parent = parent;
	}

	public List<Category> getEnfants() {
		return enfants;
	}

	public void setEnfants(List<Category> enfants) {
		this.enfants = enfants;
	}
	
}
