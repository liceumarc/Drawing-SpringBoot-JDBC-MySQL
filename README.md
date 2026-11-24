# Drawings

Drawings es una aplicación web para crear, editar y compartir dibujos en un lienzo mediante el navegador.

## Funcionalidades

- Registro e inicio de sesión de usuarios.
- Creación de dibujos con círculos, cuadrados, triángulos, estrellas y trazos a mano alzada.
- Edición de objetos, colores, tamaño, posición y rotación.
- Deshacer, rehacer y guardar borradores localmente.
- Visualización de los dibujos propios y de la galería.
- Copia, actualización y eliminación de dibujos propios.
- Acceso a los dibujos ajenos en modo solo lectura.

## Tecnologías

- Java 25
- Spring Boot
- Spring MVC
- Thymeleaf
- Tailwind CSS
- JavaScript y Canvas API
- Maven

## Persistencia

La primera vez iniciado el compose crear la tabla demodb e importar el schema.sql

### Archivo compose.yml

services:
  mysql:
    image: mysql
    ports:
      - "3306:3306"
    volumes:
      - ./mysqlData:/var/lib/mysql
    environment:
      MYSQL_ROOT_PASSWORD: root

  phpmyadmin:
    image: phpmyadmin/phpmyadmin
    environment:
      - PMA_HOST=mysql
      - UPLOAD_LIMIT=300M
    # restart: always
    ports:
      - 8083:80


### Archivo schema.sql

CREATE DATABASE IF NOT EXISTS demodb;
USE demodb;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    password VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS drawings (
    id BIGINT NOT NULL PRIMARY KEY,
    name VARCHAR(100),
    owner_id BIGINT NOT NULL,
    width INT NOT NULL,
    height INT NOT NULL,
    object_count INT NOT NULL,
    json JSON NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_drawing_users
        FOREIGN KEY (owner_id) REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS gallery (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drawing_id BIGINT NOT NULL UNIQUE,

    CONSTRAINT fk_galley_drawings
        FOREIGN KEY (drawing_id) REFERENCES drawings(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);
