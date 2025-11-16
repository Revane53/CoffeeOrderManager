package com.margarin;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Order {
    private UUID orderId;
    private String userEmail;
    private String drink;
    private String drinkSize;
    private long drinkPrice;
    private LocalDateTime orderDate;
    private  OrderStatus orderStatus;

    public Order(String userEmail, String drink, String drinkSize, long drinkPrice, LocalDateTime orderDate, OrderStatus orderStatus) {
        UUID orderId = UUID.randomUUID();
        this.userEmail = userEmail;
        this.drink = drink;
        this.drinkSize = drinkSize;
        this.drinkPrice = drinkPrice;
        this.orderDate = orderDate;
        this.orderStatus = orderStatus;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getDrink() {
        return drink;
    }

    public String getDrinkSize() {
        return drinkSize;
    }

    public long getDrinkPrice() {
        return drinkPrice;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(orderId, order.orderId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(orderId);
    }
}
