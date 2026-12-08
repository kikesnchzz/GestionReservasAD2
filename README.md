# Gestor de Reservas de Espacios (JDBC)

Aplicacion de escritorio Java 21 + JavaFX que gestiona departamentos, profesores, espacios y reservas
de un centro educativo sobre una base de datos MariaDB mediante JDBC.

## Datos tecnicos

| | |
|---|---|
| SGBD | MariaDB |
| Base de datos | `gestion_reservas_centro` |
| URL JDBC | `jdbc:mariadb://localhost:3306/gestion_reservas_centro` |
| Usuario / contraseña | `reservas` / `reservas` |
| Script | `sql/gestion_reservas.sql` |
| Driver | `org.mariadb.jdbc:mariadb-java-client` |

La configuracion de conexion (URL, usuario y contraseña) esta en las constantes de `dao/ConexionBD`.
Por defecto usa el puerto estandar de MariaDB (3306). Si el tuyo es otro, cambia esas constantes.

## Estructura

```
src/main/java/dev/d4nilpzz/
├── modelo/    Departamento, Profesor, Espacio, Reserva, EstadoReserva
├── dao/       ConexionBD, interfaces DAO e implementaciones *DAOJDBC
├── servicio/  CentroEducativo (reglas de negocio), CentroException
└── vista/     MainFX (JavaFX)
sql/           script de creacion y datos iniciales
docs/          documentacion
```

## Puesta en marcha

1. Crear la base de datos ejecutando el script como root:

   ```
   mariadb -u root -p < sql/gestion_reservas.sql
   ```

2. Crear el usuario de la aplicacion:

   ```sql
   CREATE USER 'reservas'@'%' IDENTIFIED BY 'reservas';
   GRANT ALL PRIVILEGES ON gestion_reservas_centro.* TO 'reservas'@'%';
   FLUSH PRIVILEGES;
   ```

3. Ejecutar la aplicacion:

   ```
   ./mvnw javafx:run        (Linux/macOS)
   mvnw.cmd javafx:run      (Windows)
   ```

   Desde IntelliJ tambien se puede ejecutar la clase `dev.d4nilpzz.Launcher`.

El script borra y vuelve a crear la base de datos, asi que sirve tambien para volver a los datos iniciales.

## Contenidos JDBC trabajados

- Conexion con `DriverManager.getConnection(...)` y cierre con try-with-resources.
- `PreparedStatement` con parametros `?` en todos los INSERT, UPDATE, DELETE y SELECT.
- `ResultSet` recorrido con `next()` y `getInt`, `getString`, `getDate`, `getTime`, `getBoolean`.
- Consultas con `JOIN` (profesores con departamento, reservas con profesor y espacio).
- `CallableStatement` con `{? = call fn_contar_reservas_profesor(?)}` (boton *Contar reservas activas* en Profesores).
- `SQLException` capturada en el servicio, registrada en consola y mostrada en un `Alert`.
