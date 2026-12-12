package com.jm.controleFinanceiro.mapper;

import com.jm.controleFinanceiro.controller.request.CategoryRequest;
import com.jm.controleFinanceiro.controller.response.CategoryResponse;
import com.jm.controleFinanceiro.model.Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class CategoryMapperTest {

    private final CategoryMapper mapper = Mappers.getMapper(CategoryMapper.class);

    @Test
    @DisplayName("categoryToCategoryResponse should map Category to CategoryResponse correctly")
    void categoryToCategoryResponse() {

        Category category = Category.builder()
                .id(1L)
                .name("Category Test")
                .build();

        CategoryResponse categoryResponse = mapper.categoryToCategoryResponse(category);

        assertNotNull(categoryResponse);
        assertEquals(category.getId(), categoryResponse.getId());
        assertEquals(category.getName(), categoryResponse.getName());

    }

    @Test
    @DisplayName("categoryRequestToCategory should map CategoryRequest to Category correctly")
    void categoryRequestToCategory() {

        CategoryRequest categoryRequest = CategoryRequest.builder()
                .name("Category Test")
                .build();

        Category category = mapper.categoryRequestToCategory(categoryRequest);

        assertNotNull(category);
        assertEquals(categoryRequest.getName(), category.getName());


    }
}