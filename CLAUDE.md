# ms-usuarios · guía para Claude

Microservicio de administración de usuarios de Oficios Judiciales (OFJU). Quarkus 4.0.2, Java 21, JAX-RS (`quarkus-rest`), Hibernate ORM con Panache, Azure SQL y MapStruct. Descripción funcional y operaciones en `README.md`.

## Mapa del proyecto

| Qué | Dónde |
|---|---|
| Contrato de la API (fuente de verdad de rutas, cabeceras y respuestas) | `src/main/resources/META-INF/openapi.yaml` |
| Código generado a partir del contrato (no editar) | `target/generated-sources/openapi` |
| Controladores (uno por tag) | `controller/`: `UserController` (CR - User), `UserAbsenceController` (BQ - Absence), `SessionController` (BQ - Session) |
| Casos de uso | `service/`: `UserService`, `UserAbsenceService`, `SessionService`, con sus implementaciones en `service/impl/` |
| Consultas | `repository/`: `UserRepository` (con `Filter` anidado), `UserAbsenceRepository` |
| Entidades | `entity/`: `User` y `UserAbsence` extienden `AuditLog` |
| DTO y validaciones | `dto/UserDtos.java` (records), `validation/UserRules.java` (expresiones y mensajes) |
| Errores | `exception/`: `ApiException` y los mapeadores |
| Secretos | `.env` (no se versiona; nunca copiar sus valores a documentos ni a respuestas) |

## Arquitectura y reglas

- **Un controlador y un servicio por área.** Las áreas son usuario, ausencias y sesión. No mezclar operaciones de ausencias en `UserService`.
- **Dependencias en un solo sentido.** `UserServiceImpl` depende de `UserAbsenceService` (para registrar ausencias al crear un usuario). `UserAbsenceServiceImpl` no depende de `UserService`. Mantener esa dirección.
- **Auditoría automática.** `AuditLog` completa `createdAt`, `createdBy`, `updatedAt` y `updatedBy` en `@PrePersist` y `@PreUpdate`. No asignar esos campos a mano en los servicios. El actor sale del contexto de la petición (cabecera `X-User-Id`); fuera de una petición queda `SYSTEM` solo al crear.
- **Validación en la entrada.** Las anotaciones de Bean Validation van en los DTO y las firmas de los servicios usan `@Valid`. Las reglas que comparan dos campos (como fechas) se validan en el servicio con `ApiException.badRequest`.
- **Mensajes y expresiones en `UserRules`.** No repetir textos ni expresiones regulares en otros archivos.
- **Constantes de rol en `UserRole`.** No escribir roles como texto suelto en el código.
- **Nombres en inglés y camelCase** para clases, métodos y variables, salvo los nombres de rutas y campos del contrato, que vienen del libro de APIs.
- **Sin comentarios en el código Java.** El nombre de la clase, del método y de la variable debe bastar. La documentación va en `README.md` y en el contrato.
- **Rutas del contrato iguales al libro de APIs.** No renombrar rutas de forma local; cambiar primero el contrato y acordarlo con el equipo.

## Errores de la API

- `ApiException` lleva un código HTTP y, opcionalmente, una lista de `ExceptionDetail` (código, descripción, campo).
- Conflictos de negocio: 409 con detalles (`MATRICULA_DUPLICADA`, `CASO_EN_ATENCION`, `AUSENCIA_SOLAPADA`, `USUARIO_INACTIVO`, `AUSENCIA_ANULADA`).
- Entrada inválida: 400. La validación de anotaciones la responde `ConstraintViolationExceptionMapper`; las reglas de servicio usan `ApiException.badRequest(mensaje)`.
- Errores no controlados: 500 por `UnexpectedExceptionMapper`.

## Comandos

```powershell
mvn -o clean test      # compilar y probar sin red
mvn quarkus:dev        # desarrollo (puerto 8082)
```

- `mvnw` falla la verificación SHA-256 en este equipo. No la saltarse: usar la instalación local de Maven.
- Después de cambiar `openapi.yaml`, ejecutar `mvn clean` antes de compilar para regenerar las interfaces (`CrUserApi`, `BqAbsenceApi`, `BqSessionApi`).

## Estado conocido

- `OpenCasesClient` consulta a ms-processing-order (`PROCESSING_ORDER_URL`). Son casos abiertos todos los que no están en `DESESTIMADO` ni `FINALIZADO`. Si el servicio no responde, `currentLoad` se informa en 0 con un aviso en el registro y la inactivación de un usuario se rechaza con 504.
- Permisos y módulos de la sesión están vacíos hasta definir el modelo.
- `msal4j` y `azure-identity` están en el pom sin uso.
- `quarkus.hibernate-orm.schema-management.strategy=update` modifica tablas compartidas al arrancar. Cambiar a `none` antes de usar una base compartida.
- Los cambios del árbol de trabajo no son de esta sesión: hay archivos modificados o eliminados que no se han revisado. No revertirlos sin preguntar.

## Pruebas

- Unitarias con Mockito en `src/test/java/ofju/usuarios/service/impl/` y de validación en `validation/`.
- Cada regla de negocio nueva lleva su prueba en el servicio correspondiente.
