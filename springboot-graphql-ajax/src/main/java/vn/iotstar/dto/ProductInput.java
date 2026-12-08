package vn.iotstar.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductInput {

    private String productName;

    private Double price;

    private Integer quantity;

    private String description;

    private String images;

    private Double discount;

    private Integer status;

    private Long categoryId;
}
