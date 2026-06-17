package ru.mariiic.api.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {

    @NotBlank(message = "Имя клиента не должно быть пустым")
    private String customerName;

    @NotEmpty(message = "Список товаров не может быть пустым")
    @Valid
    private List<OrderItemRequest> items;
}
