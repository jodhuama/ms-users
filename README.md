# ms-usuarios

Microservicio de **administración de usuarios** del proyecto Oficios Judiciales (OFJU). Registra, consulta y actualiza los usuarios del MVP 1, con su equipo, su rol, sus ausencias temporales y el usuario de la sesión actual.

Está construido con Quarkus 4.0.2 sobre Java 21, expone una API REST (JAX-RS) cuyo contrato está en `src/main/resources/META-INF/openapi.yaml`, y guarda los datos en Azure SQL (SQL Server), esquema `oj`.

## Qué hace

| Área | Qué resuelve |
|---|---|
| Usuarios | Alta de un usuario (matrícula, nombre, correo, rol, equipo, especialidad, referencia de firma y ausencias iniciales), listado con filtros y paginación, consulta por matrícula y actualización. |
| Ausencias | Registro de una ausencia con rango de fechas, listado y anulación. Una ausencia no se borra: se marca como inactiva. |
| Sesión | Datos del usuario que hace la petición (cabecera `X-User-Id`): cuánta carga tiene, sus ausencias vigentes, y permisos y módulos (aún vacíos). |

Reglas principales:
- La matrícula es única. Si ya existe, responde 409.
- Un usuario no se inactiva si tiene casos en atención (depende del gateway de casos abiertos).
- Un usuario inactivo no puede registrar ausencias.
- Las ausencias vigentes de un mismo usuario no se pueden cruzar (409).
- La fecha de inicio de una ausencia no puede ser posterior a la de fin (400).
- Para derivación, el listado puede excluir a los usuarios que están ausentes en la fecha de hoy.

## Operaciones

| Método | Ruta | Operación | Tag |
|---|---|---|---|
| POST | `/users/register` | Registrar usuario | CR - User |
| GET | `/users/retrieve` | Listar usuarios | CR - User |
| GET | `/users/{userId}/retrieve` | Consultar usuario | CR - User |
| PATCH | `/users/{userId}/update` | Actualizar usuario | CR - User |
| GET | `/users/sessions/retrieve` | Usuario de la sesión | BQ - Session |
| POST | `/users/{userId}/absences/register` | Registrar ausencia | BQ - Absence |
| GET | `/users/{userId}/absences/retrieve` | Listar ausencias | BQ - Absence |
| POST | `/users/{userId}/absences/{absenceId}/control` | Anular ausencia (`controlAction` = `CANCEL`) | BQ - Absence |

Cada operación recibe las cabeceras del contrato (`Authorization`, `Request-ID`, `request-date`, `app-code`, `caller-name`, `Ocp-Apim-Subscription-Key`). La cabecera `X-User-Id` identifica a quien hace el cambio y se guarda en la auditoría.

## Estructura del código

```
src/main/java/ofju/usuarios/
├── controller/      Un controlador por grupo de operaciones (una interfaz generada por tag)
├── service/         Interfaces de casos de uso: UserService, UserAbsenceService, SessionService
│   └── impl/        Implementaciones con las reglas de negocio y las transacciones
├── repository/      Consultas Panache: UserRepository, UserAbsenceRepository
├── entity/          User, UserAbsence y AuditLog (auditoría automática)
├── dto/             Records de entrada y salida, con sus validaciones
├── mapper/          UserMapper (MapStruct)
├── validation/      Expresiones regulares y mensajes compartidos (UserRules)
├── client/          Gateway de casos abiertos (OpenCasesGateway)
├── security/        CurrentUser: lee la cabecera X-User-Id
├── exception/       ApiException y los mapeadores de error
├── constant/        UserRole y PaginationDefaults
└── util/            Texts
```

La interfaz de cada controlador se genera desde `openapi.yaml` con el plugin `openapi-generator` (`jaxrs-spec`, `useTags`). Por eso un cambio en el contrato cambia el código generado y puede romper la compilación si el controlador no implementa el método nuevo.

## Configuración

Las credenciales y la URL de la base van en `.env` (no se versiona). Las claves son:

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`
- `PROCESSING_ORDER_URL`: dirección de ms-processing-order, de donde se obtienen los casos abiertos de cada usuario. En local: `http://localhost:8080/business-processing-order`

Puerto HTTP: `8082`. Esquema de base: `oj`.

> Hoy `quarkus.hibernate-orm.schema-management.strategy` está en `update`. Eso permite que Hibernate modifique tablas compartidas al arrancar. Antes de desplegar contra una base compartida conviene cambiarlo a `none`.

## Compilar y probar

Con Maven instalado:

```powershell
mvn clean test
```

Sin conexión a internet, usar el modo offline `mvn -o clean test`. El wrapper `mvnw` puede fallar la verificación SHA-256 en algunos equipos; en ese caso usar la instalación local de Maven.

Ejecutar en desarrollo:

```powershell
mvn quarkus:dev
```

Las pruebas son unitarias con Mockito y Bean Validation (no levantan la base). Cubren el servicio de usuarios, el de ausencias y las validaciones de los DTO.

## Pendientes

- **Casos abiertos:** `OpenCasesClient` los consulta en ms-processing-order (`GET /processing-orders/retrieve`). Se cuentan los estados distintos de `DESESTIMADO` y `FINALIZADO`. Si ese servicio no responde, `currentLoad` se informa en 0 y la inactivación de un usuario se rechaza con 504.
- **Permisos y módulos** de la sesión: se devuelven listas vacías hasta definir el modelo.
- **Dependencias sin uso:** `msal4j` y `azure-identity` están en el pom pero no se usan en el código.
- **Anulación de ausencias:** en el MVP 1 solo se permite `CANCEL`.

## Documentación relacionada

- Contrato de la API: `src/main/resources/META-INF/openapi.yaml` (la interfaz Swagger UI se publica en el servicio).
- Guía para Claude Code y convenciones del código: `CLAUDE.md`.
