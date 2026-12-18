package com.example.restaurant;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderItemService(OrderItemRepository orderItemRepository,
                            OrderRepository orderRepository,
                            MenuItemRepository menuItemRepository) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Transactional
    public OrderItemResponse addItem(Long orderId, OrderItemRequest request) {
        Order order = findOrder(orderId);
        ensureNotServed(order, "Cannot add items to a SERVED order");
        MenuItem menuItem = findAvailableMenuItem(request.menuItemId());

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setMenuItem(menuItem);
        item.setQuantity(request.quantity());

        return toResponse(orderItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public OrderItemsResponse getItems(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }

        List<OrderItemResponse> items = orderItemRepository.findByOrderId(orderId)
                .stream()
                .map(this::toResponse)
                .toList();

        int total = items.stream().mapToInt(OrderItemResponse::lineTotal).sum();

        return new OrderItemsResponse(orderId, items, total);
    }

    @Transactional(readOnly = true)
    public OrderItemResponse getItem(Long orderId, Long itemId) {
        findOrder(orderId);
        return toResponse(findItem(orderId, itemId));
    }

    @Transactional
    public OrderItemResponse updateItem(Long orderId, Long itemId, OrderItemRequest request) {
        Order order = findOrder(orderId);
        OrderItem item = findItem(orderId, itemId);
        ensureNotServed(order, "Cannot change items of a SERVED order");
        MenuItem menuItem = findAvailableMenuItem(request.menuItemId());

        item.setMenuItem(menuItem);
        item.setQuantity(request.quantity());

        return toResponse(orderItemRepository.save(item));
    }

    @Transactional
    public void deleteItem(Long orderId, Long itemId) {
        Order order = findOrder(orderId);
        OrderItem item = findItem(orderId, itemId);
        ensureNotServed(order, "Cannot remove items from a SERVED order");

        orderItemRepository.delete(item);
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    private OrderItem findItem(Long orderId, Long itemId) {
        return orderItemRepository.findByIdAndOrderId(itemId, orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order item not found"));
    }

    private MenuItem findAvailableMenuItem(Long menuItemId) {
        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not found"));

        if (!menuItem.isAvailable()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Menu item is not available");
        }
        return menuItem;
    }

    private void ensureNotServed(Order order, String message) {
        if ("SERVED".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, message);
        }
    }

    private OrderItemResponse toResponse(OrderItem item) {
        int unitPrice = item.getMenuItem().getPrice();
        int lineTotal = unitPrice * item.getQuantity();

        return new OrderItemResponse(
                item.getId(),
                item.getMenuItem().getId(),
                item.getMenuItem().getName(),
                item.getQuantity(),
                unitPrice,
                lineTotal
        );
    }
}
