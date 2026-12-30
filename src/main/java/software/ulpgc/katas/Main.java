package software.ulpgc.katas;

import software.ulpgc.katas.application.usecases.OrderService;
import software.ulpgc.katas.infrastructure.adapters.MemoryOrderStore;
import software.ulpgc.katas.infrastructure.adapters.OrderWebService;

public class Main {
    private static final int PORT = 7070;

    public static void main(String[] args) {
        OrderService service = new OrderService(new MemoryOrderStore());
        service.add("Leche", 12);
        service.add("Arroz", 5);
        new OrderWebService(service).start(PORT);
        System.out.println("Servicio disponible en http://localhost:" + PORT + "/pedidos");
    }
}