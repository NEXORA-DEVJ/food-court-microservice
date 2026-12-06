package com.pragma.foodcourt.infrastructure.output.jpa.adapter;

import com.pragma.foodcourt.domain.model.Category;
import com.pragma.foodcourt.infrastructure.output.jpa.entity.CategoryEntity;
import com.pragma.foodcourt.infrastructure.output.jpa.mapper.ICategoryEntityMapper;
import com.pragma.foodcourt.infrastructure.output.jpa.repository.ICategoryRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryJpaAdapterTest {

    @Mock
    private ICategoryRepository categoryRepository;

    @Mock
    private ICategoryEntityMapper categoryEntityMapper;

    @InjectMocks
    private CategoryJpaAdapter categoryJpaAdapter;

    private CategoryEntity categoryEntity;
    private Category expectedCategory;

    @BeforeEach
    void setUp() {

        categoryEntity = new CategoryEntity(1L, "MAIN_COURSE", "Main dishes");

        expectedCategory = new Category();
        expectedCategory.setId(1L);
        expectedCategory.setName("MAIN_COURSE");
        expectedCategory.setDescription("Main dishes");
    }

    @Test
    void shouldReturnCategoryWhenFoundById() {

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(categoryEntity));
        when(categoryEntityMapper.toCategory(categoryEntity)).thenReturn(expectedCategory);

        Optional<Category> result = categoryJpaAdapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals("MAIN_COURSE", result.get().getName());
        verify(categoryRepository, times(1)).findById(1L);
        verify(categoryEntityMapper, times(1)).toCategory(categoryEntity);
    }

    @Test
    void shouldReturnEmptyOptionalWhenCategoryNotFoundById() {

        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Category> result = categoryJpaAdapter.findById(99L);

        assertTrue(result.isEmpty());
        verify(categoryRepository, times(1)).findById(99L);
    }
}