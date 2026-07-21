package io.github.ViniciusCastellani.catalog_api.models;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CatalogueElement {
	private String id;
	private String type;
	private String content;
	private int posX;
	private int posY;
	private Integer width;
	private Integer height;
	private String textColor = "#FFFFFF";
	private String fontFamily = "serif";
	private Integer fontSize = 16;
	private String textStrokeColor;
	private Double textStrokeWidth = 0.0;

	public void updatePosition(int newX, int newY) {
		if (newX >= 0 && newY >= 0) {
			this.posX = newX;
			this.posY = newY;
		}
	}

	public void resize(int newWidth, int newHeight) {
		if (newWidth >= 0 && newHeight >= 0) {
			this.width = newWidth;
			this.height = newHeight;
		}
	}

	public String updateContent(String newContent) {
		if (newContent != null &&  !newContent.isEmpty()) {
			this.content = newContent;
			return this.content;
		}
		return null;
	}
}