// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import com.docaposte.ase.dto.EventCategoryDto;
import com.docaposte.ase.entity.Categories;
import com.docaposte.ase.repository.CategoriesRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class CategoriesService {

    private CategoriesRepository categoriesRepository;

    public void createCategory(Categories categories){
        categoriesRepository.save(categories);
    }

    public Categories findByCategoriesId(Long categoryId){
        return categoriesRepository.findByCategoriesId(categoryId);
    }

    public Categories findByCategoriesType(String type){
        return categoriesRepository.findByCategoriesType(type);
    }

    public Optional<Categories> findById(Long id){
        return categoriesRepository.findById(id);
    }

    public List<EventCategoryDto> getAll() {
        return categoriesRepository.findAll()
                .stream()
                .map(Categories::toDto)
                .toList();
    }

    public Categories getById(Long id) {
        return categoriesRepository.getReferenceById(id);
    }
}
