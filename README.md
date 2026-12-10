# APTEKA PERÚ

Aplicación web para apoyar la operación de APTEKA PERÚ S.A.C. Incluye catálogo y usuarios; directorios de clientes y proveedores; inventario por lotes y entradas; pedidos, preparación y despacho; devoluciones e incidencias; reportes y alertas.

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
├── templates/            # Vistas Thymeleaf
├── application.properties # Configuración de conexión
└── db/schema.sql         # Esquema de tablas del sistema
```

## Preparar PostgreSQL

1. Crear una base de datos llamada `apteka`.
2. Abrir el Query Tool de esa base en pgAdmin y ejecutar el archivo `src/main/resources/db/schema.sql`. El script crea las tablas que usa la aplicación; puede volver a ejecutarse para incorporar las tablas nuevas del avance.

## Iniciar la aplicación

Configura la URL, el usuario y la clave de PostgreSQL en PowerShell antes de iniciar la aplicación. Cambia los valores para que coincidan con tu instalación:

```powershell
$env:APTEKA_DB_URL = "jdbc:postgresql://localhost:5432/apteka"
$env:APTEKA_DB_USUARIO = "postgres"
$env:APTEKA_DB_CLAVE = "tu_clave_local"
$env:APTEKA_ADMIN_USUARIO = "admin"
$env:APTEKA_ADMIN_NOMBRE = "Administrador APTEKA"
$env:APTEKA_ADMIN_CLAVE = "una_clave_local_de_12_o_mas_caracteres"
```

Después inicia con:

```powershell
mvn spring-boot:run
```

La primera vez Maven descargará las dependencias. Cuando la consola indique que la aplicación arrancó, abre `http://localhost:8080`. El administrador inicial solo se crea si configuras las tres variables `APTEKA_ADMIN_*`; después puedes registrar los demás usuarios y roles desde el módulo de usuarios.
Los módulos están disponibles según el rol asignado: almacén gestiona productos e inventario, ventas gestiona clientes y pedidos, y gerencia consulta los reportes. El despacho de pedidos descuenta existencias de los lotes vigentes priorizando el vencimiento más próximo.
Para detenerla, presiona `Ctrl+C` en esa consola.
