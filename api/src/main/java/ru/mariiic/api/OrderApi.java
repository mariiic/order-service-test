package ru.mariiic.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.mariiic.api.enums.OrderStatus;
import ru.mariiic.api.request.OrderRequest;
import ru.mariiic.api.response.OrderResponse;

import java.util.UUID;

@RequestMapping("/api/orders")
@Tag(name = "Заказы", description = "Api для управления заказами клиентов")
@Validated
public interface OrderApi {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Создание нового заказ",
            description = "Принимает имя клиента и список ID товаров, возвращает созданный заказ",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Заказ успешно создан",
                            content = @Content(schema = @Schema(implementation = OrderResponse.class))
                    )
            }
    )
    OrderResponse createOrder(@RequestBody @Valid OrderRequest request);

    @GetMapping
    @Operation(
            summary = "Получить список заказов",
            description = "Возвращает пагинированный список заказов с возможностью фильтрации по статусу и сортировки",
            parameters = {
                    @Parameter(
                            name = "status",
                            description = "Фильтр по статусу заказа",
                            in = ParameterIn.QUERY
                    ),
                    @Parameter(
                            name = "page",
                            description = "Номер страницы (начиная с 0)",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "integer", defaultValue = "0")
                    ),
                    @Parameter(
                            name = "size",
                            description = "Количество элементов на странице",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "integer", defaultValue = "10")
                    ),
                    @Parameter(
                            name = "sort",
                            description = "Сортировка в формате: имяПоля,(asc|desc)",
                            in = ParameterIn.QUERY,
                            example = "orderDate,desc"
                    )
            }
    )
    Page<OrderResponse> getOrders(
            @RequestParam(required = false) OrderStatus status,
            @Parameter(hidden = true) @PageableDefault(size = 10, sort = "orderDate") Pageable pageable
    );

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить заказ по ID",
            description = "Возвращает полную информацию о заказе со всеми позициями",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Заказ найден"),
                    @ApiResponse(responseCode = "404", description = "Заказ не найден", content = @Content)
            }
    )
    OrderResponse getOrderById(
            @Parameter(description = "UUID заказа", required = true)
            @PathVariable UUID id
    );

    @PutMapping("/{id}/status")
    @Operation(
            summary = "Обновить статус заказа",
            description = "Изменяет текущий статус существующего заказа",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Статус успешно обновлен"),
                    @ApiResponse(responseCode = "404", description = "Заказ не найден", content = @Content)
            }
    )
    OrderResponse updateOrderStatus(
            @Parameter(description = "UUID заказа", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Новый статус заказа", required = true)
            @NotNull(message = "Статус заказа обязателен к заполнению")
            @RequestParam OrderStatus status
    );
}
