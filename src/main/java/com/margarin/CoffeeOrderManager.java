package com.margarin;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.IsoFields;
import java.util.*;
import java.util.stream.Collectors;

public class CoffeeOrderManager {
    private TreeMap<LocalDateTime, Order> chronologicalOrders;
    private Map<String, List<Order>> customerOrders;

    public void addOrder(Order order) {
        chronologicalOrders.put(order.getOrderDate(), order);
        checkForBotActivityAndWarn(order.getUserEmail());
        if(customerOrders.containsKey(order.getUserEmail())) {
            customerOrders.get(order.getUserEmail()).add(order);
        }  else {
            List<Order> list = new ArrayList<>();
            list.add(order);
            customerOrders.put(order.getUserEmail(), list);
        }
    }
    private void checkForBotActivityAndWarn(String userEmail) {
        LocalDateTime now = LocalDateTime.now();
        long recentOrdersPerUser = chronologicalOrders.entrySet().stream()
                .filter(entry -> !now.isAfter(entry.getKey().plusMinutes(10)))
                .filter(entry -> entry.getValue().getUserEmail().equals(userEmail))
                .count();
        if (recentOrdersPerUser > 5) {
            System.out.printf("Perhaps the %s user is a bot\n", userEmail);
        }
    }

    public void cancelOrder(Order order) {
        if(customerOrders.containsKey(order.getUserEmail())) {
            customerOrders.get(order.getUserEmail()).stream()
                    .filter(o -> o.equals(order))
                    .forEach(o -> o.setOrderStatus(OrderStatus.CANCELLED));
        }
    }

    public List<String> getTopDrinksToday() {
        LocalDate now = LocalDate.now();
        return chronologicalOrders.entrySet().stream()
                .filter(e -> e.getKey().toLocalDate().equals(now))
                .collect(Collectors.groupingBy(entry -> entry.getValue().getDrink(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5).map(Map.Entry::getKey)
                .toList();
    }

    public Set<String> getLoyalCustomers() {
        LocalDate now = LocalDate.now();
        return chronologicalOrders.entrySet().stream().filter(e ->
                        e.getKey().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR) == now.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
                                && e.getKey().get(IsoFields.WEEK_BASED_YEAR) == now.get(IsoFields.WEEK_BASED_YEAR)
                ).collect(Collectors.groupingBy(e -> e.getValue().getUserEmail(), Collectors.counting()))
                .entrySet().stream().filter(e -> e.getValue() >= 3)
                .map(Map.Entry::getKey).collect(Collectors.toSet());
    }

    public Map<String, Long> getPeakHoursStats() {
        return chronologicalOrders.keySet().stream()
                .map(LocalDateTime::getHour)
                .filter(h -> h >= 7 && h <= 22)
                .collect(Collectors.groupingBy(
                        h -> {
                            if(h < 11) {
                                return "Morning";
                            } else if (h < 15) {
                                return "Afternoon";
                            } else {
                                return "Evening";
                            }
                        },
                        Collectors.counting()
                ));
    }

    public double getAverageOrderValue() {
        LocalDateTime now = LocalDateTime.now();
        return chronologicalOrders.entrySet().stream()
                .filter(e -> {
                    Duration duration = Duration.between(e.getKey(), now);
                    return !duration.isNegative() && duration.compareTo(Duration.ofHours(24)) <= 0;
                })
                .mapToLong(e -> e.getValue().getDrinkPrice())
                .average().orElse(0.0);
    }

    public void exportToCsv(){
        getLoyalCustomers().forEach(System.out::println);
    }
}
