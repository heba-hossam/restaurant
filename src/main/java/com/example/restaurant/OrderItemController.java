package com.example.restaurant;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders/{orderId}/items")
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderItemResponse addItem(@PathVariable Long orderId,
                                     @Valid @RequestBody OrderItemRequest request) {
        return orderItemService.addItem(orderId, request);
    }

    @GetMapping
    public OrderItemsResponse getItems(@PathVariable Long orderId) {
        return orderItemService.getItems(orderId);
    }

    @GetMapping("/{itemId}")
    public OrderItemResponse getItem(@PathVariable Long orderId, @PathVariable Long itemId) {
        return orderItemService.getItem(orderId, itemId);
    }

    @PutMapping("/{itemId}")
    public OrderItemResponse updateItem(@PathVariable Long orderId,
                                        @PathVariable Long itemId,
                                        @Valid @RequestBody OrderItemRequest request) {
        return orderItemService.updateItem(orderId, itemId, request);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(@PathVariable Long orderId, @PathVariable Long itemId) {
        orderItemService.deleteItem(orderId, itemId);
    }
}
