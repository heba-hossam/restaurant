package com.example.restaurant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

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
      
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + orderId));

     
        if (order.getStatus() == OrderStatus.SERVED) {
            throw new ConflictException("Cannot add items to a SERVED order");
        }

        MenuItem menuItem = menuItemRepository.findById(request.getMenuItemId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Menu item not found with id " + request.getMenuItemId()));

        
        if (!menuItem.isAvailable()) {
            throw new ConflictException("Menu item is not available: " + menuItem.getName());
        }

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setMenuItem(menuItem);
        item.setQuantity(request.getQuantity());
        item.setUnitPrice(menuItem.getPrice()); 

        return toResponse(orderItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public OrderItemsResponse getItems(Long orderId) {
      
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order not found with id " + orderId);
        }

        List<OrderItemResponse> items = orderItemRepository.findByOrderId(orderId)
                .stream()
                .map(this::toResponse)
                .toList();

        BigDecimal total = items.stream()
                .map(OrderItemResponse::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new OrderItemsResponse(orderId, items, total);
    }

    private OrderItemResponse toResponse(OrderItem item) {
        BigDecimal lineTotal = item.getUnitPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        return new OrderItemResponse(
                item.getId(),
                item.getMenuItem().getId(),
                item.getMenuItem().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                lineTotal
        );
    }
}
