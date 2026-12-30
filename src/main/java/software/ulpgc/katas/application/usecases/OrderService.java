package software.ulpgc.katas.application.usecases;

import software.ulpgc.katas.application.domain.Order;
import software.ulpgc.katas.application.ports.OrderStore;

import java.util.List;
import java.util.NoSuchElementException;

public class OrderService {
    private final OrderStore store;

    public OrderService(OrderStore store) {
        this.store = store;
    }

    public List<Order> all() {
        return store.all();
    }

    public Order find(int id) {
        return store.find(id)
                .orElseThrow(() -> new NoSuchElementException("no existe el pedido " + id));
    }

    public Order add(String product, int quantity) {
        return store.add(product, quantity);
    }
}