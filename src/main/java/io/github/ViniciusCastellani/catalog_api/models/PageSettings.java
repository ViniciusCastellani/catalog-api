package io.github.ViniciusCastellani.catalog_api.models;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PageSettings {
	private int width = 595;
	private int height = 842;
	private String backgroundImageUrl;
	private String backgroundColor;
}
