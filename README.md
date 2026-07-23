# ZooloCotas

Proyecto web de gestión veterinaria desarrollado con Spring Boot 3.5.6 y Java 17.

## Descripción

Aplicación de clínica veterinaria que incluye:
- Registro e inicio de sesión de usuarios
- Gestión de clientes, mascotas y citas
- Paneles diferenciados por rol: ADMIN, MEDICO, CLIENTE
- Creación automática de usuarios `MEDICO` cuando se añade un médico con email
- Generación de PDF para reportes de citas

## Estructura general

- `demo/` - módulo Spring Boot principal
- `demo/src/main/java/com/example/demo/` - código fuente Java
- `demo/src/main/resources/` - plantillas Thymeleaf, configuración y recursos estáticos
- `demo/src/test/java/` - pruebas unitarias básicas

## Tecnologías

- Java 17
- Spring Boot 3.5.6
- Spring MVC + Thymeleaf
- Spring Data JPA
- Spring Security
- MySQL
- OpenPDF

## Configuración de la base de datos

Los valores actuales en `demo/src/main/resources/application.properties` son:

```properties
spring.datasource.url=jdbc:mysql://localhost:3307/sistema_veterinario?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.thymeleaf.cache=false
server.port=8080
```

> Nota: el código no contiene un script de datos precargados ni un `CommandLineRunner` para crear usuarios iniciales.

## Inicio de la aplicación

1. Abrir una terminal en el directorio `demo/`
2. Ejecutar:
   - Windows: `mvnw spring-boot:run`
   - Linux/macOS: `./mvnw spring-boot:run`
3. Abrir en el navegador: `http://localhost:8080`

## Rutas importantes

- `/login` - acceso al sistema
- `/register` - registro de nuevos clientes
- `/admin/dashboard` - panel administrativo
- `/medico/dashboard` - panel del médico
- `/client/dashboard` - panel del cliente

## Roles y cuentas detectadas

### Roles definidos

- `ADMIN`
- `MEDICO`
- `CLIENTE`

### Cuentas precargadas o automáticas

- Los usuarios `CLIENTE` se crean mediante `/register`.
- Cuando se guarda un `Medico` desde el panel admin y se proporciona un email, el sistema crea automáticamente un usuario `MEDICO` con:
  - `username` = email del médico
  - contraseña por defecto: `123456`
  - rol: `MEDICO`

### Registro de clientes

- El registro manual en `/register` crea usuarios con rol `CLIENTE`.
- La contraseña ingresada se almacena en la base de datos en forma cifrada con BCrypt.

## Requerimientos

- Java 17 instalado
- MySQL disponible en el puerto `3307` o ajustar la URL en `application.properties`
- Maven wrapper incluido (`mvnw` / `mvnw.cmd`)

## Cómo crear un admin manualmente

Si quieres iniciar sesión como administrador, crea una fila en la tabla `usuarios` con `rol = ADMIN` y una contraseña hash de BCrypt.

Puedes usar una herramienta como `bcrypt-generator.com` para generar el hash de una contraseña segura.

---
