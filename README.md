# Modulo 2 - API de Gestion de Polizas (Prueba Tecnica Seguros Bolivar)

API REST desarrollada con **Spring Boot + Spring Data JPA + Hibernate + SQL Server** que implementa el **Modulo 2** de la prueba tecnica: gestion de operaciones sobre las polizas y riesgos creados en el Modulo 1 (renovacion, cancelacion, alta de riesgos y consulta), mas un endpoint mock de integracion con el CORE.

El Modulo 1 (modelo de datos y scripts SQL) no fue modificado. Este proyecto se conecta a la base de datos `bdSegurosBolivar` ya existente, sin alterar tablas, columnas ni relaciones.

## Requisitos

- Java 17
- Maven 3.8+
- SQL Server (instancia local o accesible en red) con la base de datos `bdSegurosBolivar` ya creada mediante los scripts del Modulo 1 (ver carpeta `database/`)

## Configuracion del proyecto

El proyecto es un Maven estandar (`pom.xml` en la raiz). Dependencias principales:

- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-validation`
- `com.microsoft.sqlserver:mssql-jdbc` (driver JDBC, unico punto de dependencia directa del motor de base de datos)
- `spring-boot-starter-test` (JUnit 5 + Mockito + AssertJ, alcance test)

No se usa Lombok, Spring Security, JWT, OAuth, mensajeria, cache distribuido, Docker ni arquitectura de microservicios: el alcance se limita estrictamente a lo solicitado por la prueba.

## Configuracion de conexion a SQL Server

La configuracion vive en `src/main/resources/application.yml`. Por defecto usa **autenticacion SQL estandar** (usuario/password), la opcion mas portable entre entornos:

```yaml
spring:
  datasource:
    url: jdbc:sqlserver://localhost:1433;databaseName=bdSegurosBolivar;encrypt=true;trustServerCertificate=true
    username: sa
    password: YourStrong!Passw0rd
```

**Ajusta `url`, `username` y `password` a tu instancia** antes de ejecutar el proyecto (host, puerto, nombre de usuario y password reales de tu SQL Server). No se requiere ninguna dependencia adicional para este modo: `mssql-jdbc` (declarado en `pom.xml`) es suficiente.

Si tu instancia de SQL Server es nombrada (por ejemplo `SQLEXPRESS`) y no escucha en el puerto 1433, tienes dos opciones:
- Agregar `instanceName=SQLEXPRESS` a la `url` (requiere el servicio **SQL Server Browser** activo), o
- Habilitar el protocolo **TCP/IP** para esa instancia en *SQL Server Configuration Manager* (`SQL Server Network Configuration > Protocols for <INSTANCIA> > TCP/IP > Enabled`) con un puerto estatico (por ejemplo `1433`) y reiniciar el servicio; luego usar ese puerto directamente en la `url` (`localhost:1433`).

### Alternativa: autenticacion integrada de Windows

Tambien es posible conectarse sin usuario/password SQL, usando la cuenta de Windows que ejecuta la aplicacion:

```yaml
spring:
  datasource:
    url: jdbc:sqlserver://localhost:1433;databaseName=bdSegurosBolivar;encrypt=true;trustServerCertificate=true;integratedSecurity=true
```

(sin `username`/`password`). Esto requiere:
- Que el usuario de Windows que ejecuta la aplicacion tenga acceso a la instancia de SQL Server y a la base de datos `bdSegurosBolivar`.
- La dependencia `mssql-jdbc_auth` (ya declarada en `pom.xml`, marcada como opcional/`runtime`) con la **misma version exacta** que `mssql-jdbc`.
- Pasar la carpeta donde Maven descarga esa dependencia (`~/.m2/repository/com/microsoft/sqlserver/mssql-jdbc_auth/12.6.2.x64/`) al `java.library.path` de la JVM al arrancar (ver seccion "Ejecucion del proyecto" mas abajo).

Al ser especifica de Windows y depender de mapear la cuenta del sistema operativo a un login de SQL Server, **no es la opcion recomendada para compartir/evaluar el proyecto en un entorno distinto**; se documenta solo como alternativa.

`spring.jpa.hibernate.naming.physical-strategy` se fija explicitamente en `PhysicalNamingStrategyStandardImpl`: la estrategia por defecto de Spring Boot convierte a `snake_case` incluso los nombres explicitos de `@Column` (por ejemplo `FechaFinVigencia` -> `fecha_fin_vigencia`), lo que no coincide con las columnas `PascalCase` reales creadas por el Modulo 1. Con la estrategia estandar, Hibernate usa los nombres tal como se declaran en las entidades.

`spring.jpa.hibernate.ddl-auto` esta configurado en `none`: Hibernate **nunca** crea, altera ni borra el esquema. La base de datos debe existir previamente (ver seccion siguiente).

## Ejecucion de los scripts SQL

Los scripts originales del Modulo 1 se incluyen sin modificar en la carpeta `database/` y deben ejecutarse en este orden contra tu instancia de SQL Server (por ejemplo desde SQL Server Management Studio o `sqlcmd`):

1. `database/01_CreateDatabase.sql` - crea la base de datos `bdSegurosBolivar` si no existe.
2. `database/02_CreateTables.sql` - crea las tablas `Poliza`, `Riesgo`, `HistorialRenovacion`, `EventoIntegracionCore` y sus indices.
3. `database/03_InsertData.sql` - inserta los datos semilla (3 polizas, 5 riesgos, 3 registros de historial, 3 eventos de integracion).

## Ejecucion del proyecto

Con autenticacion SQL (configuracion por defecto, ver seccion anterior):

```bash
mvn clean install
mvn spring-boot:run
```

La aplicacion queda disponible en `http://localhost:8080`.

> Solo si usas la alternativa de autenticacion integrada de Windows (`integratedSecurity=true`): el driver JDBC necesita la libreria nativa `mssql-jdbc_auth` en el `java.library.path` de la JVM, ya que Maven la descarga a `~/.m2/repository/...` pero no la agrega automaticamente. Arranca con:
> ```bash
> mvn spring-boot:run "-Dspring-boot.run.jvmArguments=-Djava.library.path=<ruta-a-tu-.m2>\repository\com\microsoft\sqlserver\mssql-jdbc_auth\12.6.2.x64"
> ```
> Con autenticacion SQL (la configuracion por defecto de este proyecto) este paso no es necesario.

**Verificado**: contra una instancia real de SQL Server local (instancia nombrada `SQLEXPRESS`, protocolo TCP/IP habilitado en el puerto 1433), `mvn spring-boot:run` arranca correctamente (`Started Modulo2Application`) y los endpoints responden con datos reales de la base de datos:
> - `GET /polizas` (con `x-api-key: 123456`) -> `200 OK` con las 3 polizas semilla.
> - `GET /polizas/2/riesgos` -> `200 OK` con los riesgos de la poliza colectiva.
> - `GET /polizas` sin `x-api-key` -> `401 Unauthorized`.
>
> Esta verificacion se hizo con autenticacion integrada de Windows (una de las dos opciones documentadas); el flujo JDBC de autenticacion SQL usuario/password es el mecanismo estandar de `mssql-jdbc` y no tiene diferencias de comportamiento a nivel de JPA/Hibernate una vez establecida la conexion.
>
> Los endpoints de escritura (renovar, cancelar, agregar riesgo) no se probaron manualmente contra los datos semilla para no alterarlos; su logica de negocio esta cubierta por las 11 pruebas unitarias (ver seccion "Pruebas"). Para probarlos manualmente sin dejar la base de datos alterada, ver la seccion "Reinicio de datos de prueba" mas abajo.

## Reinicio de datos de prueba

Los endpoints de escritura (`renovar`, `cancelar`, `agregar riesgo`, `cancelar riesgo`) modifican permanentemente los datos semilla. Para volver al estado inicial despues de probar manualmente (por ejemplo con la coleccion de Postman), se incluye un script adicional:

- `database/ResetDatosPrueba.sql` - borra y vuelve a insertar los mismos datos semilla de `03_InsertData.sql`, reiniciando los IDs a los valores originales (1, 2, 3...).
- `database/ResetDatosPrueba.md` - documenta por que existe, que hace exactamente y como ejecutarlo.

Este script **no es parte de los scripts originales del Modulo 1** (no crea ni modifica tablas ni el esquema); es una utilidad nueva pensada unicamente para poder repetir la validacion manual del Modulo 2 dejando la base de datos como al principio. Ver `database/ResetDatosPrueba.md` para el detalle completo.

## Seguridad

Todos los endpoints requieren el header:

```
x-api-key: 123456
```

Se implementa mediante un filtro de servlet (`OncePerRequestFilter`), sin Spring Security. Una peticion sin el header, o con un valor incorrecto, recibe `401 Unauthorized` con un cuerpo JSON de error.

## Endpoints implementados

Base URL: `http://localhost:8080`

| Metodo | Endpoint | Descripcion |
|---|---|---|
| GET | `/polizas` | Lista polizas. Admite filtros opcionales `?tipo=INDIVIDUAL\|COLECTIVA` y `?estado=ACTIVA\|RENOVADA\|CANCELADA` |
| GET | `/polizas/{id}/riesgos` | Lista los riesgos asociados a una poliza |
| POST | `/polizas/{id}/renovar` | Renueva una poliza aplicando un IPC. Body: `{ "ipc": 6.5 }` |
| POST | `/polizas/{id}/cancelar` | Cancela una poliza y en cascada todos sus riesgos activos |
| POST | `/polizas/{id}/riesgos` | Agrega un riesgo a una poliza (solo permitido en polizas `COLECTIVA`). Body: `{ "tipoRiesgo": "Inundacion" }` |
| POST | `/riesgos/{id}/cancelar` | Cancela un riesgo individual |
| POST | `/core-mock/evento` | Endpoint mock que simula el envio de un evento al CORE. Body: `{ "evento": "RENOVACION_POLIZA", "polizaId": 1 }` |

### Reglas de negocio aplicadas

- Una poliza `INDIVIDUAL` no puede tener mas de un riesgo asociado (regla ya garantizada por los datos del Modulo 1 y validada por el mismo endpoint de alta, que solo acepta riesgos sobre polizas `COLECTIVA`).
- No se puede renovar una poliza en estado `CANCELADA` (`409 Conflict`).
- Cancelar una poliza cancela automaticamente todos sus riesgos en estado `ACTIVO`.
- Solo se pueden agregar riesgos a polizas de tipo `COLECTIVA` (`409 Conflict` en caso contrario).

Cada operacion de negocio (renovar, cancelar, agregar riesgo, cancelar riesgo) invoca internamente el servicio mock `CoreMockService`, que registra en log el evento simulado enviado al CORE.

## Uso de la coleccion Postman

La coleccion se encuentra en `postman/Modulo2_Polizas_API.postman_collection.json` e incluye los 7 endpoints, organizados por carpeta (`Polizas`, `Riesgos`, `CORE Mock`, `Seguridad`), con variables de coleccion:

- `baseUrl` (por defecto `http://localhost:8080`)
- `apiKey` (por defecto `123456`)
- `polizaIndividualId`, `polizaColectivaId`, `riesgoId` (ids de ejemplo, ajustables segun los datos semilla)

Para usarla: importar el archivo JSON en Postman y ejecutar las peticiones en orden (la carpeta `Seguridad` incluye una peticion sin `x-api-key` para verificar el `401`).

## Pruebas

Pruebas unitarias con JUnit 5 y Mockito sobre la capa de servicio (`PolizaServiceTest`, `RiesgoServiceTest`), cubriendo las 4 reglas de negocio y sus caminos de error:

```bash
mvn clean test
```

Verificado: `mvn clean test` compila los 29 archivos fuente y ejecuta las 11 pruebas unitarias sin errores (`BUILD SUCCESS`, `Tests run: 11, Failures: 0, Errors: 0`).

> Nota sobre JDKs recientes (24+): Mockito (via Byte Buddy) no soporta oficialmente JDK 24 en adelante todavia. Por eso el `pom.xml` habilita `-Dnet.bytebuddy.experimental=true` en la configuracion de `maven-surefire-plugin`; con JDK 17 (el usado como target de compilacion del proyecto) esta bandera no tiene ningun efecto.

## Decisiones tecnicas relevantes

- **DTOs como `record` de Java**: inmutables, sin necesidad de Lombok ni boilerplate de getters/setters.
- **Entidades JPA como POJOs planos** (getters/setters manuales), tambien para no depender de Lombok.
- **Columna `Version` (`ROWVERSION`) de la tabla `Poliza` no mapeada** en la entidad `Poliza`: es un tipo binario autogenerado especifico de SQL Server pensado para control de concurrencia optimista; ninguno de los 6 endpoints requeridos necesita esa funcionalidad, y su mapeo correcto en Hibernate depende de la version exacta del framework, algo que no pudo verificarse por compilacion local.
- **Relacion Poliza-Riesgo modelada como clave foranea plana (`Integer polizaId`)** en vez de `@ManyToOne`/`@OneToMany`: ningun endpoint necesita navegar el grafo de objetos entre ambas entidades, por lo que se evita la complejidad adicional (fetch types, lazy loading) que no aporta valor al alcance pedido.
- **IPC recibido en el body de `POST /polizas/{id}/renovar`**: la prueba no define una fuente externa de IPC, por lo que se opto por el enfoque mas simple y explicito (el cliente de la API lo provee).
- **Renovar una poliza no modifica las fechas de vigencia**, solo el estado, el canon mensual y la prima (recalculados aplicando el IPC), y genera un registro en `HistorialRenovacion`.
- **El mock del CORE se invoca internamente** desde cada operacion de negocio (renovar, cancelar, agregar riesgo, cancelar riesgo), ademas de estar expuesto como endpoint independiente (`POST /core-mock/evento`) para pruebas manuales.
- No se persiste en la tabla `EventoIntegracionCore`: el mock del CORE es puramente informativo (log), tal como se solicito ("no implementar integracion real"), evitando asumir un contrato de columnas no especificado en la prueba.

## Compatibilidad

La solucion fue desarrollada utilizando **SQL Server**.

Durante la implementacion se procuro mantener la logica desacoplada del motor de base de datos mediante **Spring Data JPA** y **Hibernate**, evitando dependencias innecesarias del motor siempre que fue posible.

En caso de requerirse una futura migracion a **Oracle**, unicamente seria necesario ajustar aspectos relacionados con:

- Configuracion del DataSource.
- Dialecto de Hibernate.
- Estrategia de generacion de identificadores (`IDENTITY` / `SEQUENCE`).
- Consultas nativas especificas del motor.
- Componentes documentados durante el desarrollo que dependan del motor de base de datos (por ejemplo, la columna `Version` de tipo `ROWVERSION` en la entidad `Poliza`, deliberadamente no mapeada por ser un tipo exclusivo de SQL Server).

No se genera una guia de migracion; unicamente se documenta esta consideracion como informacion tecnica del proyecto.
