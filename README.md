# Ferretería Los Maestros

Backend REST desarrollado con Java 21 y Spring Boot 3.4.0. La API utiliza MySQL, JPA, autenticación JWT y contraseñas protegidas con BCrypt.

## Configuración

La aplicación inicia en el puerto `8080`. La conexión y seguridad pueden configurarse con estas variables de entorno:

| Variable | Valor predeterminado |
| --- | --- |
| `URL_BD` | `jdbc:mysql://localhost:3306/ferreteria_maestros?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago` |
| `USUARIO_BD` | `admin` |
| `CLAVE_BD` | `Ferreteria2026!` |
| `SECRETO_JWT` | `ClaveSuperSecretaFerreteriaLosMaestros2026DuocUCFullstackII` |
| `EXPIRACION_JWT` | `3600000` |
| `ORIGENES_CORS` | `http://localhost:5173` |

Al iniciar, la aplicación crea los roles iniciales, tres cuentas de demostración y tres productos si aún no existen. Las claves iniciales son `Admin1234!`, `Vendedor1234!` y `Cliente1234!`.

## Rutas principales

Todas las rutas de negocio comienzan con `/api/v1`:

| Método | Ruta | Acceso |
| --- | --- | --- |
| `POST` | `/auth/registro` | Público |
| `POST` | `/auth/login` | Público |
| `GET` | `/auth/perfil` | Autenticado |
| `GET` | `/productos` y `/productos/{id}` | Público |
| `POST`, `PUT` | `/productos` y `/productos/{id}` | Administrador o vendedor |
| `DELETE` | `/productos/{id}` | Administrador |
| `GET`, `POST` | `/usuarios` | Administrador |
| `GET`, `PUT`, `DELETE` | `/usuarios/{id}` | Según rol y propietario |
| `GET`, `POST` | `/pedidos` | Autenticado; los clientes ven solo sus pedidos |
| `GET` | `/pedidos/{id}` | Según rol y propietario |
| `PATCH` | `/pedidos/{id}/estado` | Administrador o vendedor |

La documentación OpenAPI está disponible en `/swagger-ui.html`.

## Compilación

En Windows:

```powershell
.\mvnw.cmd clean compile
```
