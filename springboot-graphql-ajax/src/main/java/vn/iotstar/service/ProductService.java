package vn.iotstar.service;

import java.util.List;

import vn.iotstar.dto.ProductInput;
import vn.iotstar.dto.ProductPageResponse;
import vn.iotstar.entity.Product;

public interface ProductService {

    List<Product> findAll();

    List<Product> findAllOrderByPriceAsc();

    List<Product> findByCategoryId(Long categoryId);

    Product findById(Long id);

    ProductPageResponse findPage(String keyword, Long categoryId, int page, int size, String sortBy, String sortDir);

    Product create(ProductInput input);

    Product update(Long id, ProductInput input);

    boolean delete(Long id);
}
