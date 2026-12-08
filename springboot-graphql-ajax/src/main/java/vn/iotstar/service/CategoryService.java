package vn.iotstar.service;

import java.util.List;

import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.CategoryPageResponse;
import vn.iotstar.entity.Category;

public interface CategoryService {

    List<Category> findAll();

    Category findById(Long id);

    CategoryPageResponse findPage(String keyword, int page, int size);

    Category create(CategoryInput input);

    Category update(Long id, CategoryInput input);

    boolean delete(Long id);
}
