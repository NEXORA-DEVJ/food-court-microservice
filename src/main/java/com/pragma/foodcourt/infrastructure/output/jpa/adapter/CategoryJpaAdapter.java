package com.pragma.foodcourt.infrastructure.output.jpa.adapter;

import com.pragma.foodcourt.domain.model.Category;
import com.pragma.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.foodcourt.infrastructure.output.jpa.mapper.ICategoryEntityMapper;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.ICategoryRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CategoryJpaAdapter implements ICategoryPersistencePort {

    private final ICategoryRepository categoryRepository;
    private final ICategoryEntityMapper categoryEntityMapper;

    @Override
    public Optional<Category> findById(Long id) {

        return categoryRepository.findById(id).map(categoryEntityMapper::toCategory);
    }
}