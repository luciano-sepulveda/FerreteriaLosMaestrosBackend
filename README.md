# Ferretería Los Maestros

## Identificación

- **Proyecto:** Ferretería Los Maestros
- **Caso:** API de gestión de catálogo, inventario, usuarios y pedidos de una ferretería
- **Asignatura:** DSY1104
- **Integrante:** Luciano Sepulveda Valdes
- **Sección:** `<completar>`
- **Repositorio frontend:** `<URL del repositorio frontend>`
- **Evidencias y entrega en Drive:** `<completar>`

Las cuentas `admin@ferreteria.cl`, `vendedor@ferreteria.cl` y `cliente@ferreteria.cl` son **solo para demostración**. No deben utilizarse como cuentas de producción.

## Decisiones técnicas

- **Spring Boot 3.4:** estructura la API REST, configura el ciclo de vida de la aplicación y facilita la integración con seguridad, validación y persistencia.
- **Java 21:** versión objetivo del proyecto y de su compilación.
- **Amazon EC2:** opción de ejecución de la aplicación, separando el despliegue del backend de la base de datos.
- **MySQL en Amazon Aurora/RDS:** persistencia relacional administrada, adecuada para las relaciones entre cuentas, catálogo y pedidos.
- **Spring Data JPA:** mapea las entidades y relaciones y realiza consultas mediante repositorios. `spring.jpa.hibernate.ddl-auto=update` actualiza el esquema al iniciar.
- **Spring Security:** protege las rutas y aplica las reglas de acceso por rol y propiedad del recurso. La API utiliza sesiones sin estado.
- **BCrypt con factor 12:** almacena claves con un algoritmo adaptativo y sal. La elección sigue las recomendaciones de OWASP para almacenamiento de contraseñas: [OWASP Password Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html).
- **jjwt:** emite y verifica tokens JWT firmados con HS256.
- **springdoc-openapi:** genera la especificación OpenAPI y la interfaz Swagger UI a partir de controladores y DTO.
- **Jakarta Validation:** valida cuerpos de entrada, incluyendo formatos, longitudes, cantidades y valores no negativos.

## Diseño de datos

```mermaid
erDiagram
    roles {
        BIGINT id PK
        VARCHAR nombre UK
    }

    usuarios {
        BIGINT id PK
        VARCHAR nombre
        VARCHAR correo UK
        VARCHAR clave_hash
        BOOLEAN activo
        BIGINT rol_id FK
    }

    productos {
        BIGINT id PK
        VARCHAR codigo
        VARCHAR nombre
        VARCHAR descripcion
        VARCHAR categoria
        DECIMAL precio
        INT stock
        INT stock_minimo
        VARCHAR imagen_url
        BOOLEAN activo
    }

    pedidos {
        BIGINT id PK
        BIGINT usuario_id FK
        DATETIME fecha_creacion
        VARCHAR estado
        VARCHAR direccion_entrega
        DECIMAL total
    }

    detalles_pedido {
        BIGINT id PK
        BIGINT pedido_id FK
        BIGINT producto_id FK
        INT cantidad
        DECIMAL precio_unitario
        DECIMAL subtotal
    }

    roles ||--o{ usuarios : asigna
    usuarios ||--o{ pedidos : crea
    pedidos ||--|{ detalles_pedido : contiene
    productos ||--o{ detalles_pedido : aparece_en
```

Reglas de integridad y negocio:

- El correo de usuario es obligatorio y único.
- El stock y la cantidad solicitada se validan para evitar valores negativos o cantidades menores que uno. Antes de crear un pedido se comprueba que exista stock suficiente.
- Los productos y usuarios se desactivan mediante el campo `activo`; no se eliminan físicamente mediante las operaciones de la API.
- El código y el stock mínimo del producto son opcionales para permitir registros existentes sin esos valores.
- Cada detalle conserva el precio unitario y subtotal aplicados al momento de crear el pedido.

## Organización y responsabilidades

| Paquete | Responsabilidad |
| --- | --- |
| `controlador` | Define las rutas REST, recibe las solicitudes y devuelve respuestas HTTP. |
| `servicio` | Implementa las reglas de negocio, permisos por propietario y conversiones de entidades a DTO. |
| `repositorio` | Accede a las entidades mediante Spring Data JPA. |
| `modelo` | Contiene las entidades persistidas y sus relaciones. |
| `dto` | Define los datos de entrada y salida de la API, separados del modelo persistido. |
| `seguridad` | Configura Spring Security, autenticación JWT, carga de usuarios y documentación OpenAPI. |
| `excepcion` | Traduce errores de negocio, autorización y validación a respuestas HTTP. |

## API

Las rutas de negocio comienzan con `/api/v1`.

| Método | Ruta | Permiso |
| --- | --- | --- |
| `POST` | `/api/v1/auth/registro` | Público |
| `POST` | `/api/v1/auth/login` | Público |
| `GET` | `/api/v1/auth/perfil` | Autenticado |
| `GET` | `/api/v1/productos` | Público |
| `GET` | `/api/v1/productos/{id}` | Público |
| `POST` | `/api/v1/productos` | Administrador o vendedor |
| `PUT` | `/api/v1/productos/{id}` | Administrador o vendedor |
| `DELETE` | `/api/v1/productos/{id}` | Administrador |
| `GET` | `/api/v1/usuarios` | Administrador |
| `GET` | `/api/v1/usuarios/{id}` | Propietario autenticado o administrador |
| `POST` | `/api/v1/usuarios` | Administrador |
| `PUT` | `/api/v1/usuarios/{id}` | Propietario autenticado o administrador |
| `DELETE` | `/api/v1/usuarios/{id}` | Administrador |
| `POST` | `/api/v1/pedidos` | Autenticado |
| `GET` | `/api/v1/pedidos` | Autenticado; administradores y vendedores ven todos |
| `GET` | `/api/v1/pedidos/{id}` | Propietario autenticado, administrador o vendedor |
| `PATCH` | `/api/v1/pedidos/{id}/estado` | Administrador o vendedor |
| `GET` | `/api/v1/roles` | Administrador |

Swagger UI se sirve en `<URL real: http://IP-EC2:8080/swagger-ui.html>`. Reemplaza `IP-EC2` por la IP pública o el nombre DNS real de la instancia. La documentación local está en `http://localhost:8080/swagger-ui.html`.

## Seguridad

### Contraseñas y tokens

Las claves se almacenan como hashes BCrypt con factor 12; nunca se incluyen en el DTO de salida. La API no devuelve el campo `clave` ni `claveHash`.

El JWT usa HS256 y tiene una vigencia predeterminada de una hora (`3600000` ms). Incluye el correo como sujeto, identificador de usuario, rol, emisor y destinatario. Al validar el token se comprueban la firma, expiración, emisor y destinatario. Luego, el filtro consulta la cuenta por correo: si no existe o está inactiva, no establece autenticación; si está activa, obtiene el rol vigente desde la base de datos. Una solicitud protegida con token inválido, expirado o revocado recibe 401; una cuenta autenticada sin permisos suficientes recibe 403.

### Flujo de inicio de sesión

```mermaid
sequenceDiagram
    actor Cliente
    participant API
    participant Autenticacion as AuthenticationManager
    participant Base as MySQL
    participant JWT as Servicio JWT

    Cliente->>API: POST /api/v1/auth/login con correo y clave
    API->>Autenticacion: autenticar credenciales
    Autenticacion->>Base: buscar usuario y comprobar hash BCrypt
    Base-->>Autenticacion: usuario activo y rol
    Autenticacion-->>API: autenticación correcta
    API->>JWT: firmar token HS256
    JWT-->>API: token con vencimiento, emisor y destinatario
    API-->>Cliente: 200 OK con token Bearer
```

### Flujo de una llamada protegida

```mermaid
sequenceDiagram
    actor Cliente
    participant API
    participant JWT as Filtro JWT
    participant Base as MySQL
    participant Seguridad as Spring Security

    Cliente->>API: Solicitud con Authorization: Bearer
    API->>JWT: validar firma, expiración, emisor y destinatario
    JWT->>Base: buscar usuario por correo del token
    alt Token inválido, usuario inexistente o inactivo
        JWT->>Seguridad: continuar sin autenticación
        Seguridad-->>Cliente: 401 No autenticado
    else Usuario activo
        Base-->>JWT: usuario y rol vigente
        JWT->>Seguridad: establecer autenticación con rol de base de datos
        alt Rol insuficiente
            Seguridad-->>Cliente: 403 Acceso denegado
        else Permiso concedido
            Seguridad-->>Cliente: respuesta del recurso
        end
    end
```

La API es stateless y no ofrece una ruta de cierre de sesión ni una lista de revocación individual: el cliente debe borrar su token al cerrar sesión. Un token restante solo se acepta hasta que expire, salvo que la cuenta sea desactivada; en ese caso el filtro deja de aceptarlo en la siguiente solicitud protegida.

El límite de intentos de inicio de sesión está **pendiente de implementación y prueba**.

## Ejecución

Requisitos: Java 21 y MySQL accesible. Para las pruebas se usa H2 en memoria; no se necesita MySQL para ejecutarlas.

Configura las variables de entorno antes de iniciar la aplicación. No guardes valores secretos en el repositorio:

| Variable | Descripción |
| --- | --- |
| `URL_BD` | URL JDBC. Por defecto apunta a `jdbc:mysql://localhost:3306/ferreteria_maestros`. |
| `USUARIO_BD` | Usuario de la base de datos; valor predeterminado `admin`. |
| `CLAVE_BD` | Clave de MySQL: `<definir en variable de entorno>`. |
| `SECRETO_JWT` | Secreto de firma: `<definir en variable de entorno>`. Debe tener al menos 32 caracteres. |
| `EXPIRACION_JWT` | Duración del token en milisegundos; valor predeterminado `3600000`. |
| `ORIGENES_CORS` | Orígenes permitidos separados por comas; valor predeterminado `http://localhost:5173`. |

Ejemplo de configuración local en PowerShell, reemplazando los marcadores por valores propios:

```powershell
$env:URL_BD = "jdbc:mysql://localhost:3306/ferreteria_maestros?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago"
$env:USUARIO_BD = "admin"
$env:CLAVE_BD = "<completar>"
$env:SECRETO_JWT = "<completar con al menos 32 caracteres>"
$env:ORIGENES_CORS = "http://localhost:5173"
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

Las pruebas se ejecutan con:

```powershell
.\mvnw.cmd test
```

El perfil de pruebas utiliza una base H2 aislada y un secreto de prueba, sin conectarse a MySQL.

En este entorno está instalado Java 17, no Java 21. Por eso `.\mvnw.cmd test` con el objetivo normal del proyecto se detiene al compilar con `release version 21 not supported`. Como validación adicional, la suite completa se ejecutó con un override temporal de Maven a Java 17 y H2; los ocho tests pasaron. Esta ejecución no cambia el objetivo Java 21 del proyecto y debe repetirse con Java 21 antes de entregar.

## Estado del trabajo

`Probado` indica únicamente la cobertura de pruebas automáticas que han pasado; no equivale a una prueba manual de toda la ruta HTTP.

| Operación | Diseñado | Implementado | Probado |
| --- | --- | --- | --- |
| Crear producto | Validar y guardar datos de catálogo | Sí | `ProductoServicioTest.crearGuardaCodigoYStockMinimo` |
| Convertir producto a salida | Incluir código y usar stock mínimo 5 si es nulo | Sí | `ProductoServicioTest.convertirProductoDevuelveCincoCuandoStockMinimoEsNulo` |
| Actualizar producto inactivo | Rechazar la actualización con recurso no encontrado | Sí | `ProductoServicioTest.actualizarProductoInactivoLanzaRecursoNoEncontrado` |
| Listar roles | Devolver identificador y nombre | Sí | `RolControladorTest.listarDevuelveLosIdentificadoresYNombresDeRoles` |
| Registro, inicio de sesión y perfil | Autenticar y responder con códigos HTTP documentados | Sí | Pendiente de prueba manual |
| Listar, consultar y desactivar productos por HTTP | Respetar accesos públicos y roles | Sí | Pendiente de prueba manual |
| Administración de usuarios | Aplicar permisos por rol y propietario | Sí | Pendiente de prueba manual |
| Creación y consulta de pedidos | Validar productos y stock | Sí | Pendiente de prueba manual |
| Cambio de estado de pedidos | Validar transición y reposición de stock al cancelar | Sí | Pendiente de prueba manual |
| Revocación parcial de JWT | Verificar cuenta activa y tomar rol desde la base de datos | Sí | `FiltroAutenticacionJwtTest` (3 tests pasaron con override temporal a Java 17) |
| Carga del contexto de pruebas con H2 | Evitar depender de MySQL en `BackendApplicationTests` | Sí | `BackendApplicationTests.contextLoads` pasó con override temporal a Java 17 |
| Límite de intentos de login | Limitar intentos fallidos | Pendiente | Pendiente |

## Checklist final de la guía 19

- [x] Identificación del proyecto, caso, asignatura e integrante.
- [x] Marcadores para sección, repositorio frontend, dirección real de Swagger y evidencias en Drive.
- [x] Decisiones técnicas justificadas y referencia OWASP.
- [x] Diagrama entidad-relación y reglas de integridad.
- [x] Responsabilidades de los paquetes y tabla de rutas y permisos.
- [x] Seguridad, flujos JWT, respuestas 401/403 y política de cierre de sesión.
- [x] Variables de entorno documentadas sin publicar credenciales.
- [x] Estado de implementación y pruebas separado de las pruebas manuales pendientes.
- [ ] Completar los marcadores personales y validar manualmente las operaciones pendientes.
- [ ] Implementar y probar el límite de intentos de inicio de sesión.
