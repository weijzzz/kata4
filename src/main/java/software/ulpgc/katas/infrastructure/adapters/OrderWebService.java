package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.katas.application.domain.Order;
import software.ulpgc.katas.application.usecases.OrderService;

import java.util.Map;
import java.util.NoSuchElementException;

public class OrderWebService {
    private final OrderService service;
    private final Gson gson = new Gson();

    public OrderWebService(OrderService service) {
        this.service = service;
    }

    public Javalin start(int port) {
        return Javalin.create(this::init).start("localhost", port);
    }

    private void init(JavalinConfig config) {
        config.routes.get("/pedidos", this::list);
        config.routes.get("/pedidos/{id}", this::find);
        config.routes.post("/pedidos", this::create);
        config.routes.exception(IllegalArgumentException.class, (e, context) -> error(context, 400, e.getMessage()));
        config.routes.exception(JsonParseException.class, (e, context) -> error(context, 400, "el cuerpo no es un JSON correcto"));
        config.routes.exception(NoSuchElementException.class, (e, context) -> error(context, 404, e.getMessage()));
    }

    private void list(Context context) {
        respond(context, 200, service.all());
    }

    private void find(Context context) {
        respond(context, 200, service.find(idFrom(context)));
    }

    private void create(Context context) {
        OrderRequest request = requestFrom(context);
        Order order = service.add(request.product(), request.quantity());
        respond(context, 201, order);
    }

    private int idFrom(Context context) {
        try {
            return Integer.parseInt(context.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("el id debe ser un entero");
        }
    }

    private OrderRequest requestFrom(Context context) {
        OrderRequest request = gson.fromJson(context.body(), OrderRequest.class);
        if (request == null) {
            throw new JsonParseException("el cuerpo está vacío");
        }
        return request;
    }

    private void error(Context context, int status, String message) {
        respond(context, status, Map.of("error", message));
    }

    private void respond(Context context, int status, Object body) {
        context.status(status).contentType("application/json").result(gson.toJson(body));
    }

    private record OrderRequest(String product, int quantity) {
    }
}