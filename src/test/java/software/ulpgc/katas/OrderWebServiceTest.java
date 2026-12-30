package software.ulpgc.katas;

import com.google.gson.JsonParser;
import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.katas.application.usecases.OrderService;
import software.ulpgc.katas.infrastructure.adapters.MemoryOrderStore;
import software.ulpgc.katas.infrastructure.adapters.OrderWebService;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderWebServiceTest {
    private final HttpClient client = HttpClient.newHttpClient();
    private Javalin server;

    @BeforeEach
    void startServer() {
        OrderService service = new OrderService(new MemoryOrderStore());
        service.add("Leche", 12);
        server = new OrderWebService(service).start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void listsOrders() throws Exception {
        assertResponse(200, "[{'id': 1, 'product': 'Leche', 'quantity': 12}]", get("/pedidos"));
    }

    @Test
    void findsAnOrder() throws Exception {
        assertResponse(200, "{'id': 1, 'product': 'Leche', 'quantity': 12}", get("/pedidos/1"));
    }

    @Test
    void createsAnOrder() throws Exception {
        String created = "{'id': 2, 'product': 'Café', 'quantity': 3}";
        assertResponse(201, created, post("{\"product\": \"Café\", \"quantity\": 3}"));
        assertResponse(200, created, get("/pedidos/2"));
    }

    @Test
    void missingOrder() throws Exception {
        assertResponse(404, "{'error': 'no existe el pedido 99'}", get("/pedidos/99"));
    }

    @Test
    void invalidId() throws Exception {
        assertResponse(400, "{'error': 'el id debe ser un entero'}", get("/pedidos/abc"));
    }

    @Test
    void invalidOrder() throws Exception {
        assertResponse(400, "{'error': 'falta el nombre del producto'}", post("{\"quantity\": 3}"));
        assertResponse(400, "{'error': 'la cantidad debe ser al menos 1 y es 0'}", post("{\"product\": \"Pan\", \"quantity\": 0}"));
        assertResponse(404, "{'error': 'no existe el pedido 2'}", get("/pedidos/2"));
    }

    @Test
    void invalidJson() throws Exception {
        assertResponse(400, "{'error': 'el cuerpo no es un JSON correcto'}", post("esto no es JSON"));
        assertResponse(400, "{'error': 'el cuerpo no es un JSON correcto'}", post(""));
    }

    private void assertResponse(int status, String json, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertEquals("application/json", response.headers().firstValue("Content-Type").orElse(""));
        assertEquals(JsonParser.parseString(json), JsonParser.parseString(response.body()));
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send(request(path).GET());
    }

    private HttpResponse<String> post(String body) throws Exception {
        return send(request("/pedidos").POST(HttpRequest.BodyPublishers.ofString(body)));
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + path));
    }

    private HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}