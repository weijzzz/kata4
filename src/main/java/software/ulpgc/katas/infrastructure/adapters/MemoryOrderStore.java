package software.ulpgc.katas.infrastructure.adapters;

import software.ulpgc.katas.application.domain.Order;
import software.ulpgc.katas.application.ports.OrderStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MemoryOrderStore implements OrderStore {
    private final List<Order> orders = new ArrayList<>();

    @Override
    public synchronized List<Order> all() {
        return List.copyOf(orders);
    }

    @Override
    public synchronized Optional<Order> find(int id) {
        return orders.stream()
                .filter(order -> order.id() == id)
                .findFirst();
    }

    @Override
    public synchronized Order add(String product, int quantity) {
        Order order = new Order(orders.size() + 1, product, quantity);
        orders.add(order);
        return order;
    }
}
