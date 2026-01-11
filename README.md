# Gramola de David Aragón Rodríguez para la asignatura de Tecnologías y Sistemas Web

Desarrolllada por completo en un repositorio privado y aquí se ha subido el resultado final.

## ⚙️ Configuración e Instalación

Este proyecto utiliza **Spring Boot** (Backend) y **Angular** (Frontend). Para ejecutarlo en tu entorno local, es necesario configurar las credenciales de base de datos, servicios externos y crear una tabla de configuración manual.

### 1. Configuración del Backend (Spring Boot)

Antes de iniciar el servidor, abre el archivo `src/main/resources/application.properties` y realiza los siguientes cambios:

#### A. Credenciales de Base de Datos MySQL

Busca las líneas de conexión y sustituye los valores por los de tu instalación local de MySQL:

```properties
spring.datasource.username=PON_TU_USUARIO_MYSQL  (ej: root)
spring.datasource.password=PON_TU_CONTRASEÑA_MYSQL (ej: root)
```

#### B. Configuración de Mailtrap (Envío de correos)

Este proyecto utiliza Mailtrap para simular el envío de emails en desarrollo. Debes crear una cuenta en [Mailtrap](https://mailtrap.io/) y poner tus credenciales aquí:

```properties
spring.mail.username=PON_TU_API_KEY_MAILTRAP
spring.mail.password=PON_TU_SECRET_KEY_MAILTRAP
```

#### C. Primera Ejecución (Creación de tablas)

La primera vez que ejecutes el proyecto, necesitas que Hibernate cree el esquema de la base de datos automáticamente.

1. Busca la línea `spring.jpa.hibernate.ddl-auto` en `src/main/resources/application.properties`.
2. Cámbiala a `create`:

```properties
spring.jpa.hibernate.ddl-auto = create
```

3. Ejecuta la aplicación una vez.
4. Detén la aplicación y **cámbialo de nuevo a `update`** para no borrar los datos en futuros arranques:

```properties
spring.jpa.hibernate.ddl-auto = update
```

---

### 2. Configuración de la Tabla Maestra (`config`)

Por seguridad y arquitectura, las claves de las APIs externas (Stripe, Spotify) y ciertas URLs no están hardcodeadas en el código, sino que se leen de una tabla llamada `config` en la base de datos.

**Esta tabla NO se inicializa automáticamente.** Debes ejecutar el siguiente script SQL en tu base de datos `gramola` manualmente (usando, por ejemplo, MySQL Workbench) para insertar los datos necesarios.

> **Nota:** Necesitarás obtener tus propias claves de desarrollador en [Stripe Dashboard](https://dashboard.stripe.com/) y [Spotify for Developers](https://developer.spotify.com/).

```sql
-- 1. Crear la tabla (si hibernate no la ha creado ya)
CREATE TABLE IF NOT EXISTS `config` (
  `id` int NOT NULL AUTO_INCREMENT,
  `clave` varchar(255) DEFAULT NULL,
  `valor_int` int DEFAULT NULL,
  `valor_string` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
);

-- 2. Insertar los datos de configuración
-- IMPORTANTE: Sustituye los valores 'PON_TU_...' por tus claves reales.

INSERT INTO `config` (`clave`, `valor_int`, `valor_string`) VALUES
('subscription_price', 1000, NULL),
('stripe_public_key', NULL, 'PON_TU_CLAVE_PUBLICA_DE_STRIPE_AQUI'),
('stripe_secret_key', NULL, 'PON_TU_CLAVE_SECRETA_DE_STRIPE_AQUI'),
('url_frontend', NULL, 'http://127.0.0.1:4200'),
('url_backend', NULL, 'http://127.0.0.1:8080'),
('spotify_redirect_uri', NULL, 'http://127.0.0.1:4200/callback'),
('spotify_token_url', NULL, 'https://accounts.spotify.com/api/token');
```

Una vez ejecutado este script, tu aplicación podrá conectarse a los servicios de terceros correctamente.
