package com.example.restaurant;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MenuItemService {

    private final MenuItemRepository repository;
    private final CategoryRepository categoryRepository;

    public MenuItemService(MenuItemRepository repository, CategoryRepository categoryRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
    }

    public List<MenuItemResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public MenuItemResponse getById(Long id) {
        return toResponse(find(id));
    }

    public List<MenuItemResponse> getByCategory(Long categoryId) {
        findCategory(categoryId);
        return repository.findByCategoryId(categoryId).stream().map(this::toResponse).toList();
    }

    public MenuItemResponse create(MenuItemRequest request) {
        Category category = findCategory(request.categoryId());
        if (repository.existsByCategoryIdAndName(category.getId(), request.name())) {
            throw duplicateName();
        }
        MenuItem item = new MenuItem();
        item.setName(request.name());
        item.setPrice(request.price());
        item.setAvailable(request.available() == null || request.available());
        item.setCategory(category);
        return toResponse(repository.save(item));
    }

    public MenuItemResponse update(Long id, MenuItemRequest request) {
        MenuItem item = find(id);
        Category category = findCategory(request.categoryId());
        if (repository.existsByCategoryIdAndNameAndIdNot(category.getId(), request.name(), id)) {
            throw duplicateName();
        }
        item.setName(request.name());
        item.setPrice(request.price());
        if (request.available() != null) {
            item.setAvailable(request.available());
        }
        item.setCategory(category);
        return toResponse(repository.save(item));
    }

    public void delete(Long id) {
        MenuItem item = find(id);
        try {
            repository.delete(item);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Menu item is used in existing orders");
        }
    }

    private MenuItem find(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not found"));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    private ResponseStatusException duplicateName() {
        return new ResponseStatusException(HttpStatus.CONFLICT,
                "A menu item with this name already exists in this category");
    }

    private MenuItemResponse toResponse(MenuItem item) {
        return new MenuItemResponse(
                item.getId(),
                item.getName(),
                item.getPrice(),
                item.isAvailable(),
                item.getCategory().getId(),
                item.getCategory().getName());
    }
}
