-- JobTrack. Juan Antonio Moreno Hevilla y Óscar Ramírez Toro.
-- Ejecutar sobre la misma base MySQL que el esquema de la v2.
CREATE TABLE IF NOT EXISTS CONTACTO (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_empresa INT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    telefono VARCHAR(40),
    puesto VARCHAR(150),
    fechaContacto DATE NOT NULL,
    notas TEXT,
    CONSTRAINT fk_contacto_empresa FOREIGN KEY (id_empresa) REFERENCES EMPRESA(id)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS NOTA (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_oferta INT NOT NULL,
    contenido TEXT NOT NULL,
    fecha_creacion DATETIME(6) NOT NULL,
    CONSTRAINT fk_nota_oferta FOREIGN KEY (id_oferta) REFERENCES OFERTA(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS MIGRACION_JOBTRACK (
    id VARCHAR(40) PRIMARY KEY
) ENGINE=InnoDB;

-- Copiar las notas una sola vez. La v2 registraba la fecha de la oferta como única referencia.
START TRANSACTION;
INSERT IGNORE INTO MIGRACION_JOBTRACK (id) VALUES ('v3-notas-de-oferta');
SET @copiar_notas_v2 = ROW_COUNT();
INSERT INTO NOTA (id_oferta, contenido, fecha_creacion)
SELECT id, notas, CAST(fechaPostulacion AS DATETIME)
FROM OFERTA
WHERE @copiar_notas_v2 = 1 AND notas IS NOT NULL AND TRIM(notas) <> '';
COMMIT;
