package vn.iotstar.controller.graphql;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import lombok.RequiredArgsConstructor;
import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.CategoryPageResponse;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.service.CategoryService;

@Controller
@RequiredArgsConstructor
public class CategoryGraphQLController {

    private final CategoryService categoryService;
    private final ProductRepository productRepository;

    @QueryMapping
    public List<Category> categories() {
        return categoryService.findAll();
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryService.findById(id);
    }

    @QueryMapping
    public CategoryPageResponse categoriesPage(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {
        return categoryService.findPage(
                keyword,
                page != null ? page : 0,
                size != null ? size : 5
        );
    }

    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        return categoryService.create(input);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        return categoryService.update(id, input);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        return categoryService.delete(id);
    }

    @SchemaMapping(typeName = "Category", field = "products")
    public List<Product> products(Category category) {
        return productRepository.findByCategoryCategoryIdOrderByPriceAsc(category.getCategoryId());
    }

    @SchemaMapping(typeName = "Category", field = "productCount")
    public int productCount(Category category) {
        return (int) productRepository.countByCategoryCategoryId(category.getCategoryId());
    }
}
