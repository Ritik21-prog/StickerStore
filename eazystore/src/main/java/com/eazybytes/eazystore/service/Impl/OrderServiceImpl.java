package com.eazybytes.eazystore.service.Impl;

import com.eazybytes.eazystore.constants.ApplicationConstants;
import com.eazybytes.eazystore.dto.OrderItemResponseDto;
import com.eazybytes.eazystore.dto.OrderRequestDto;
import com.eazybytes.eazystore.dto.OrderResponseDto;
import com.eazybytes.eazystore.entity.Customer;
import com.eazybytes.eazystore.entity.Order;
import com.eazybytes.eazystore.entity.OrderItem;
import com.eazybytes.eazystore.entity.Product;
import com.eazybytes.eazystore.exception.ResourceNotFoundException;
import com.eazybytes.eazystore.repository.OrderRepository;
import com.eazybytes.eazystore.repository.ProductRepository;
import com.eazybytes.eazystore.service.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements IOrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProfileServiceImpl profileService;

    @Override
    public void createOrder(OrderRequestDto orderRequest) {


        Customer customer=profileService.getAuthenticatedCustomer();

        Order order=new Order();
        order.setCustomer(customer);
        BeanUtils.copyProperties(orderRequest,order);
        order.setOrderStatus(ApplicationConstants.ORDER_STATUS_CREATED);
        List<OrderItem> orderItems =orderRequest.items().stream().map(item->{
            OrderItem orderItem=new OrderItem();
            orderItem.setOrder(order);
            Product product=productRepository.findById(item.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "ProductID",
                            item.productId().toString()));
            orderItem.setProduct(product);
            orderItem.setPrice(item.price());
            orderItem.setQuantity(item.quantity());

            return orderItem;
        }).collect(Collectors.toList());
        order.setOrderItems(orderItems);
        orderRepository.save(order);
    }

    @Override
    public List<OrderResponseDto> getCustomerOrders()
    {
        Customer customer=profileService.getAuthenticatedCustomer();
        //List<Order> orders=orderRepository.findByCustomerOrderByCreatedAtDesc(customer);
        List<Order> orders=orderRepository.findOrdersByCustomer(customer);
        return orders.stream().map(this::mapToOrderResponseDTO).collect(Collectors.toList());
    }

    @Override
    public List<OrderResponseDto> getAllPendingOrders() {
        //List<Order> orders=orderRepository.findByOrderStatus(ApplicationConstants.ORDER_STATUS_CREATED);
        List<Order> orders=orderRepository.findOrdersByStatus(ApplicationConstants.ORDER_STATUS_CREATED);
        return orders.stream().map(this::mapToOrderResponseDTO).collect(Collectors.toList());
    }

    @Override
    public void updateOrderStatus(Long orderId, String orderStatus) {
//        Order order=orderRepository.findById(orderId).orElseThrow( () -> new ResourceNotFoundException("Order", "OrderID", orderId.toString()));
//        order.setOrderStatus(orderStatus);
//        return orderRepository.save(order);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email=authentication.getName();
        orderRepository.updateOrderStatus(orderId,orderStatus,email);

    }

    private OrderResponseDto mapToOrderResponseDTO(Order order) {
        List<OrderItemResponseDto> itemDTOs=order.getOrderItems().stream().map(this::mapToOrderItemResponseDTO).collect(Collectors.toList());

        OrderResponseDto orderResponseDto=new OrderResponseDto(order.getOrderId(),order.getOrderStatus(),order.getTotalPrice(),order.getCreatedAt().toString(),itemDTOs);
        return orderResponseDto;
    }

    private OrderItemResponseDto mapToOrderItemResponseDTO(OrderItem orderItem) {
        OrderItemResponseDto itemDto=new OrderItemResponseDto(orderItem.getProduct().getName(),orderItem.getQuantity(),orderItem.getPrice(),orderItem.getProduct().getImageUrl());
        return itemDto;
    }

}
