package vn.iotstar.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.CategoryPageResponse;
import vn.iotstar.entity.Category;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.service.CategoryService;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll(Sort.by("categoryId").ascending());
    }

    @Override
    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category với ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryPageResponse findPage(String keyword, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("categoryId").descending());

        Page<Category> result;
        if (!StringUtils.hasText(keyword)) {
            result = categoryRepository.findAll(pageable);
        } else {
            result = categoryRepository.findByCategoryNameContainingIgnoreCase(keyword.trim(), pageable);
        }
        return CategoryPageResponse.from(result);
    }

    @Override
    public Category create(CategoryInput input) {
        if (input == null || !StringUtils.hasText(input.getCategoryName())) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }

        String name = input.getCategoryName().trim();
        if (categoryRepository.findByCategoryNameIgnoreCase(name).isPresent()) {
            throw new IllegalArgumentException("Danh mục '" + name + "' đã tồn tại");
        }

        Category category = Category.builder()
                .categoryName(name)
                .icon(StringUtils.hasText(input.getIcon()) ? input.getIcon().trim() : null)
                .build();

        return categoryRepository.save(category);
    }

    @Override
    public Category update(Long id, CategoryInput input) {
        if (input == null || !StringUtils.hasText(input.getCategoryName())) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }

        Category existing = findById(id);
        String name = input.getCategoryName().trim();

        categoryRepository.findByCategoryNameIgnoreCase(name).ifPresent(other -> {
            if (!other.getCategoryId().equals(id)) {
                throw new IllegalArgumentException("Danh mục '" + name + "' đã tồn tại");
            }
        });

        existing.setCategoryName(name);
        if (input.getIcon() != null) {
            existing.setIcon(StringUtils.hasText(input.getIcon()) ? input.getIcon().trim() : existing.getIcon());
        }

        return categoryRepository.save(existing);
    }

    @Override
    public boolean delete(Long id) {
        Category existing = findById(id);
        categoryRepository.delete(existing);
        return true;
    }
}
