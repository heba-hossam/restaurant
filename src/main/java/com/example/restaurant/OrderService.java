package com.example.restaurant;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<OrderResponse> getAll() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    public OrderResponse getById(Long id) {
        return toResponse(find(id));
    }

    public OrderResponse create(OrderRequest request) {
        Order order = new Order();
        order.setTableNumber(request.tableNumber());
        order.setStatus("NEW");
        return toResponse(orderRepository.save(order));
    }

    public OrderResponse update(Long id, OrderRequest request) {
        Order order = find(id);
        order.setTableNumber(request.tableNumber());
        return toResponse(orderRepository.save(order));
    }

    public void delete(Long id) {
        Order order = find(id);
        try {
            orderRepository.delete(order);
            orderRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order still has items");
        }
    }

    public OrderResponse changeStatus(Long id, StatusRequest request) {
        Order order = find(id);
        List<String> steps = List.of("NEW", "PREPARING", "SERVED");
        String current = order.getStatus() == null ? "NEW" : order.getStatus();
        if (steps.indexOf(request.status()) != steps.indexOf(current) + 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Status can only move one step forward (NEW -> PREPARING -> SERVED)");
        }
        order.setStatus(request.status());
        return toResponse(orderRepository.save(order));
    }

    private Order find(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    private OrderResponse toResponse(Order o) {
        return new OrderResponse(o.getId(), o.getTableNumber(), o.getStatus(), o.getOrderedAt());
    }

}
