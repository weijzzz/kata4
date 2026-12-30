package software.ulpgc.katas.application.ports;

import software.ulpgc.katas.application.domain.Order;

import java.util.List;
import java.util.Optional;

public interface OrderStore {
    List<Order> all();

    Optional<Order> find(int id);

    Order add(String product, int quantity);
}