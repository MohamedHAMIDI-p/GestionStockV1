
package dto;

import java.util.ArrayList;
import java.util.List;

import model.Category;

public class CategoryDto {

    private Integer id;
    private String codeCategory;
    private String nomCategory;
    private List<CategoryDto> enfants;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public List<CategoryDto> getEnfants() {
        return enfants;
    }

    public void setEnfants(List<CategoryDto> enfants) {
        this.enfants = enfants;
    }

    // Conversion Model vers DTO
    public static CategoryDto fromEntity(Category category) {

        if (category == null) {
            return null;
        }

        CategoryDto dto = new CategoryDto();

        dto.setId(category.getId());
        dto.setCodeCategory(category.getCodeCategory());
        dto.setNomCategory(category.getNomCategory());

        // Conversion récursive des enfants
        List<CategoryDto> enfantsDto = new ArrayList<>();

        if (category.getEnfants() != null) {

            for (Category enfant : category.getEnfants()) {

                enfantsDto.add(fromEntity(enfant));
            }
        }

        dto.setEnfants(enfantsDto);

        return dto;
    }

    // Conversion d'une liste Model vers une liste DTO
    public static List<CategoryDto> fromEntityList(
            List<Category> categories) {

        List<CategoryDto> result = new ArrayList<>();

        if (categories != null) {

            for (Category category : categories) {

                result.add(fromEntity(category));
            }
        }

        return result;
    }
}
