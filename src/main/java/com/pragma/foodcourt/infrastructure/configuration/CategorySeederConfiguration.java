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
            createCategoryIfNotFound(categoryRepository, "STARTER", "Appetizers and starter dishes");
            createCategoryIfNotFound(categoryRepository, "MAIN_COURSE", "Main dishes and principal meals");
            createCategoryIfNotFound(categoryRepository, "DESSERT", "Sweet treats and desserts");
            createCategoryIfNotFound(categoryRepository, "BEVERAGE", "Cold and hot drinks");
        };
    }

    private void createCategoryIfNotFound(
            ICategoryRepository categoryRepository,
            String name,
            String description
    ) {
        if (categoryRepository.findByName(name).isEmpty()) {
            CategoryEntity categoryEntity = new CategoryEntity();
            categoryEntity.setName(name);
            categoryEntity.setDescription(description);
            categoryRepository.save(categoryEntity);
        }
    }
}