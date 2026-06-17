package ru.mariiic.api.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemRequest {
    @NotBlank(message = "Название товара не должно быть пустым")
    private String productName;

    @NotNull(message = "Количество товара должно быть указано")
    @Min(value = 1, message = "Количество товара должно быть не менее 1")
    private Integer quantity;

    @NotNull(message = "Цена товара должна быть указана")
    @Min(value = 0, message = "Цена товара не может быть отрицательной")
    private BigDecimal price;
}
