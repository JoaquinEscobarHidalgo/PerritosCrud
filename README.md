# Perritos CRUD (MJL – Sprint 1)

Aplicación de escritorio en **Java 17 + Swing** para administrar perritos en adopción, con **PostgreSQL 18 en Docker**.

| Historia | Qué cubre | Dónde está |
|---|---|---|
| MJL-1 Diseño de interfaz | Lista de perritos con su estado, botones Agregar / Ver / Editar / Eliminar, fondo blanco, verde agua, minimalista | `ui/MainFrame`, `ui/Theme`, `ui/RoundedButton` |
| MJL-3 Create | Ingresar ID, nombre, raza, género, edad, tamaño (Pequeño/Mediano/Grande) y estado | `ui/PerritoFormDialog`, `PerritoDaoJdbc.insertar` |
| MJL-2 Read | Lista de todos los perritos, filtro En adopción / Adoptados, búsqueda y detalle | `MainFrame.recargar`, `ui/PerritoDetalleDialog` |
| MJL-4 Update | Editar raza, género, tamaño, estado de adopción, etc. | `PerritoFormDialog` (modo edición), `PerritoDaoJdbc.actualizar` |
| MJL-5 Delete | Eliminar **solo perritos adoptados**, con confirmación | `MainFrame.eliminar`, `PerritoDaoJdbc.eliminar` |

## Requisitos

- Docker Desktop (abierto)
- IntelliJ IDEA (trae Maven y puede descargar un JDK 17 o superior)

## 1. Levantar la base de datos

En una terminal, dentro de la carpeta del proyecto:

```powershell
docker compose up -d
```

Esto crea el contenedor `perritos-db` con:

| Dato | Valor |
|---|---|
| Host / puerto | `localhost:5433` (el 5432 lo usa tu PostgreSQL de Windows) |
| Base de datos | `perritos_db` |
| Usuario / clave | `perritos` / `perritos123` |

La primera vez ejecuta `db/init.sql`, que crea la tabla `perritos` y carga 5 perritos de ejemplo.

Para verificar que está arriba: `docker ps` (estado `healthy`).

## 2. Ejecutar la app

**Desde IntelliJ:** `File > Open` → selecciona la carpeta `perritos-crud` (detecta el `pom.xml`). Espera a que Maven descargue las dependencias y ejecuta `cl.mjl.perritos.App`.

**Desde la terminal (con Maven instalado):**

```powershell
mvn package
java -jar target/perritos-crud.jar
```

## Usar tu PostgreSQL de Windows en vez de Docker

1. Crea la base: `psql -U postgres -c "CREATE DATABASE perritos_db;"`
2. En `src/main/resources/db.properties` cambia a:
   ```properties
   db.url=jdbc:postgresql://localhost:5432/perritos_db
   db.user=postgres
   db.password=TU_CLAVE
   ```
La app crea la tabla sola si no existe (sin datos de ejemplo).

También puedes sobrescribir la conexión con las variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD`.

## Comandos útiles de Docker

```powershell
docker compose stop          # detener la base (los datos se mantienen)
docker compose start         # volver a levantarla
docker compose down -v       # borrar contenedor y datos (vuelve a cargar los de ejemplo al subir)
docker exec -it perritos-db psql -U perritos -d perritos_db   # entrar a psql dentro del contenedor
```

## Estructura

```
perritos-crud/
├── docker-compose.yml
├── db/init.sql
├── pom.xml
└── src/main/
    ├── resources/db.properties
    └── java/cl/mjl/perritos/
        ├── App.java                 # punto de entrada
        ├── config/Database.java     # conexión JDBC
        ├── model/                   # Perrito, Genero, Tamano
        ├── dao/                     # PerritoDao + implementación JDBC
        └── ui/                      # ventanas Swing y tema visual
```

## Tabla `perritos`

| Columna | Tipo | Notas |
|---|---|---|
| id | INTEGER PK | Lo ingresa el usuario, > 0 |
| nombre | VARCHAR(60) | obligatorio |
| raza | VARCHAR(60) | obligatorio |
| genero | VARCHAR(10) | `MACHO` / `HEMBRA` |
| edad | INTEGER | 0 a 30 años |
| tamano | VARCHAR(10) | `PEQUENO` / `MEDIANO` / `GRANDE` |
| adoptado | BOOLEAN | `false` = en adopción |
| fecha_ingreso | TIMESTAMP | automática |
