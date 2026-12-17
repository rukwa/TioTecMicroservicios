# TíoTec Preventivo · Microservicios

Backend de la app [TíoTec Preventivo](https://github.com/rukwa/TioTecPreventivo) (DSY1105, Evaluación Final Transversal).
Tres microservicios Spring Boot independientes, cada uno con su propia base de datos MySQL.

| Microservicio | Responsable | Puerto | Base de datos | Qué maneja |
|---|---|---|---|---|
| `ms-contenidos` | Jorge Zárate | 8081 | `tiotec_contenidos` | Consejos educativos de la sección "Aprende" |
| `ms-solicitudes` | Matías Echeverría | 8082 | `tiotec_solicitudes` | Solicitudes de asistencia técnica y su estado |
| `ms-usuarios` | Matías Echeverría | 8083 | `tiotec_usuarios` | Registro, inicio de sesión, recuperación de contraseña, perfil y roles |

## Tecnologías

Java 17 · Spring Boot 3.5 · Spring Web · Spring Data JPA · Bean Validation · Spring Security Crypto (BCrypt) · MySQL · JUnit 5 + Mockito

## Estructura de cada microservicio

```
cl.duoc.tiotec.<contenidos|solicitudes|usuarios>
├── model        Entidad JPA (= tabla) con sus validaciones
├── repository   Interfaz JpaRepository (consultas)
├── service      Lógica de negocio
├── controller   Endpoints REST (@RestController)
├── dto          Cuerpos de entrada y salida (solo en ms-usuarios)
├── exception    Errores en JSON (404, 400 y en ms-usuarios también 401, 403, 409)
└── config       Datos iniciales de ejemplo
```

Flujo de una petición: **Controller** (recibe JSON y valida con `@Valid`) → **Service** (reglas) → **Repository** (JPA) → **MySQL**.

## Endpoints

### ms-contenidos · http://localhost:8081

| Método | Endpoint | Respuesta |
|---|---|---|
| GET | `/api/contenidos` | 200 · lista (opcional `?area=RESPALDOS`) |
| GET | `/api/contenidos/{id}` | 200 · un contenido, o 404 |
| POST | `/api/contenidos` | 201 · contenido creado, o 400 si falla una validación |
| PUT | `/api/contenidos/{id}` | 200 · contenido actualizado, 400 o 404 |
| DELETE | `/api/contenidos/{id}` | 204 · sin cuerpo, o 404 |

Ejemplo de cuerpo:

```json
{ "area": "RESPALDOS", "titulo": "Copia automática", "detalle": "Activa la copia automática en la nube." }
```

`area` acepta: `RESPALDOS`, `ACTUALIZACIONES`, `AUTENTICACION`, `RECUPERACION`.

### ms-solicitudes · http://localhost:8082

| Método | Endpoint | Respuesta |
|---|---|---|
| GET | `/api/solicitudes` | 200 · lista, la más nueva primero (opcional `?estado=ENVIADA`) |
| GET | `/api/solicitudes/{id}` | 200 · una solicitud, o 404 |
| POST | `/api/solicitudes` | 201 · creada siempre en estado `ENVIADA` |
| PUT | `/api/solicitudes/{id}` | 200 · datos y estado actualizados |
| DELETE | `/api/solicitudes/{id}` | 204 · sin cuerpo, o 404 |

Ejemplo de cuerpo:

```json
{ "categoria": "Respaldos", "dispositivo": "Tablet", "descripcion": "Mi tablet no respalda las fotos hace un mes.", "estado": "EN_REVISION" }
```

`estado` acepta: `ENVIADA`, `EN_REVISION`, `RESUELTA`. La descripción debe tener entre 20 y 500 caracteres.

### ms-usuarios · http://localhost:8083

| Método | Endpoint | Respuesta |
|---|---|---|
| POST | `/api/usuarios/registro` | 201 · cuenta nueva con rol `USUARIO`, 409 si el correo ya existe |
| POST | `/api/usuarios/login` | 200 · usuario con su rol, 401 si el correo o la contraseña no coinciden |
| POST | `/api/usuarios/recuperar` | 200 · código de 6 números que vence en 10 minutos, 404 si no hay cuenta |
| POST | `/api/usuarios/restablecer` | 204 · contraseña cambiada, 400 si el código es incorrecto o venció |
| GET | `/api/usuarios/{id}` | 200 · un usuario, o 404 |
| PUT | `/api/usuarios/{id}` | 200 · perfil modificado (nombre y nivel) |
| GET | `/api/usuarios` | 200 · lista · **solo ADMIN** |
| PUT | `/api/usuarios/{id}/rol` | 200 · rol cambiado · **solo ADMIN** |
| DELETE | `/api/usuarios/{id}` | 204 · usuario eliminado · **solo ADMIN** |

Los endpoints de ADMIN exigen el encabezado `X-Usuario-Id` con el id de quien pide; el servicio revisa en la base que sea `ADMIN` y si no responde 403.
Las contraseñas se guardan cifradas con BCrypt y la respuesta nunca incluye la contraseña ni el código.

Roles: `USUARIO` (se evalúa y pide asistencia), `TECNICO` (atiende solicitudes), `EDITOR` (administra Aprende), `ADMIN` (todo + usuarios).

Usuarios de prueba que se crean solos la primera vez:

| Correo | Contraseña | Rol |
|---|---|---|
| usuario@tiotec.cl | Usuario123 | USUARIO |
| tecnico@tiotec.cl | Tecnico123 | TECNICO |
| editor@tiotec.cl | Editor123 | EDITOR |
| admin@tiotec.cl | Admin123 | ADMIN |

Ejemplo de registro:

```json
{ "nombre": "Pedro Pérez", "correo": "pedro@correo.cl", "clave": "Clave1234", "nivelExperiencia": "Básico" }
```

La recuperación de contraseña es una simulación académica: el código vuelve en la respuesta en vez de enviarse por correo.

## Cómo ejecutar

1. Iniciar MySQL en Laragon o XAMPP (usuario `root`, sin clave). Las bases se crean solas.
2. Abrir la carpeta `ms-contenidos` en IntelliJ IDEA o Spring Tool Suite como proyecto Maven y ejecutar `MsContenidosApplication`.
3. Repetir con `ms-solicitudes` (`MsSolicitudesApplication`) y `ms-usuarios` (`MsUsuariosApplication`).
4. Probar en el navegador: http://localhost:8081/api/contenidos, http://localhost:8082/api/solicitudes y http://localhost:8083/api/usuarios/1.

Si su MySQL tiene clave, cámbienla en `src/main/resources/application.properties` (`spring.datasource.password`).

## Pruebas

`ContenidoServiceTest`, `SolicitudServiceTest` y `UsuarioServiceTest` prueban la lógica del servicio con el repositorio simulado (Mockito), sin necesidad de MySQL.
Se ejecutan con clic derecho en `src/test/java` → **Run Tests**.
