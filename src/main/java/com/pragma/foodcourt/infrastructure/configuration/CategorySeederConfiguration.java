package com.pragma.foodcourt.infrastructure.configuration;

import com.pragma.foodcourt.infrastructure.output.jpa.entity.CategoryEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.ICategoryRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CategorySeederConfiguration {

    @Bean
    public ApplicationRunner seedCategories(ICategoryRepository categoryRepository) {

        return args -> {
            for (DefaultCategory category : DefaultCategory.values()) {
                createCategoryIfNotFound(categoryRepository, category);
            }
        };
    }

    private void createCategoryIfNotFound(ICategoryRepository categoryRepository, DefaultCategory category) {

        if (categoryRepository.findByName(category.name()).isEmpty()) {
            CategoryEntity categoryEntity = new CategoryEntity();
            categoryEntity.setName(category.name());
            categoryEntity.setDescription(category.getDescription());
            categoryRepository.save(categoryEntity);
        }
    }
}