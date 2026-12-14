# VetPro · Clínica veterinaria

Aplicación de escritorio (JavaFX + MySQL) para registrar y gestionar pacientes de una clínica veterinaria.

## Qué incluye
- CRUD completo de pacientes (registrar, listar, editar, eliminar) con búsqueda en tiempo real y filtro por especie.
- Jerarquía con herencia y polimorfismo: `Paciente` (abstracta) → `Perro`, `Gato`, `Ave`, cada una con su `calcularCostoConsulta()`.
- Interfaz `Examinable`, enums, excepciones propias, validaciones centralizadas (`Validador`).
- Capas: modelo · DAO (JDBC) · repository · controlador (MVC con FXML).
- Regla de cupo: máximo de pacientes sin alta por especie (perro 10, gato 8, ave 4).

## Requisitos
Java 17+, Maven 3.8+, MySQL 8.

## Cómo ejecutarlo
1. Ejecutar `database/vetpro.sql` completo en MySQL Workbench.
2. Si su MySQL no usa `root` sin clave, editar `USUARIO` y `CLAVE` en `src/main/java/cl/vetpro/db/ConexionBD.java`.
3. Desde esta carpeta: `mvn javafx:run` (o ejecutar `cl.vetpro.Launcher` desde el IDE).

El diagrama entidad-relación está en `docs/MER_VetPro.png`.
