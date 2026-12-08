# Glam Inventory

Sistema de gestión de inventario para productos de maquillaje, con API REST, autenticación JWT y base de datos PostgreSQL.

> Nota: esta es una implementación completa y limpia del proyecto, lista para revisar y subir a GitHub. No es una copia literal del código universitario original: revísala, pruébala y ajústala a tu gusto antes de publicarla.

## Tecnologías

- Java 17
- Spring Boot 3.5.6 (Web, Data JPA, Security, Validation)
- PostgreSQL 16
- JWT (jjwt 0.12.6, HS256)
- BCrypt para contraseñas
- HTML, CSS y JavaScript (frontend estático, sin framework)
- Maven, Docker / Docker Compose

## Funcionalidades

- Registro e inicio de sesión con JWT (token válido 24 h).
- CRUD de productos: nombre, marca, categoría, precio, stock y descripción.
- Búsqueda por nombre o marca, filtro por categoría y filtro de stock bajo (≤ 5 unidades).
- Todos los endpoints de productos requieren autenticación con JWT.
- Contraseñas cifradas con BCrypt, nunca se guardan en texto plano.
- Respuestas de error claras (400 validación, 401 credenciales, 404 no encontrado).
- Interfaz web sencilla en `http://localhost:8080` (login, lista, alta, edición y baja).

Categorías disponibles: `LABIOS`, `OJOS`, `ROSTRO`, `UNAS`, `CABELLO`, `CUIDADO_PIEL`, `OTROS`.

## Endpoints

Base: `http://localhost:8080`

### Auth (públicos)

| Método | Endpoint | Descripción |
| --- | --- | --- |
| POST | `/api/auth/register` | Crea un usuario (rol `USER`) y devuelve un JWT. Body: `username`, `email`, `password` (mín. 6 caracteres). |
| POST | `/api/auth/login` | Inicia sesión y devuelve un JWT. Body: `username`, `password`. |

Respuesta de auth:

```json
{ "token": "eyJhbGciOi...", "username": "admin", "role": "ADMIN" }
```

### Productos (requieren JWT)

Enviar el token en cada petición:

```
Authorization: Bearer <token>
```

| Método | Endpoint | Descripción |
| --- | --- | --- |
| GET | `/api/products` | Lista productos. Filtros opcionales: `?search=labial`, `?category=OJOS`, `?lowStock=true` |
| GET | `/api/products/{id}` | Obtiene un producto por id |
| POST | `/api/products` | Crea un producto (201) |
| PUT | `/api/products/{id}` | Actualiza un producto |
| DELETE | `/api/products/{id}` | Elimina un producto (204) |

Ejemplo para crear un producto:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Labial Matte Rojo","brand":"Glam Cosmetics","category":"LABIOS","price":189.00,"stock":25,"description":"Labial de acabado mate"}'
```

## Cómo correrlo

### Requisitos

- Java 17 y Maven
- PostgreSQL 16 (o Docker, ver abajo)

### Opción 1: con Docker (recomendado)

```bash
docker compose up --build
```

Levanta la base de datos y la app. La app queda en `http://localhost:8080`.

### Opción 2: local

1. Crea la base de datos:

```sql
CREATE DATABASE glam_inventory;
```

2. Copia la configuración de ejemplo y pon tus datos:

```bash
cp application.properties.example src/main/resources/application.properties
```

O usa variables de entorno (recomendado): `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET`.

3. Corre la app:

```bash
mvn spring-boot:run
```

La app queda en `http://localhost:8080` y la interfaz web se abre ahí mismo.

### Variables de entorno

| Variable | Valor por defecto | Descripción |
| --- | --- | --- |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/glam_inventory` | URL de PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Usuario de la BD |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | Contraseña de la BD |
| `JWT_SECRET` | secreto de desarrollo (ver abajo) | Secreto JWT, mínimo 32 caracteres |
| `SEED_DEMO_DATA` | `true` | Carga datos de demostración |
| `PORT` | `8080` | Puerto de la app |

Nunca subas credenciales reales al repositorio. `application.properties` está en `.gitignore`. El secreto JWT por defecto es solo para desarrollo: cámbialo en producción con la variable `JWT_SECRET`.

## Datos de demostración (solo para probar)

Si `SEED_DEMO_DATA=true` (valor por defecto), al arrancar con la base de datos vacía se crea:

- Usuario demo: **admin** / **admin123** (rol `ADMIN`). Cámbialo o desactiva el seed (`SEED_DEMO_DATA=false`) antes de cualquier uso real.
- 5 productos de ejemplo (labial, paleta de sombras, base, rímel y esmalte).

## Tests

```bash
mvn test
```

Incluye tests de `ProductService` (crear, buscar, filtro de stock bajo, no encontrado), de `JwtService` (generar token, validar, usuario distinto) y un test de integración (`GlamInventoryIntegrationTest`) que levanta toda la app y prueba el flujo completo: registro, login, crear producto, listar con filtro de stock bajo, 404 y 401. El test de integración usa H2 en memoria (solo para tests); la app real usa PostgreSQL.

## Estructura del proyecto

```
Glam_Inventory/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── application.properties.example
├── src/main/java/com/michelina/glaminventory/
│   ├── GlamInventoryApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java      # Stateless, CSRF off, /api/auth/** público
│   │   └── DataSeeder.java          # Usuario demo + 5 productos (desactivable)
│   ├── controller/
│   │   ├── AuthController.java      # POST /api/auth/register, /api/auth/login
│   │   └── ProductController.java   # CRUD /api/products
│   ├── dto/                         # AuthRequest, RegisterRequest, AuthResponse,
│   │                                # ProductRequest, ProductResponse
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   └── ResourceNotFoundException.java
│   ├── model/
│   │   ├── Product.java             # id, name, brand, category, price, stock,
│   │   │                            # description, createdAt, updatedAt
│   │   ├── User.java                # id, username, email, password, role
│   │   ├── Category.java            # LABIOS, OJOS, ROSTRO, UNAS, CABELLO,
│   │   │                            # CUIDADO_PIEL, OTROS
│   │   └── Role.java                # USER, ADMIN
│   ├── repository/                  # ProductRepository, UserRepository
│   ├── security/
│   │   ├── JwtService.java          # Generar / validar JWT, expira en 24 h
│   │   └── JwtAuthFilter.java       # Lee el header Authorization: Bearer
│   └── service/
│       ├── AuthService.java         # Registro (BCrypt) y login
│       ├── ProductService.java      # Lógica de productos y filtros
│       └── CustomUserDetailsService.java
├── src/main/resources/
│   ├── application.properties       # No se sube a Git (ver .example)
│   └── static/                      # Frontend: index.html, styles.css, app.js
└── src/test/java/com/michelina/glaminventory/
    ├── GlamInventoryIntegrationTest.java  # Flujo completo con H2 (solo tests)
    ├── service/ProductServiceTest.java
    └── security/JwtServiceTest.java
```

## Subirlo a GitHub

```bash
git init
git add .
git commit -m "Glam Inventory: API REST con Spring Boot, JWT y PostgreSQL"
git branch -M main
git remote add origin https://github.com/Michelina999/Glam_Inventory.git
git push -u origin main
```

Verifica antes de subir que `application.properties` no esté en el commit (`git status` no debe mostrarlo).

## Autora

Desarrollado por Michelle Montoya, Ingeniera en Diseño y Desarrollo del Software.
GitHub: https://github.com/Michelina999
