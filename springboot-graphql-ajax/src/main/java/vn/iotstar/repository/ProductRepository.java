package vn.iotstar.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iotstar.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Hiển thị tất cả product có price từ thấp đến cao
    @EntityGraph(attributePaths = {"category"})
    List<Product> findAllByOrderByPriceAsc();

    // Lấy tất cả product của 01 category (sắp xếp theo giá tăng dần)
    @EntityGraph(attributePaths = {"category"})
    List<Product> findByCategoryCategoryIdOrderByPriceAsc(Long categoryId);

    @EntityGraph(attributePaths = {"category"})
    @Override
    List<Product> findAll();

    @EntityGraph(attributePaths = {"category"})
    @Override
    Optional<Product> findById(Long id);

    @EntityGraph(attributePaths = {"category"})
    @Override
    Page<Product> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"category"})
    Page<Product> findByProductNameContainingIgnoreCase(String keyword, Pageable pageable);

    @EntityGraph(attributePaths = {"category"})
    Page<Product> findByCategoryCategoryId(Long categoryId, Pageable pageable);

    @EntityGraph(attributePaths = {"category"})
    Page<Product> findByCategoryCategoryIdAndProductNameContainingIgnoreCase(
            Long categoryId, String keyword, Pageable pageable);

    long countByCategoryCategoryId(Long categoryId);
}
