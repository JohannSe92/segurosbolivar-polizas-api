# Reinicio de datos de prueba

`ResetDatosPrueba.sql` es un script **nuevo, no perteneciente al Modulo 1**, creado para facilitar la validacion manual del Modulo 2 (por ejemplo con la coleccion de Postman) sin dejar la base de datos en un estado distinto al inicial.

## ¿Por que existe?

Varios endpoints del Modulo 2 son operaciones de escritura que **modifican permanentemente** los datos semilla cargados por `03_InsertData.sql`:

| Endpoint | Efecto sobre los datos |
|---|---|
| `POST /polizas/{id}/renovar` | Cambia el `Estado` de la poliza a `RENOVADA`, recalcula `ValorCanonMensual`/`ValorPrima` y agrega una fila en `HistorialRenovacion` |
| `POST /polizas/{id}/cancelar` | Cambia el `Estado` de la poliza a `CANCELADA` y cancela en cascada todos sus riesgos `ACTIVO` |
| `POST /polizas/{id}/riesgos` | Inserta un nuevo riesgo en la poliza colectiva |
| `POST /riesgos/{id}/cancelar` | Cambia el `Estado` del riesgo a `CANCELADO` |

Despues de probar estos endpoints (manualmente o con la coleccion de Postman), los datos ya no coinciden con el estado inicial documentado en el README, y algunas pruebas dejan de tener sentido (por ejemplo, volver a renovar una poliza ya `RENOVADA` o `CANCELADA` deberia dar `409 Conflict`, que es el comportamiento correcto, no un error).

`ResetDatosPrueba.sql` permite volver al punto de partida en segundos, sin tener que recrear el esquema completo (no toca `01_CreateDatabase.sql` ni `02_CreateTables.sql`).

## Que hace exactamente

1. Borra las filas actuales de `EventoIntegracionCore`, `HistorialRenovacion`, `Riesgo` y `Poliza`, en ese orden (respeta las llaves foraneas).
2. Reinicia los contadores `IDENTITY` de las 4 tablas a 0, para que el proximo `INSERT` genere de nuevo los IDs `1, 2, 3...`.
3. Vuelve a insertar exactamente los mismos datos de `03_InsertData.sql`: 3 polizas, 5 riesgos, 3 registros de historial y 3 eventos de integracion.

Al terminar, los IDs quedan identicos a los originales (poliza individual = 1, poliza colectiva = 2, riesgo = 1, etc.), que son los mismos valores por defecto configurados en las variables de la coleccion de Postman (`polizaIndividualId`, `polizaColectivaId`, `riesgoId`).

## Como ejecutarlo

Desde SQL Server Management Studio: abrir el archivo y ejecutar (`F5`) contra la base de datos `bdSegurosBolivar`.

Desde `sqlcmd`:

```bash
sqlcmd -S localhost,1433 -d bdSegurosBolivar -i database/ResetDatosPrueba.sql -C
```

(ajusta `-S` a tu servidor/instancia, y agrega `-U`/`-P` si usas autenticacion SQL en vez de autenticacion de Windows con `-E`).

## Cuando usarlo

- Antes de una ronda de pruebas manuales en Postman, para partir de un estado conocido.
- Despues de probar los endpoints de escritura, para dejar la base de datos como estaba antes de compartir el proyecto o repetir la validacion.

No es necesario ejecutarlo despues de las pruebas automatizadas (`mvn clean test`): esas usan mocks (Mockito), nunca tocan la base de datos real.
