package vn.iotstar.service.impl;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import vn.iotstar.dto.ProductInput;
import vn.iotstar.dto.ProductPageResponse;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.service.ProductService;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("productId", "productName", "price", "quantity");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAllOrderByPriceAsc() {
        return productRepository.findAllByOrderByPriceAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new IllegalArgumentException("Không tìm thấy Category với ID: " + categoryId);
        }
        return productRepository.findByCategoryCategoryIdOrderByPriceAsc(categoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Product với ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductPageResponse findPage(
            String keyword, Long categoryId, int page, int size, String sortBy, String sortDir) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);

        String field = (sortBy != null && ALLOWED_SORT_FIELDS.contains(sortBy)) ? sortBy : "productId";
        Sort sort = "asc".equalsIgnoreCase(sortDir)
                ? Sort.by(field).ascending()
                : Sort.by(field).descending();

        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        boolean hasKeyword = StringUtils.hasText(keyword);

        Page<Product> result;
        if (categoryId != null && hasKeyword) {
            result = productRepository.findByCategoryCategoryIdAndProductNameContainingIgnoreCase(
                    categoryId, keyword.trim(), pageable);
        } else if (categoryId != null) {
            result = productRepository.findByCategoryCategoryId(categoryId, pageable);
        } else if (hasKeyword) {
            result = productRepository.findByProductNameContainingIgnoreCase(keyword.trim(), pageable);
        } else {
            result = productRepository.findAll(pageable);
        }

        return ProductPageResponse.from(result);
    }

    @Override
    public Product create(ProductInput input) {
        validateInput(input);

        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category với ID: " + input.getCategoryId()));

        Product product = Product.builder()
                .productName(input.getProductName().trim())
                .price(input.getPrice())
                .quantity(input.getQuantity())
                .description(input.getDescription() != null ? input.getDescription().trim() : "")
                .images(StringUtils.hasText(input.getImages()) ? input.getImages().trim() : null)
                .discount(input.getDiscount() != null ? input.getDiscount() : 0.0)
                .status(input.getStatus() != null ? input.getStatus() : 1)
                .category(category)
                .build();

        return productRepository.save(product);
    }

    @Override
    public Product update(Long id, ProductInput input) {
        validateInput(input);

        Product existing = findById(id);
        Category category = categoryRepository.findById(input.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Category với ID: " + input.getCategoryId()));

        existing.setProductName(input.getProductName().trim());
        existing.setPrice(input.getPrice());
        existing.setQuantity(input.getQuantity());
        existing.setDescription(input.getDescription() != null ? input.getDescription().trim() : "");
        if (input.getImages() != null && StringUtils.hasText(input.getImages())) {
            existing.setImages(input.getImages().trim());
        }
        if (input.getDiscount() != null) {
            existing.setDiscount(input.getDiscount());
        }
        if (input.getStatus() != null) {
            existing.setStatus(input.getStatus());
        }
        existing.setCategory(category);

        return productRepository.save(existing);
    }

    @Override
    public boolean delete(Long id) {
        Product existing = findById(id);
        productRepository.delete(existing);
        return true;
    }

    private void validateInput(ProductInput input) {
        if (input == null || !StringUtils.hasText(input.getProductName())) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        if (input.getPrice() == null || input.getPrice() < 0) {
            throw new IllegalArgumentException("Giá sản phẩm phải >= 0");
        }
        if (input.getQuantity() == null || input.getQuantity() < 0) {
            throw new IllegalArgumentException("Số lượng sản phẩm phải >= 0");
        }
        if (input.getCategoryId() == null) {
            throw new IllegalArgumentException("Vui lòng chọn danh mục cho sản phẩm");
        }
    }
}
