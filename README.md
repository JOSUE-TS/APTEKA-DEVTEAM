# APTEKA PERÚ

Este repositorio inicia la implementación del sistema de farmacia APTEKA.
El primer módulo es el catálogo de productos: permite registrar productos, consultarlos y desactivarlos sin borrar su historial.

## Tecnologías

- Java 21
- Spring Boot 3.5
- Spring MVC y Thymeleaf para la interfaz web
- PostgreSQL y JDBC
- Maven

El avance define una aplicación web en Java y PostgreSQL.
Se eligió Spring Boot para iniciar el servidor web integrado junto con la aplicación. Java 21 y Maven cumplen los requisitos publicados para Spring Boot 3.5.

## Estructura

```text
src/main/java/pe/apteka/
├── acceso/       # DTO, interfaces DAO e implementación JDBC
├── controlador/  # Controlador web Spring MVC
├── modelo/       # Modelo de dominio
└── servicio/     # Validaciones y coordinación del módulo
src/main/resources/
├── static/estilos/       # Estilos de la interfaz
├── templates/            # Vista Thymeleaf
├── application.properties # Configuración de conexión
└── db/schema.sql         # Tabla inicial del prototipo
```

## Preparar PostgreSQL

1. Crear una base de datos vacía llamada `apteka`.
2. Abrir el Query Tool de esa base en pgAdmin y ejecutar `src/main/resources/db/schema.sql`.

## Iniciar la aplicación

Configura la URL, el usuario y la clave de PostgreSQL en PowerShell antes de iniciar la aplicación. Cambia los valores para que coincidan con tu instalación:

```powershell
$env:APTEKA_DB_URL = "jdbc:postgresql://localhost:5432/apteka"
$env:APTEKA_DB_USUARIO = "postgres"
$env:APTEKA_DB_CLAVE = "tu_clave_local"
```

Después inicia con:

```powershell
mvn spring-boot:run
```

La primera vez Maven descargará las dependencias. Cuando la consola indique que la aplicación arrancó, abre `http://localhost:8080/productos`.
Para detenerla, presiona `Ctrl+C` en esa consola.
