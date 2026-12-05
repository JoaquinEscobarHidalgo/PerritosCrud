-- Se ejecuta solo la primera vez que se crea el contenedor (volumen vacío).

CREATE TABLE IF NOT EXISTS perritos (
    id            INTEGER      PRIMARY KEY CHECK (id > 0),
    nombre        VARCHAR(60)  NOT NULL,
    raza          VARCHAR(60)  NOT NULL,
    genero        VARCHAR(10)  NOT NULL CHECK (genero IN ('MACHO', 'HEMBRA')),
    edad          INTEGER      NOT NULL CHECK (edad BETWEEN 0 AND 30),
    tamano        VARCHAR(10)  NOT NULL CHECK (tamano IN ('PEQUENO', 'MEDIANO', 'GRANDE')),
    adoptado      BOOLEAN      NOT NULL DEFAULT FALSE,
    fecha_ingreso TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Datos de ejemplo
INSERT INTO perritos (id, nombre, raza, genero, edad, tamano, adoptado) VALUES
    (1, 'Firulais', 'Mestizo',          'MACHO',  3, 'MEDIANO', FALSE),
    (2, 'Luna',     'Labrador',         'HEMBRA', 2, 'GRANDE',  FALSE),
    (3, 'Toby',     'Poodle',           'MACHO',  5, 'PEQUENO', TRUE),
    (4, 'Canela',   'Quiltro',          'HEMBRA', 1, 'PEQUENO', FALSE),
    (5, 'Rocky',    'Pastor Alemán',    'MACHO',  4, 'GRANDE',  TRUE)
ON CONFLICT (id) DO NOTHING;
