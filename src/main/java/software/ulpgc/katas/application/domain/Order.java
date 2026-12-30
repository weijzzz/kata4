package software.ulpgc.katas.application.domain;

public record Order(int id, String product, int quantity) {
    public Order {
        if (product == null || product.isBlank()) {
            throw new IllegalArgumentException("falta el nombre del producto");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("la cantidad debe ser al menos 1 y es " + quantity);
        }
    }
}