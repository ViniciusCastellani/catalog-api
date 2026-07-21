package io.github.ViniciusCastellani.catalog_api.repositories;

import io.github.ViniciusCastellani.catalog_api.models.Catalogue;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CatalogueRepository extends MongoRepository<Catalogue, String> {
    List<Catalogue> findByUserId(String userId);
    List<Catalogue> findByIsTemplateTrue();
}
