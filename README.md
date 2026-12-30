# Kata 4 - Servicio web con Javalin

## Objetivo
Ofrecer un servicio web pequeño para los pedidos de una tienda a sus proveedores:
consultar la lista, consultar un pedido y crear uno nuevo. Los datos se guardan en memoria.

## Requisitos
- JDK 25 o superior.
- Javalin 7.2.4, Gson 2.14.0, slf4j-simple 2.0.20 y JUnit 6.1.3 (los descarga Maven).

## Ejecución
Abrir el proyecto en IntelliJ y ejecutar `Main`, o con Maven:

```
mvn compile exec:java
```

El servicio queda disponible en `http://localhost:7070` hasta que se detiene el programa.
Al arrancar tiene dos pedidos de ejemplo.

## Operaciones

| Petición | Datos | Respuesta correcta | Errores |
|---|---|---|---|
| `GET /pedidos` | | 200 y la lista de pedidos | |
| `GET /pedidos/{id}` | `id` entero en la ruta | 200 y el pedido | 400 si no es un entero, 404 si no existe |
| `POST /pedidos` | JSON con `product` (texto) y `quantity` (entero mayor que 0) | 201 y el pedido creado, con su `id` | 400 si falta un dato, no es válido o no es JSON |

Las respuestas son `application/json`. Los errores tienen la forma `{"error": "mensaje"}`.

## Ejemplos
Con el servicio en marcha, desde la raíz del proyecto. En PowerShell hay que escribir
`curl.exe` en lugar de `curl`.

```
curl -i http://localhost:7070/pedidos
200 [{"id":1,"product":"Pan","quantity":20},{"id":2,"product":"Huevos","quantity":8}]

curl -i http://localhost:7070/pedidos/1
200 {"id":1,"product":"Pan","quantity":20}

curl -i -X POST http://localhost:7070/pedidos -H "Content-Type: application/json" -d "@data/pedido.json"
201 {"id":3,"product":"Aceite","quantity":6}

curl -i http://localhost:7070/pedidos/3
200 {"id":3,"product":"Aceite","quantity":6}

curl -i http://localhost:7070/pedidos/99
404 {"error":"no existe el pedido 99"}

curl -i http://localhost:7070/pedidos/abc
400 {"error":"el id debe ser un entero"}

curl -i -X POST http://localhost:7070/pedidos -H "Content-Type: application/json" -d "@data/pedido_invalido.json"
400 {"error":"la cantidad debe ser al menos 1 y es 0"}
```

Debajo de cada comando aparecen el estado y el cuerpo de la respuesta.

## Estructura
- `application/domain`: `Order`, un pedido y sus reglas.
- `application/ports`: la interfaz `OrderStore`, para guardar y buscar pedidos.
- `application/usecases`: `OrderService`, las tres operaciones.
- `infrastructure/adapters`: `OrderWebService` recibe las peticiones con Javalin y convierte
  el JSON con Gson. `MemoryOrderStore` guarda los pedidos en memoria.
- `Main`: une las piezas, crea los pedidos de ejemplo y arranca el servicio.
- `data`: los cuerpos JSON que usan los ejemplos.

## Pruebas
Se ejecutan desde IntelliJ o con `mvn test`.
- `OrderServiceTest` prueba el caso de uso sin servidor.
- `OrderWebServiceTest` arranca el servicio en un puerto libre y comprueba el estado, el tipo
  y el cuerpo de cada respuesta, también con datos no válidos. Después de crear un pedido lo
  vuelve a consultar.

Las 10 pruebas pasan.

## Repeticiones
La versión final está en la rama `main`. El código de cada repetición está en una etiqueta
con su número, como `rep1`.
- Rep 1: versión inicial.
- Rep 2: cambian los pedidos de ejemplo.
- Rep 3: el mensaje de error de la cantidad indica el valor recibido.

## Vídeo
Pendiente.