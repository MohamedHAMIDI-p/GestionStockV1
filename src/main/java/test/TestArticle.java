package test;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import dao.ArticleDao;
import dao.CategoryDao;
import dao.ClientDao;
import dao.FournisseurDao;
import dao.Impl.ArticleDaoImpl;
import dao.Impl.CategoryDaoIpml;
import dao.Impl.ClientDaoImpl;
import dao.Impl.FournisseurDaoImpl;
import dao.Impl.mvtStockImpl;
import dto.ArticleDetailDto;
import dto.ArticleDto;
import dto.CategoryDto;
import dto.ClientDto;
import dto.mvtStockDto;
import exception.TvaArticle;
import model.Article;
import model.Category;
import model.Fournisseur;
import model.client;
import service.ArticleService;
import service.CategoryService;
import service.ClientService;
import service.FournisseurService;
import service.MvtStockService;
import service.Impl.ArticleServiceImpl;
import service.Impl.CategoryServiceImpl;
import service.Impl.ClientServiceImpl;
import service.Impl.FournisseurServiceImpl;
import service.Impl.MvtStockServiceImpl;
import util.JsonUtil;

public class TestArticle {

	public static void main(String[] args) throws Exception {
		
		ArticleDao dao = new ArticleDaoImpl();
		ClientDao clientDao= new ClientDaoImpl();
		MvtStockService ms = new MvtStockServiceImpl(dao, new mvtStockImpl(),clientDao);
		FournisseurDao daoFour= new FournisseurDaoImpl();
		FournisseurService serviceFour=new FournisseurServiceImpl(daoFour);
		ArticleService service=new ArticleServiceImpl(dao);
		ClientService secrviceClient=new ClientServiceImpl(clientDao);
		List<Article> lisArt=service.findListArticle();
		List<ArticleDto> listArtDto=service.findListArticleDto();
		CategoryDao categoryDao=new CategoryDaoIpml();
		CategoryService categoryService=new CategoryServiceImpl(categoryDao);
		List<CategoryDto> listDtoCategories;
		ArticleDetailDto article;
		try {
			System.out.println("===============Debut Ajouter Category==================");
			Category category= new Category("PPR TM TUBE",23,
			java.sql.Date.valueOf("2026-12-20"), 
			java.sql.Date.valueOf("2026-12-25"));
			System.out.println(category.getNomCategory());
			System.out.println(category.getParentId());
			System.out.println(category.getDateDebutValidite());
			System.out.println(category.getDateFinValidite());
			//categoryService.ajouterCategory(category);
			System.out.println("===============Fin Ajourte Category==================");
			System.out.println("===============List Category==================");
			//Recuperation la listes depuis la base de donnes
			listDtoCategories=categoryService.findAllCategoriesDto();
			for(CategoryDto catDTO : listDtoCategories) {
				if (catDTO.getId() == 1) {
			        System.out.println(JsonUtil.toPrettyJson(catDTO));
			    }
			}
			System.out.println("===============Fin Category==================");			
			System.out.println("===============Ajouter Client==================");
			//ClientDto clientDto=new ClientDto("C008","HAMIDI","ACHRAF");
			//secrviceClient.ajouterClient(clientDto);
			client C11=new client();
			ClientDto C1=null;
			C1.fromEntity(C11);
			C1=secrviceClient.findByCodeClientSer("COMPTOIR");
			List<client> listeClient=secrviceClient.findListClientALL();
			System.out.println("Nombre List Client : "+listeClient.size());
			System.out.println(JsonUtil.toPrettyJson(C1));
			for(client c: listeClient) {
				//System.out.println(JsonUtil.toPrettyJson(c));
			}
			System.out.println("================================================");
			System.out.println("===============Ajouter Fournisseur==================");
			Fournisseur f=new Fournisseur("F008", "Fournisseur SAvon", "Hamza","066633167","120", "ERRACHIDIA","abdelhadiHamidi@test.example","32323133243525", new Date(),new Date());
			//serviceFour.ajouterFournisseur(f);
			serviceFour.trouverFournisseur("F008");
			System.out.println("=============Afficher Fournisseur====================");	
			//System.out.println(JsonUtil.toPrettyJson(f));
			System.out.println("================================================");
			System.out.println("===============Ajouter Article==================");
			Article a= new Article("ART0221","embout male 40*50*11/4 pvc pression",3,2,new Date(),new Date());
			a.setPrixAchatArticle(20);
			a.setPrixVenteArticle(35);
			a.setPrixRevient(2);
			a.setTvaArticle(TvaArticle.fromTaux(7));
			//a.setIdCategory(3);
			//a.setIdFournisseur(1);
			//service.ajouterArticle(a);
			
			System.out.println("================================================");
			System.out.println("=============Afficher Article====================");	
			article = service.trouverDetailArticle("ART016");
			System.out.println("=============Article JSON====================");
			//System.out.println(JsonUtil.toPrettyJson(article));
			System.out.println("=============Article normal====================");
			//System.out.println(a);
			System.out.println("=============Article ToSting====================");
			//System.out.println(a.toString());
			System.out.println("================================================");
			System.out.println("===============Afficher Liste Article====================");
			System.out.println("Nombre Article Trouves : "+lisArt.size());
			//System.out.println(JsonUtil.toPrettyJson(lisArt));
			System.out.println("================================================");
			System.out.println("===================Mouvements====================");
			 article =service.trouverDetailArticle("ART002");
			 //System.out.println(JsonUtil.toPrettyJson(article));
			//ms.enregistrerMvtStock("ART002", TypeMvtStock.reception, 10, null, null, "BR-0002", null);
			//ms.enregistrerMvtStock("ART002", TypeMvtStock.retourEntre, 30, null, null, "FAC-0002", null);
			/*ms.enregistrerMvtStock("ART002", TypeMvtStock.CORRECTION_INVENTAIRE_PLUS,20, MotifCorrection.PEREMPTION, null, null,
					"Ajuster le stock");*/
			// ms1 = new MvtStockServiceImpl(new ArticleDaoImpl(), new mvtStockImpl());
			List<mvtStockDto> msList=ms.historique("ART002");
			System.out.println("Nombre movement of list : "+msList.size());
			/*for(mvtStockDto mvt:msList) {
				System.out.println(JsonUtil.toPrettyJson(mvt));
			}*/
			System.out.println();
			System.out.println("================================================");
			System.out.println("================Liste Article DTO================");
			System.out.println("Nombre Article of list : "+listArtDto.size());
			for(ArticleDto dto:listArtDto) {
				//System.out.println(util.JsonUtil.toPrettyJson(dto));
			}
			
			for(ArticleDto dtoo:listArtDto) {
				//System.out.println(dtoo);
			}
			//System.out.println(JsonUtil.toPrettyJson(listArtDto));
			System.out.println("================================================");
			}catch(Exception e) {
			System.out.println(e.getMessage());
			
		}
	}
}
