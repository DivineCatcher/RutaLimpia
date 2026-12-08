# RutaLimpia

Aplicación de escritorio para gestionar órdenes de limpieza de vidrios y tapices, con cálculo de valores y persistencia en MySQL.

EFT · DSY1102 – Programación Orientada a Objetos · Duoc UC

## Equipo

- **Integrantes:** Valeria Muñoz y Felipe Hernández
- **Sección:** 001D
- **Docente:** Arturo Vargas
- **Fecha:** 29/11/2026
- **Variantes asignadas:** R2 / I1
- **Repositorio:** https://github.com/DivineCatcher/RutaLimpia

## Cómo ejecutar

1. Ejecutar `sql/schema.sql` en MySQL Workbench (crea la base `rutalimpia` con datos de prueba).
2. En `src/main/resources`, copiar `db.properties.example` como `db.properties` y completar el usuario y la contraseña de MySQL.
3. Ejecutar con Maven: `mvn javafx:run` (o en IntelliJ: **Maven → Plugins → javafx → javafx:run**).

**Tecnologías:** Java 21, JavaFX, Maven, MySQL y JDBC.

   ```
   mvn javafx:run
   ```
