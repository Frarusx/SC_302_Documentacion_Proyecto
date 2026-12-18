# TallerArte - Plataforma web para reservar talleres y actividades creativas

Sistema web transaccional en **Java 21 + Spring Boot 4.1 (MVC)** para reservar y administrar talleres de arte (cerámica, fotografía, etc.). Los clientes reservan, cancelan, califican y descargan su comprobante en PDF; los instructores administran sus talleres y sesiones; y los administradores gestionan categorías, sedes y reservas. Cuenta con acceso por roles e interfaz en español e inglés.

**Curso:** SC-403 Desarrollo de Aplicaciones Web y Patrones · Universidad Fidélitas · **Grupo #4**
**Equipo:** Pablo González Garita, Audry María Porras Ulloa y Daniel Jiménez Morales

## Tecnologías
- Java 21 y Maven
- Spring Boot 4.1.1 (Spring MVC, Spring Data JPA/Hibernate, Bean Validation)
- Spring Security con contraseñas cifradas (BCrypt)
- Thymeleaf, Bootstrap 5 y Font Awesome (por WebJars)
- MySQL y Lombok
- **Librería investigada:** OpenPDF, para generar los comprobantes en PDF
- Prototipo en Figma, Git y GitHub

## Requisitos
- JDK 21
- Maven 3.9+ (o Apache NetBeans, que ya lo incluye)
- MySQL en ejecución y MySQL Workbench para correr el script
- Internet la primera vez, para descargar las dependencias

## Instalación y configuración
1. Clonar el repositorio y entrar a la carpeta:
   ```bash
   git clone <url-del-repositorio>
   ```
2. Abrir MySQL Workbench con un usuario administrador (por ejemplo `root`) y ejecutar el script `src/main/resources/crea_tallerarte.sql`. Este script:
   - crea la base `tallerarte` y el usuario de MySQL `usuario_tallerarte`;
   - crea las 9 tablas;
   - carga los 3 roles, los usuarios de prueba y datos de ejemplo.

   **Cuidado:** el script borra la base `tallerarte` si ya existe.
3. Revisar `src/main/resources/application.properties`. Estos son los valores que usa el proyecto:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/tallerarte?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
   spring.datasource.username=usuario_tallerarte
   spring.datasource.password=CambiarEstaClave
   ```
   La contraseña es la que define el script. Si la cambian, deben cambiarla en **ambos** lugares. No subir claves reales al repositorio.
4. Las tablas las crea el script SQL, no Hibernate.

## Ejecución
```bash
mvn clean install
mvn spring-boot:run
```
(o **Clean and Build** y **Run** en NetBeans). Luego abrir http://localhost:8080

## Usuarios de prueba
| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@tallerarte.cr | Admin2026 |
| Instructor | instructor@tallerarte.cr | Instructor2026 |
| Cliente | cliente@tallerarte.cr | Cliente2026 |

Son solo cuentas de ejemplo; en la base las contraseñas están guardadas con BCrypt.

## Datos de ejemplo y flujo de prueba
El script carga 2 sedes, 2 categorías (Cerámica y Fotografía), 2 talleres, 2 sesiones y 3 materiales. Las fechas de los talleres se calculan a partir del momento en que se ejecuta el script (7 y 10 días después). El taller *Fotografía con celular* tiene **1 solo cupo**, para probar el caso "Agotada".

Flujo sugerido:
1. Con el **cliente**, reservar un taller y descargar el comprobante PDF (probar también con `?lang=en`).
2. Con otro cliente (registrado desde `/registro`), intentar reservar el taller sin cupos.
3. Cancelar la reserva y verificar que el cupo regresa.
4. Con el **administrador**, en *Gestión de reservas*, marcar una reserva como asistida.
5. Con el **cliente**, calificar el taller en *Mis reservas* y ver la reseña en el detalle del taller.
6. Con el **instructor**, editar un taller y agregar o eliminar una sesión; luego verla en el detalle del taller.

## Descripción de módulos
- **Autenticación y roles:** registro, inicio y cierre de sesión, redirección según el rol y menú por rol. Los usuarios inactivos no pueden iniciar sesión.
- **Catálogo de talleres:** listado de talleres activos con filtro por categoría y detalle con descripción, precio, instructor, cupos, sesiones programadas, materiales y reseñas.
- **Reservas (módulo transaccional):** reservar un cupo, resumen de la reserva, *Mis reservas* por pestañas (Próximas, Asistidas y Canceladas) y cancelación con confirmación. El cupo se descuenta y se devuelve con bloqueo de fila en la base de datos para evitar la sobreventa, y no se permiten reservas duplicadas ni de talleres ya pasados.
- **Reseñas:** el cliente califica con 1 a 5 estrellas y un comentario las reservas asistidas, una sola vez; el detalle del taller muestra el promedio.
- **Comprobante PDF:** se genera con OpenPDF, en el idioma activo, y solo lo puede descargar el dueño de la reserva.
- **Gestión de talleres (Instructor y Administrador):** crear, editar y eliminar talleres, programar sus sesiones (fecha, horario, sede y cupos) y administrar los materiales de cada uno. No se puede eliminar un taller que ya tiene reservas.
- **Administración:** panel con totales, gestión de categorías y sedes, y gestión de reservas con filtros (estado, taller y texto), con opción de cancelar o marcar como asistida.
- **Internacionalización:** textos y mensajes en `messages.properties` (español, por defecto) y `messages_en.properties` (inglés), con selector ES/EN en el encabezado (`?lang=es` o `?lang=en`) y el idioma guardado en la sesión.

## Roles y acceso
| Rol | Qué puede hacer |
|---|---|
| Visitante | Ver el catálogo y el detalle de los talleres, registrarse e iniciar sesión |
| Cliente | Reservar, cancelar, ver sus reservas, calificar y descargar comprobantes |
| Instructor | Panel y gestión de sus propios talleres, sesiones y materiales |
| Administrador | Panel, categorías, sedes, reservas y talleres |

Si un usuario abre una ruta que no le corresponde, el sistema le niega el acceso (error 403).

## Base de datos
9 tablas: `rol`, `usuario`, `categoria`, `sede`, `taller`, `reserva`, `sesion`, `resena` y `material_taller`.

## Estado de las historias de usuario
| HU | Título | Estado | Nota |
|---|---|---|---|
| HU-01 | Registro de cuenta | ✅ | Validaciones por campo, contraseña cifrada, rol Cliente por defecto |
| HU-02 | Inicio de sesión | ✅ | Redirección y menú según el rol |
| HU-03 | Catálogo de talleres | 🟡 | Con filtro por categoría; falta la imagen del taller |
| HU-04 | Detalle del taller | 🟡 | Muestra "Agotada", reseñas, materiales y las sesiones programadas; la reserva se hace sobre el taller, no sobre la sesión |
| HU-05 | Reservar un cupo | ✅ | Descuenta el cupo y evita duplicados; la reserva es sobre el taller |
| HU-06 | Panel del instructor | 🟡 | Totales y próximos talleres; sin calificación promedio ni lista de inscritos |
| HU-07 | Registro de asistencia | 🟡 | La marca el administrador en *Gestión de reservas*; el instructor aún no |
| HU-08 | Panel del administrador | 🟡 | Totales por estado; sin ingresos ni gráficos |
| HU-09 | CRUD de talleres | 🟡 | Falta imagen, nivel y duración |
| HU-10 | Sesiones | 🟡 | El instructor y el administrador agregan y eliminan sesiones (fecha, horario, sede y cupos) al editar un taller; falta editar sesiones y reservar por sesión |
| HU-11 | Instructores y usuarios | ⏳ | |
| HU-12 | Mis reservas | ✅ | Pestañas Próximas, Asistidas y Canceladas |
| HU-13 | Cancelación de reservas | ✅ | Con confirmación; devuelve el cupo |
| HU-14 | Calificación de talleres | ✅ | Solo reservas asistidas |
| HU-15 | Reportes | ⏳ | |
| HU-16 | Selector de idioma | ✅ | ES/EN en el encabezado |
| HU-17 | Textos desde archivos de propiedades | ✅ | |
| HU-18 | Comprobante PDF | ✅ | OpenPDF, en el idioma activo |
| HU-19 | Formato regional | 🟡 | Aplicado en *Mis reservas* y en el PDF; otras vistas tienen formato fijo |
| HU-21 | Gestión de reservas (Administrador) | ✅ | Filtros, marcar asistida y cancelar |

✅ = cumple los criterios de aceptación · 🟡 = implementada parcialmente o con diferencias respecto al Avance 1 · ⏳ = pendiente

Además se implementaron, fuera de las historias originales, la gestión de **sedes** y de **materiales por taller**.

## Pendiente
- **Sesiones (HU-10):** ya se pueden programar y se muestran en el detalle del taller, pero la reserva y el descuento de cupos siguen haciéndose sobre el taller, no sobre la sesión. Tampoco se pueden editar sesiones, solo agregarlas y eliminarlas.
- Gestión de usuarios e instructores (HU-11) y reportes de ingresos y ocupación (HU-15).
- Asistencia desde el rol Instructor, ingresos en el panel del administrador e imagen, nivel y duración del taller.
- Pruebas automatizadas (por ahora las pruebas fueron manuales).

## Estructura del proyecto
```
src/main/java/com/tallerarte
├── TallerArteApplication.java   # Clase principal
├── ConfiguracionWeb.java        # Idioma (es/en) y archivos de mensajes
├── ConfiguracionSeguridad.java  # Rutas públicas, roles, login y cifrado
├── controller                   # Controladores MVC
├── service                      # Lógica de negocio (@Transactional) y generación del PDF
├── repository                   # Spring Data JPA
└── domain                       # Entidades
src/main/resources
├── templates                    # Vistas Thymeleaf, una carpeta por módulo (general contiene la plantilla)
├── static                       # CSS
├── messages*.properties         # Textos en español e inglés
└── crea_tallerarte.sql          # Script de la base de datos
```

## Flujo de trabajo en GitHub
- `main`: versión estable. Ramas `feature/...` por funcionalidad y `fix/...` por correcciones.
- Commits descriptivos; los cambios llegan a `main` por pull request.
- **Nota:** durante el desarrollo hubo problemas de permisos en el repositorio y no todos los integrantes pudieron subir sus cambios. Por eso Pablo integró y subió el código de los tres módulos.

## Equipo (Grupo #4)
| Integrante | Módulo |
|---|---|
| Pablo González Garita | Proyecto base, base de datos, registro, login, roles, plantilla e idioma, sesiones e integración |
| Audry María Porras Ulloa | Talleres y categorías: catálogo, detalle y vista del instructor |
| Daniel Jiménez Morales | Reservas: reservar, cancelar, mis reservas y gestión del administrador |

## Enlaces
- Prototipo (Figma): https://www.figma.com/design/h4Rw1uzr0D6ZoluUIm57gY/Prototipo-DAW?node-id=0-1&t=2690ukzbfQ77zu0I-1
