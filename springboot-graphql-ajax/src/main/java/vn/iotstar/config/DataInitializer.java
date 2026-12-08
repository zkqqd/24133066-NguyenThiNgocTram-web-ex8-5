package vn.iotstar.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

/**
 * Tự động tạo dữ liệu mẫu khi database còn trống để test ngay giao diện Home,
 * sắp xếp giá thấp -> cao, lọc theo Category và phân trang.
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedSampleData(CategoryRepository categoryRepo, ProductRepository productRepo) {
        return args -> {
            if (categoryRepo.count() > 0 || productRepo.count() > 0) {
                return;
            }

            Category laptop = categoryRepo.save(Category.builder()
                    .categoryName("Laptop")
                    .icon("bi-laptop")
                    .build());
            Category phone = categoryRepo.save(Category.builder()
                    .categoryName("Điện thoại")
                    .icon("bi-phone")
                    .build());
            Category accessory = categoryRepo.save(Category.builder()
                    .categoryName("Phụ kiện")
                    .icon("bi-headphones")
                    .build());

            productRepo.saveAll(List.of(
                    Product.builder()
                            .productName("Chuột Logitech M331")
                            .price(350000.0)
                            .quantity(50)
                            .description("Chuột không dây chống ồn, pin 24 tháng")
                            .discount(0.0)
                            .status(1)
                            .category(accessory)
                            .build(),
                    Product.builder()
                            .productName("Bàn phím cơ Keychron K2")
                            .price(1850000.0)
                            .quantity(30)
                            .description("Bàn phím cơ Bluetooth layout 75%")
                            .discount(5.0)
                            .status(1)
                            .category(accessory)
                            .build(),
                    Product.builder()
                            .productName("Tai nghe Sony WH-1000XM5")
                            .price(6900000.0)
                            .quantity(18)
                            .description("Tai nghe chống ồn chủ động cao cấp")
                            .discount(10.0)
                            .status(1)
                            .category(accessory)
                            .build(),
                    Product.builder()
                            .productName("Điện thoại Oppo A6")
                            .price(7990000.0)
                            .quantity(100)
                            .description("Pin 5000mAh, sạc nhanh 67W")
                            .discount(0.0)
                            .status(1)
                            .category(phone)
                            .build(),
                    Product.builder()
                            .productName("Samsung Galaxy S25")
                            .price(21990000.0)
                            .quantity(25)
                            .description("Màn hình Dynamic AMOLED 120Hz")
                            .discount(5.0)
                            .status(1)
                            .category(phone)
                            .build(),
                    Product.builder()
                            .productName("iPhone 16 Pro Max")
                            .price(32990000.0)
                            .quantity(20)
                            .description("Titan tự nhiên, 256GB")
                            .discount(0.0)
                            .status(1)
                            .category(phone)
                            .build(),
                    Product.builder()
                            .productName("Laptop Asus Zenbook 14")
                            .price(24500000.0)
                            .quantity(12)
                            .description("Mỏng nhẹ 1.2kg, màn hình OLED")
                            .discount(3.0)
                            .status(1)
                            .category(laptop)
                            .build(),
                    Product.builder()
                            .productName("MacBook Air M3")
                            .price(27900000.0)
                            .quantity(15)
                            .description("Chip Apple M3, RAM 16GB, SSD 512GB")
                            .discount(0.0)
                            .status(1)
                            .category(laptop)
                            .build(),
                    Product.builder()
                            .productName("Laptop Dell XPS 15")
                            .price(35500000.0)
                            .quantity(10)
                            .description("Core Ultra 7, RAM 32GB, OLED 3.5K")
                            .discount(5.0)
                            .status(1)
                            .category(laptop)
                            .build()
            ));
        };
    }
}
