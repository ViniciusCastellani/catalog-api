package io.github.ViniciusCastellani.catalog_api.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Document(collection = "catalogues")
@Data
@NoArgsConstructor
public class Catalogue {
	@Id
	private String id;

	@Indexed
	private String userId;

	private String title;
	private boolean isTemplate;
	private String coverImageUrl;

	@LastModifiedDate
	private LocalDateTime updatedAt;

	@CreatedDate
	private LocalDateTime createdAt;

	private PageSettings pageSettings = new PageSettings();
	private Map<String, CatalogueElement> catalogElements = new HashMap<>();

	public void addElement(CatalogueElement element) {
		if (element != null && element.getId() != null) {
			this.catalogElements.put(element.getId(), element);
		}
	}

	public boolean removeElement(String elementId) {
		if (this.catalogElements.isEmpty()) {
			return false;
		}
		else if (this.catalogElements.remove(elementId) != null){
			return true;
		}
		else {
			return false;
		}
	}

	public void updatePageSettings(PageSettings settings) {
		if (settings != null) {
			this.pageSettings = settings;
		}
	}

	public void renameTitle(String newTitle) {
		if (newTitle != null && !newTitle.isEmpty()) {
			this.title = newTitle;
		}
	}
}
