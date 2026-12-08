package vn.iotstar.controller.graphql;

import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import lombok.RequiredArgsConstructor;
import vn.iotstar.dto.ProductInput;
import vn.iotstar.dto.ProductPageResponse;
import vn.iotstar.entity.Product;
import vn.iotstar.service.ProductService;

@Controller
@RequiredArgsConstructor
public class ProductGraphQLController {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ProductService productService;

    // 1. Hiển thị tất cả product có price từ thấp đến cao (trang Home)
    @QueryMapping
    public List<Product> productsOrderByPriceAsc() {
        return productService.findAllOrderByPriceAsc();
    }

    // 2. Lấy tất cả product của 01 category (trang Home)
    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productService.findByCategoryId(categoryId);
    }

    @QueryMapping
    public List<Product> products() {
        return productService.findAll();
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productService.findById(id);
    }

    // 3. Tìm kiếm có phân trang cho bảng Product
    @QueryMapping
    public ProductPageResponse productsPage(
            @Argument String keyword,
            @Argument Long categoryId,
            @Argument Integer page,
            @Argument Integer size,
            @Argument String sortBy,
            @Argument String sortDir) {
        return productService.findPage(
                keyword,
                categoryId,
                page != null ? page : 0,
                size != null ? size : 5,
                sortBy,
                sortDir
        );
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        return productService.create(input);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        return productService.update(id, input);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        return productService.delete(id);
    }

    @SchemaMapping(typeName = "Product", field = "createDate")
    public String createDate(Product product) {
        return product.getCreateDate() != null ? product.getCreateDate().format(DATE_FORMATTER) : "";
    }
}
