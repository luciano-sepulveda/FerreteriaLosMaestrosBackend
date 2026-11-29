# Ferretería Los Maestros

## Identificación

- **Proyecto:** Ferretería Los Maestros
- **Caso:** API para el catálogo, inventario, usuarios y pedidos de una ferretería
- **Integrante:** Luciano Sepulveda Valdes
- **Sección:** [NÚMERO_DE_SECCIÓN]
- **Repositorio frontend:** https://github.com/luciano-sepulveda/React-FerreteriaLosMaestros
- **Carpeta de Drive con ERS, manual de usuario y documento de integración:** https://drive.google.com/drive/folders/1Ohfo5ks348yBIH9QcuKaWfnINH91GmTV

Las cuentas `admin@ferreteria.cl`, `vendedor@ferreteria.cl` y `cliente@ferreteria.cl` son para demostración. No las usaría en producción.

## Decisiones técnicas

- **Spring Boot 3.3.5:** elegí esta versión porque es la que usa el proyecto y me permitió integrar la API con las herramientas del ecosistema Spring.
- **Java 21:** es la versión objetivo con la que compilo y ejecuto el backend.
- **Amazon EC2:** ahí dejé desplegada la aplicación para poder probarla como servicio y acceder a Swagger.
- **MySQL en Amazon Aurora/RDS:** escogí una base relacional administrada para guardar usuarios, productos y pedidos, junto con sus relaciones.
- **Spring Data JPA:** lo uso para relacionar las entidades y consultar la base de datos desde repositorios, sin escribir SQL para cada operación.
- **Spring Security:** me sirve para proteger las rutas y decidir qué puede hacer cada rol. La API no mantiene sesiones en el servidor.
- **BCrypt con factor 12:** guardo las claves como hashes, no como texto. El factor 12 hace más costoso probar claves robadas.
- **jjwt con HS256:** uso esta biblioteca para firmar y validar los JWT que identifican las solicitudes autenticadas.
- **springdoc-openapi:** genera la documentación de la API y la interfaz de Swagger UI, que usé para probar las rutas.
- **Jakarta Validation:** valida los datos que recibo, como formatos, longitudes y cantidades permitidas.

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

Decidí relacionar los pedidos con sus detalles y productos para mantener claro qué se compró. Cada detalle conserva el precio y subtotal del momento de la compra. También valido que el correo sea único y que haya stock suficiente antes de crear un pedido.

## Organización y responsabilidades

| Paquete | Qué dejé ahí |
| --- | --- |
| `controlador` | Las rutas REST y la comunicación HTTP. |
| `servicio` | Las reglas de negocio, permisos por propietario y conversiones de entidades a DTO. |
| `repositorio` | Las consultas y operaciones con Spring Data JPA. |
| `modelo` | Las entidades y sus relaciones. |
| `dto` | Los datos que entran y salen de la API, separados del modelo persistido. |
| `seguridad` | Spring Security, autenticación JWT, carga de usuarios y documentación OpenAPI. |
| `excepcion` | La traducción de errores de negocio, autorización y validación a respuestas HTTP. |

## API

Las rutas de negocio comienzan con `/api/v1`.

| Método | Ruta | Permiso | Pantalla del frontend que la usa |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/registro` | Público | Pantalla de registro |
| `POST` | `/api/v1/auth/login` | Público | Pantalla de inicio de sesión |
| `GET` | `/api/v1/auth/perfil` | Autenticado | Se llama al recargar la página para restaurar la sesión |
| `GET` | `/api/v1/productos` | Público | Catálogo, ofertas e inicio |
| `GET` | `/api/v1/productos/{id}` | Público | Detalle del producto |
| `POST` | `/api/v1/productos` | Administrador o vendedor | Panel de administración, pestaña de productos e inventario |
| `PUT` | `/api/v1/productos/{id}` | Administrador o vendedor | Panel de administración, pestaña de productos e inventario |
| `DELETE` | `/api/v1/productos/{id}` | Administrador | Panel de administración, pestaña de productos e inventario |
| `GET` | `/api/v1/usuarios` | Administrador | Panel de administración, pestaña de usuarios |
| `GET` | `/api/v1/usuarios/{id}` | Propietario autenticado o administrador | Panel de administración, pestaña de usuarios |
| `POST` | `/api/v1/usuarios` | Administrador | Panel de administración, pestaña de usuarios |
| `PUT` | `/api/v1/usuarios/{id}` | Propietario autenticado o administrador | Panel de administración, pestaña de usuarios |
| `DELETE` | `/api/v1/usuarios/{id}` | Administrador | Panel de administración, pestaña de usuarios |
| `POST` | `/api/v1/pedidos` | Autenticado | Carrito, al confirmar la compra |
| `GET` | `/api/v1/pedidos` | Autenticado; administradores y vendedores ven todos | Panel de administración, pestaña de pedidos |
| `GET` | `/api/v1/pedidos/{id}` | Propietario autenticado, administrador o vendedor | Panel de administración, pestaña de pedidos |
| `PATCH` | `/api/v1/pedidos/{id}/estado` | Administrador o vendedor | Panel de administración, pestaña de pedidos |
| `GET` | `/api/v1/roles` | Administrador | Formulario de usuarios del panel de administración |

Swagger está disponible en http://52.200.244.214:8080/swagger-ui/index.html. Abro esa dirección en el navegador y, para probar una ruta protegida, presiono **Authorize** y pego el token JWT.

## Seguridad

### Contraseñas y tokens

Guardo las claves con BCrypt y factor 12; nunca incluyo la clave ni su hash en los DTO de salida.

El JWT usa HS256 y vence después de una hora (`3600000` ms). Incluye el correo, el identificador de usuario, el rol, el emisor y el destinatario. Al validarlo, compruebo la firma y esos datos. Después consulto la cuenta en la base: si no existe o está inactiva, la solicitud queda sin autenticación; si sigue activa, uso el rol que tiene en ese momento. Una solicitud protegida sin autenticación recibe 401 y, si el rol no alcanza, recibe 403.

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

### Cierre de sesión y vigencia del token

Al cerrar sesión, el frontend borra el token del navegador. Eso no revoca un token que ya se emitió: sigue siendo válido hasta que vence, una hora después de iniciar sesión. No hay refresh token, así que al vencer hay que iniciar sesión de nuevo. Si desactivo la cuenta, el filtro deja de autenticarla; si cambia de rol, usa el nuevo. Detecta ambos cambios en la siguiente solicitud porque consulta la base de datos cada vez.

El límite de intentos de inicio de sesión quedó pendiente. Para las decisiones de seguridad también revisé estas guías:

- [OWASP Password Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html)
- [OWASP REST Security Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/REST_Security_Cheat_Sheet.html)

## Ejecución

El backend corre con Java 21 en la EC2. Las pruebas se ejecutan con `./mvnw test`.

Para ejecutar la aplicación localmente se necesita Java 21 y acceso a MySQL. Las pruebas usan H2 en memoria, así que no requieren MySQL.

Configuro estas variables de entorno antes de iniciar la aplicación. No guardo valores secretos en el repositorio:

| Variable | Descripción |
| --- | --- |
| `URL_BD` | URL JDBC. Por defecto apunta a `jdbc:mysql://localhost:3306/ferreteria_maestros`. |
| `USUARIO_BD` | Usuario de la base de datos; valor predeterminado `admin`. |
| `CLAVE_BD` | Clave de MySQL. |
| `SECRETO_JWT` | Secreto de firma de al menos 32 caracteres. |
| `EXPIRACION_JWT` | Duración del token en milisegundos; valor predeterminado `3600000`. |
| `ORIGENES_CORS` | Orígenes permitidos separados por comas; valor predeterminado `http://localhost:5173`. |
| `CLAVE_ADMIN_DEMO` | Clave opcional de la cuenta demo de administración; por defecto `Admin1234!`. |
| `CLAVE_VENDEDOR_DEMO` | Clave opcional de la cuenta demo de vendedor; por defecto `Vendedor1234!`. |
| `CLAVE_CLIENTE_DEMO` | Clave opcional de la cuenta demo de cliente; por defecto `Cliente1234!`. |

## Estado del trabajo

Las pruebas manuales de las operaciones implementadas las hice en Swagger. También dejé ocho pruebas automáticas repartidas entre `ProductoServicioTest`, `RolControladorTest`, `FiltroAutenticacionJwtTest` y `BackendApplicationTests`.

| Operación | Estado (Listo / En avance / Pendiente) | Cómo lo probé |
| --- | --- | --- |
| Registro, inicio de sesión y perfil | Listo | Swagger, [FECHA_DE_PRUEBAS], con evidencia en el video [LINK_DEL_VIDEO] |
| Consulta, creación, actualización y desactivación de productos | Listo | Swagger, [FECHA_DE_PRUEBAS], con evidencia en el video [LINK_DEL_VIDEO] |
| Consulta y administración de usuarios | Listo | Swagger, [FECHA_DE_PRUEBAS], con evidencia en el video [LINK_DEL_VIDEO] |
| Creación y consulta de pedidos | Listo | Swagger, [FECHA_DE_PRUEBAS], con evidencia en el video [LINK_DEL_VIDEO] |
| Cambio de estado de pedidos | Listo | Swagger, [FECHA_DE_PRUEBAS], con evidencia en el video [LINK_DEL_VIDEO] |
| Consulta de roles | Listo | Swagger, [FECHA_DE_PRUEBAS], con evidencia en el video [LINK_DEL_VIDEO] |
| Validación de JWT, estado de la cuenta y rol vigente | Listo | Swagger, [FECHA_DE_PRUEBAS], con evidencia en el video [LINK_DEL_VIDEO] |
| Límite de intentos de login | Pendiente | Pendiente de implementar y probar |

## Checklist final de la guía 19

- [x] Identificación del proyecto, caso, integrante, repositorio frontend y carpeta de Drive.
- [ ] Número de sección completado.
- [x] Decisiones técnicas y versiones documentadas.
- [x] Diagrama entidad-relación y reglas de integridad descritos.
- [x] Responsabilidades de los paquetes y rutas, permisos y pantallas relacionadas.
- [x] Swagger, seguridad, vigencia de tokens y cierre de sesión explicados.
- [x] Variables de entorno descritas sin publicar secretos.
- [x] Estado del trabajo y pruebas automáticas informados.
- [ ] Límite de intentos de login implementado y probado.

## Dificultades y próximos pasos

Dejé pendiente el límite de intentos de login y me falta completar el número de sección, la fecha y el enlace del video de evidencia. Como siguiente mejora, quiero agregar más pruebas automáticas a nivel HTTP para revisar los flujos completos de la API.
