# GestuEdu — Login + Estudiantes (Java, JSP, Servlets, MySQL, Tomcat)

Proyecto básico de una app web para un colegio. Incluye:

* **Registro y Login** (con contraseña hasheada).
* **Alta y listado de Estudiantes**.
* **Protección de rutas** con un filtro de autenticación.
* **Conexión a MySQL** vía JDBC.
* Despliegue en **Tomcat** como **WAR**.

Hecho con código simple (sin frameworks) para entender los conceptos.

---

## 1) ¿Qué tecnología se usa y por qué?

* **Java 17**: lenguaje del lado del servidor.
* **Jakarta Servlets + JSP**: tecnología clásica de Java web. Los **Servlets** manejan la lógica y las **JSP** dibujan las páginas.
* **MySQL**: base de datos donde guardamos usuarios y estudiantes.
* **Tomcat**: servidor web que ejecuta los servlets/JSP.
* **Maven**: herramienta para compilar y empacar la app en un **WAR** (el archivo que se despliega en Tomcat).

---

## 2) Estructura del proyecto (qué hay y para qué sirve)

```
gestu-edu-starter/
├── pom.xml                         -> Configuración Maven: dependencias y empaquetado WAR
├── schema.sql                      -> Script SQL para crear tablas
└── src/
    └── main/
        ├── java/
        │   └── com/colegio/
        │       ├── dao/
        │       │   ├── Config.java       -> Lee src/main/resources/config.properties
        │       │   ├── Db.java           -> Abre conexiones JDBC a MySQL
        │       │   ├── HashUtil.java     -> Convierte contraseña a hash (SHA-256)
        │       │   ├── UsuarioDao.java   -> Insertar / consultar usuarios
        │       │   └── EstudianteDao.java-> Insertar / listar estudiantes
        │       ├── filter/
        │       │   └── AuthFilter.java   -> Protege /app/* (requiere login)
        │       ├── model/
        │       │   ├── Usuario.java      -> Clase simple (POJO) para la tabla usuario
        │       │   └── Estudiante.java   -> Clase simple (POJO) para la tabla estudiante
        │       └── servlet/
        │           ├── AuthServlet.java        -> /login, /logout, /register
        │           └── EstudianteServlet.java  -> /app/estudiantes (+ /crear)
        ├── resources/
        │   └── config.properties   -> Datos de conexión a MySQL (URL, usuario, pass)
        └── webapp/
            ├── index.jsp           -> Inicio con links
            ├── login.jsp           -> Form de login
            ├── register.jsp        -> Form de registro
            └── WEB-INF/
                └── views/
                    ├── _header.jsp
                    ├── estudiantes.jsp      -> Lista (solo logueado)
                    └── estudiante_form.jsp  -> Alta (solo logueado)
```

### ¿Por qué hay “model”, “dao”, “servlet”, “jsp”?

* **Model**: clases que representan **datos** de la app (por ejemplo, un `Estudiante` con `id/nombre/apellido/grado`). Piensalo como “un registro de la tabla, pero en Java”.
* **DAO (Data Access Object)**: clases que saben **hablar con la base** (hacer `INSERT`, `SELECT`, etc.). Aíslan el código SQL del resto.
* **Servlet**: controlador que **recibe la petición** del navegador, llama a los DAO, y decide qué JSP mostrar o a dónde redirigir.
* **JSP**: vista. **Muestra** datos en HTML y tiene formularios para que el usuario cargue info.

---

## 3) Base de datos

Ejecutá este script (ajustá el nombre si querés):

```sql
CREATE DATABASE IF NOT EXISTS aplicacion_web_db CHARACTER SET utf8mb4;
USE aplicacion_web_db;

CREATE TABLE IF NOT EXISTS usuario (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) UNIQUE NOT NULL,
  password_hash VARCHAR(64) NOT NULL,
  creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS estudiante (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  apellido VARCHAR(100) NOT NULL,
  grado VARCHAR(50) NOT NULL
);
```

---

## 4) Configuración (sin tocar código)

Archivo: `src/main/resources/config.properties`
(Esto es lo más parecido a un `appsettings.json` de .NET o a un `.env`)

```properties
APP_DB_URL=jdbc:mysql://127.0.0.1:3306/aplicacion_web_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
APP_DB_USER=ricardo
APP_DB_PASS=SoBriN01
```

> Si cambiás el nombre de la base o credenciales, **solo** editás este archivo y recompilás.

---

## 5) ¿Cómo se conectan las piezas? (flujo de datos)

### a) Del formulario a la base (crear estudiante)

1. El usuario abre `GET /app/estudiantes/crear` → el **Servlet** muestra `estudiante_form.jsp`.
2. Completa el formulario y pulsa **Guardar** → el navegador manda un **POST** a `/app/estudiantes` con los campos `nombre`, `apellido`, `grado`.
3. `EstudianteServlet#doPost()`:

   * Lee parámetros:

     ```java
     String nombre = req.getParameter("nombre");
     ```
   * Crea un `Estudiante` (modelo) y lo llena con esos valores.
   * Llama a `EstudianteDao.crear(e)` para hacer el **INSERT** en MySQL.
   * Redirige a `/app/estudiantes` (lista actualizada).

### b) De la base a la pantalla (listar estudiantes)

1. El usuario abre `GET /app/estudiantes`.
2. `EstudianteServlet#doGet()` llama a `EstudianteDao.listar()` → hace un **SELECT** en MySQL.
3. Pone esa lista en `request.setAttribute("lista", lista)` y **despacha** a `estudiantes.jsp`.
4. La JSP recorre la lista y arma la tabla HTML.

### c) Registro y Login (con hash)

* **Registro (`/register`)**:

  1. El form manda `username` y `password` al **POST** `/register`.
  2. El **Servlet** valida y crea el **hash** con `HashUtil.sha256(password)`.
  3. Llama a `UsuarioDao.crear(username, hash)` → **INSERT** en `usuario`.
  4. Redirige a `/login`.

* **Login (`/login`)**:

  1. El form manda `username` y `password` al **POST** `/login`.
  2. El **Servlet** calcula el **hash** de lo que escribió el usuario.
  3. Llama a `UsuarioDao.login(username, hash)` → **SELECT** en `usuario`.
  4. Si coincide, guarda el objeto `Usuario` en la **sesión** (`session.setAttribute("user", u)`) y redirige a `/app/estudiantes`.

* **AuthFilter**:

  * Está aplicado a `/app/*`. Si no hay usuario en sesión, te manda a `/login`.
  * Es el **portero** del sistema.

---

## 6) Código clave explicado rápido

### 6.1 `Config.java` (leer config)

Lee `config.properties` del classpath:

```java
public class Config {
  private static final Properties props = new Properties();
  static {
    try (InputStream is = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
      if (is != null) props.load(is);
    } catch (IOException e) { e.printStackTrace(); }
  }
  public static String get(String key, String def) {
    return props.getProperty(key, def);
  }
}
```

### 6.2 `Db.java` (abrir conexión)

Usa `Config` para armar la `Connection`:

```java
public static Connection getConnection() throws SQLException {
  String url = Config.get("APP_DB_URL", "...por defecto...");
  String user = Config.get("APP_DB_USER", "root");
  String pass = Config.get("APP_DB_PASS", "");
  return DriverManager.getConnection(url, user, pass);
}
```

### 6.3 `HashUtil.java` (hash de contraseña)

Convierte el texto en un hash **irreversible**:

```java
public static String sha256(String input) {
  MessageDigest md = MessageDigest.getInstance("SHA-256");
  byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
  StringBuilder sb = new StringBuilder();
  for (byte b : hash) sb.append(String.format("%02x", b));
  return sb.toString();
}
```

### 6.4 `UsuarioDao.java` (registro/login)

* **crear**: `INSERT INTO usuario(username, password_hash) VALUES(?, ?)`
* **login**: `SELECT ... WHERE username=? AND password_hash=?`

### 6.5 `EstudianteDao.java` (crear/listar)

* **crear**: `INSERT INTO estudiante(nombre, apellido, grado) VALUES(?,?,?)`
* **listar**: `SELECT id, nombre, apellido, grado FROM estudiante ORDER BY id DESC`

### 6.6 `AuthFilter.java` (proteger /app/*)

Si no hay `user` en la sesión, redirige a `/login`:

```java
HttpSession session = req.getSession(false);
Usuario u = (session == null) ? null : (Usuario) session.getAttribute("user");
if (u == null) {
  resp.sendRedirect(req.getContextPath() + "/login.jsp?err=login");
  return;
}
chain.doFilter(request, response);
```

### 6.7 `EstudianteServlet.java` (flujo completo)

* `GET /app/estudiantes` → lista
* `GET /app/estudiantes/crear` → formulario
* `POST /app/estudiantes` → guarda y redirige

---

## 7) Cómo compilar y desplegar

1. **Compilar con Maven**

```bash
mvn clean package
```

Se genera: `target/gestu-edu-starter-1.0.0.war`

2. **Copiar el WAR a Tomcat**

```
C:\Program Files\Apache Software Foundation\Tomcat 11.0\webapps\
```

3. **Iniciar Tomcat**

```
...Tomcat 11.0\bin\startup.bat
```

4. **Abrir la app**

```
http://localhost:8080/gestu-edu-starter-1.0.0/
```

> Si el **puerto 8080** está ocupado, cambiá el puerto en `conf/server.xml` (ej. 8085).

---

## 8) Rutas para probar

* **Inicio**: `/`
* **Registro**: `/register`
* **Login**: `/login`
* **Salir**: `/logout`
* **Estudiantes (protegido)**: `/app/estudiantes`
* **Nuevo estudiante**: `/app/estudiantes/crear`
* **Test DB**: `/db-test` (muestra si la conexión a MySQL funciona)

---

## 9) Errores comunes y soluciones

* **No suitable driver found**
  Falta el JAR del driver MySQL en el WAR. En `pom.xml` debe estar:

  ```xml
  <dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.0.0</version>
  </dependency>
  ```

  Recompilá y verificá que en el WAR aparezca `WEB-INF/lib/mysql-connector-j-*.jar`.

* **Access denied (MySQL)**
  Revisá credenciales y permisos del usuario en MySQL. Si usás Docker, asegurate de tener `'usuario'@'%'` con GRANT sobre tu base.

* **BindException: Address already in use**
  El puerto de Tomcat está ocupado. Cerrá el proceso o cambiá el puerto en `server.xml`.

* **“error del servidor” al registrar**
  Suele faltar la tabla `usuario` o falló la conexión. Importá `schema.sql` y probá `/db-test`.

---

## 10) ¿Cómo se conectan “modelo” y “base de datos”?

* Un **Modelo** (por ejemplo `Estudiante`) es una **clase Java** con campos y getters/setters que reflejan las columnas de la tabla `estudiante`.
* El **DAO** traduce entre el modelo y la tabla:

  * Cuando guardás: el DAO arma un `INSERT` con los valores del modelo.
  * Cuando leés: el DAO ejecuta un `SELECT`, recorre el `ResultSet`, crea objetos `Estudiante` y completa los campos con los valores de cada fila.
* El **Servlet** no conoce SQL: le pide al DAO “guardá esto” o “dame la lista”.
* La **JSP** no conoce SQL: recibe objetos (lista de `Estudiante`) y los muestra en HTML.

**Separar responsabilidades** (Modelo / DAO / Servlet / JSP) hace el código más claro y mantenible.

---

## 11) ¿Cómo un formulario “manda y obtiene” datos?

* **Manda**: en la JSP tenés un `<form method="post" action="/app/estudiantes">` con inputs `name="nombre"`, etc. Al enviar, el navegador arma el cuerpo del POST con esos pares `name=value`.
* En el **Servlet**, leés con `request.getParameter("nombre")`.
* **Obtiene**: para mostrar en una JSP, el Servlet guarda los datos en `request.setAttribute("lista", lista)` y llama a `request.getRequestDispatcher("/WEB-INF/views/estudiantes.jsp").forward(...)`.
  La JSP accede a `lista` y la dibuja.

---

## 12) Mejoras posibles (para practicar)

* Editar y eliminar estudiante (completar el CRUD).
* Validaciones más estrictas en formularios.
* Roles (docente/padre) con permisos distintos.
* Paginación o búsqueda por nombre.
* Usar BCrypt para contraseñas (más seguro que SHA-256 “solo”).

---

## 13) Resumen para explicar en clase

1. **Formulario** → manda datos al **Servlet** por POST.
2. **Servlet** → crea un **Modelo** y llama al **DAO** para guardar o pedir datos.
3. **DAO** → hace **SQL** con JDBC y vuelve con modelos (o nada si era un insert).
4. **Servlet** → pone datos en `request` y muestra una **JSP** con la info.
5. **AuthFilter** → protege `/app/*` y exige estar logueado.
6. **HashUtil** → guarda la contraseña como **hash**, no en texto plano.
7. **Config** → centraliza credenciales de la DB en `config.properties`.

