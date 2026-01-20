package com.tarsem.SpringEcom.service;

import com.tarsem.SpringEcom.model.Order;
import com.tarsem.SpringEcom.model.OrderItem;
import com.tarsem.SpringEcom.model.Product;
import com.tarsem.SpringEcom.model.dto.OrderItemRequest;
import com.tarsem.SpringEcom.model.dto.OrderItemResponse;
import com.tarsem.SpringEcom.model.dto.OrderRequest;
import com.tarsem.SpringEcom.model.dto.OrderResponse;
import com.tarsem.SpringEcom.repository.OrderRepo;
import com.tarsem.SpringEcom.repository.ProductsRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    OrderRepo orderRepo;
    @Autowired
    ProductsRepo productsRepo;


    public OrderResponse placeOrder(OrderRequest req) {
        if (req.items() == null || req.items().isEmpty()) {
            throw new IllegalArgumentException("Order items cannot be null or empty");
        }

        Order order=new Order();
        String orderId="OR-T"+ UUID.randomUUID().toString().substring(0,8).toUpperCase();
        order.setOrderId(orderId);
        order.setEmail(req.email());
        order.setStatus("Placed");
        order.setCustomerName(req.customerName());
        order.setLocalDate(LocalDate.now());

        List<OrderItem> orderItems=new ArrayList<>();
        for(OrderItemRequest itemReq: req.items()){
            Product product=productsRepo.findById(Math.toIntExact(itemReq.productId()))
                    .orElseThrow(()-> new RuntimeException("Product not found"));

            product.setStockQuantity(product.getStockQuantity()-itemReq.quantity());
            productsRepo.save(product);

            OrderItem orderItem=OrderItem.builder()
                    .product(product)
                    .quantity(itemReq.quantity())
                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(itemReq.quantity())))
                    .order(order)
                    .build();

            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        Order savedOrder=orderRepo.save(order);

        List<OrderItemResponse> orderItemResponses=new ArrayList<>();
        for(OrderItem items: order.getItems()){
            OrderItemResponse orderItemResponse=new OrderItemResponse(
                    items.getProduct().getName(),
                    items.getQuantity(),
                    items.getTotalPrice()
            );
            orderItemResponses.add(orderItemResponse);
        }


        return new OrderResponse(
                savedOrder.getOrderId(),
                savedOrder.getCustomerName(),
                savedOrder.getEmail(),
                savedOrder.getStatus(),
                savedOrder.getLocalDate(),
                orderItemResponses
                );
    }

    public List<OrderResponse> getOrderResponses() {
        List<Order> orders =orderRepo.findAll();
        List<OrderResponse> orderResponses=new ArrayList<>();
        for(Order order: orders){
            List<OrderItemResponse> orderItemResponses =new ArrayList<>();
            for(OrderItem orderItem:order.getItems()){
                OrderItemResponse orderItemResponse=new OrderItemResponse(
                        orderItem.getProduct().getName(),
                        orderItem.getQuantity(),
                        orderItem.getTotalPrice()
                );
                orderItemResponses.add(orderItemResponse);

            }

            OrderResponse orderResponse=new OrderResponse(
                    order.getOrderId(),
                    order.getCustomerName(),
                    order.getEmail(),
                    order.getStatus(),
                    order.getLocalDate(),
                    orderItemResponses

            );
            orderResponses.add(orderResponse);
        }
        return orderResponses;
    }
}
