# Reactive External API Proxy

Este proyecto es un ejemplo de **Arquitectura Hexagonal Reactiva** que actúa como un proxy para un servicio externo (JSONPlaceholder).

## 🚀 Características
*   **Sin Base de Datos**: Los datos se obtienen en tiempo real de `https://jsonplaceholder.typicode.com`.
*   **WebClient**: Uso de cliente HTTP reactivo no bloqueante.
*   **Headers**: Procesamiento y enriquecimiento de headers HTTP (`X-Request-Source`).
*   **Contract First**: API definida en OpenAPI.

## 🏗 Estructura del Proyecto

### 1. Dominio (`com.example.externalapi.domain`)
*   `User`: Modelo puro. Tiene un campo `source` que no viene del servicio externo, sino que lo añadimos nosotros.
*   `UserExternalPort`: Interfaz que define "Necesito un usuario externo".

### 2. Aplicación (`com.example.externalapi.application`)
*   `UserService`:
    *   Llama al puerto externo.
    *   Recibe el Header `source` desde el controlador.
    *   Enriquece el modelo `User` con ese source.
    *   Devuelve el resultado.

### 3. Infraestructura (`com.example.externalapi.infrastructure`)
*   **Input (REST)**: `UserRestController`.
    *   Recibe `GET /users/{id}` con el header `X-Request-Source`.
*   **Output (External)**: `ExternalUserAdapter`.
    *   Configura `WebClient`.
    *   Hace la llamada HTTP GET a JSONPlaceholder.
    *   Mapea el JSON externo al modelo de Dominio.

## 🌊 Flujo Reactivo Detallado

Cuando haces `GET /users/1` con Header `X-Request-Source: Mobile`:

1.  **Controller**: Recibe la petición. Llama a `userService.getUser(1, "Mobile")`.
2.  **Service**: Llama a `userExternalPort.fetchUserById(1)`.
3.  **Adapter**:
    *   Crea la petición HTTP.
    *   Se suscribe (cuando WebFlux lo pida).
    *   **Espera no bloqueante**: El hilo se libera mientras JSONPlaceholder responde.
    *   Recibe JSON, lo convierte a `User` (Dominio) y lo emite.
4.  **Service (continuación)**:
    *   Operador `.map()`: Toma el `User` que subió y le hace `setSource("Mobile")`.
5.  **Controller (continuación)**:
    *   Convierte `User` a `UserResponse` (DTO).
    *   Devuelve `200 OK`.

## 🛠 Cómo Ejecutar

1.  Generar fuentes:
    ```bash
    mvn clean install
    ```
2.  Ejecutar:
    ```bash
    mvn spring-boot:run
    ```
3.  Probar:
    ```bash
    curl -H "X-Request-Source: Terminal" http://localhost:8081/users/1
    ```
    Respuesta esperada:
    ```json
    {"id":1, "name":"Leanne Graham", "email":"...", "source":"Terminal"}
    ```
