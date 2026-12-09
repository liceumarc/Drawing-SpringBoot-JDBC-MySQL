# Drawings

Drawings es una aplicación web para crear, editar y compartir dibujos en un lienzo mediante el navegador.

## Funcionalidades

- Registro e inicio de sesión de usuarios.
- Creación de dibujos con círculos, cuadrados, triángulos, estrellas y trazos a mano alzada.
- Edición de objetos, colores, tamaño, posición y rotación.
- Deshacer, rehacer y guardar borradores localmente.
- Visualización de los dibujos propios y de la galería.
- Copia, actualización y eliminación de dibujos propios.
- Papelera de dibujos borrados y eliminación definitiva con su historial.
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
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS drawings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    owner_id BIGINT NOT NULL,
    width INT NOT NULL,
    height INT NOT NULL,
    object_count INT NOT NULL,
    version_actual INT DEFAULT 1,
    json JSON NOT NULL,
    public BOOLEAN DEFAULT FALSE,
    bin BOOLEAN DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_drawing_user
        FOREIGN KEY (owner_id) REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS drawings_versions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drawing_id BIGINT NOT NULL,
    json JSON NOT NULL,
    version INT NOT NULL,
    created_at DATETIME NOT NULL,

    CONSTRAINT fk_drawing_id_drawing
        FOREIGN KEY (drawing_id) REFERENCES drawings(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
    
);

CREATE TABLE IF NOT EXISTS images_shared (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drawing_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    permission ENUM('read','write') DEFAULT 'read',

    CONSTRAINT fk_gallery_drawing
        FOREIGN KEY (drawing_id) REFERENCES drawings(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_gallery_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

- Les imatges es guarden al servidor automàticament cada vegada que s’afegeix o
  s’elimina un objecte (o bé cada cert temps, per exemple, cada minut).

- Cada vegada que es guarda una imatge, s’emmagatzema també la versió anterior,
  de manera que tindrem un historial dels canvis que hem fet. Aquestes versions s’han
  de poder consultar quan es veu o s’edita la imatge. Cada imatge té sempre una
  versió “actual”, que és la darrera de totes.

- L’usuari ha de poder recuperar qualsevol versió anterior de la imatge. Cada versió
  tindrà una marca de temps (timestamp) associada.

- Quan s’esborra una imatge, també s’esborren totes les seves versions anteriors.

- Quan l’usuari esborra una imatge, aquesta no s’eliminar de la base de dades, sinó
  que va a la paperera de l’usuari. L’usuari pot decidir eliminar definitivament la imatge
  si l’esborra també de la paperera.

- La informació en el servidor s’emmagatzemarà a una base de dades mysql. Així,
  cada vegada que s’inicii l’aplicació al servidor no perdem les dades.

- Les imatges es podran compartir en mode “lectura” i “escriptura”. És a dir, un usuari
  només podrà veure les imatges que siguin “públiques” (compartides a tothom) o
  s’hagin compartit directament amb ell.

- Hi haurà un sistema de permisos (lectura/escriptura) sobre cada imatge compartida.
  Els usuaris que tinguin permís d’escriptura podran modificar la imatge, però només
  el propietari la podrà esborrar.

- Només podran compartir les imatges els “propietaris” de les imatges. És a dir, un
  usuari no podrà compartir amb altres usuaris una imatge que no sigui seva.

- Un usuari ha de poder fer còpies de les imatges (no s’inclou l’historial) d’una imatge
  qualsevol (sigui seva o compartida).

- Per defecte, una imatge creada per un usuari és privada (és a dir, només visible i
  editable pel propi usuari).