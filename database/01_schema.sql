-- =============================================================
-- TexAssist - Esquema de base de datos (MySQL 9.3)  v1.0
-- Idempotente: se ejecuta en cada arranque sin perder datos.
-- =============================================================

CREATE TABLE IF NOT EXISTS areas (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo  VARCHAR(5)  NOT NULL UNIQUE,
    nombre  VARCHAR(40) NOT NULL,
    orden   INT         NOT NULL UNIQUE          -- secuencia productiva
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS usuarios (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    username          VARCHAR(40)  NOT NULL UNIQUE,
    password_hash     VARCHAR(100) NOT NULL,     -- BCrypt
    nombre_completo   VARCHAR(80)  NOT NULL,
    rol               VARCHAR(15)  NOT NULL,     -- OPERARIO | SUPERVISOR | PLANEAMIENTO
    area_id           BIGINT NULL,
    activo            BOOLEAN NOT NULL DEFAULT TRUE,
    intentos_fallidos INT NOT NULL DEFAULT 0,
    bloqueado_hasta   DATETIME NULL,
    CONSTRAINT fk_usuario_area FOREIGN KEY (area_id) REFERENCES areas(id),
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('OPERARIO','SUPERVISOR','PLANEAMIENTO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS procedimientos (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo          VARCHAR(20)  NOT NULL UNIQUE,
    titulo          VARCHAR(150) NOT NULL,
    area_id         BIGINT NULL,                 -- NULL = procedimiento general
    categoria       VARCHAR(30)  NOT NULL,
    pasos           TEXT         NOT NULL,       -- un paso por linea
    palabras_clave  VARCHAR(400) NOT NULL,
    version         VARCHAR(10)  NOT NULL,
    fecha_vigencia  DATE         NOT NULL,
    fuente          VARCHAR(120) NOT NULL,
    rol_minimo      VARCHAR(15)  NOT NULL DEFAULT 'OPERARIO',
    CONSTRAINT fk_proc_area FOREIGN KEY (area_id) REFERENCES areas(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS pedidos (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo         VARCHAR(10)  NOT NULL UNIQUE,
    cliente        VARCHAR(80)  NOT NULL,
    producto       VARCHAR(100) NOT NULL,
    cantidad       INT          NOT NULL,
    fecha_entrega  DATE         NOT NULL,
    prioridad      VARCHAR(10)  NOT NULL,        -- ALTA | MEDIA | BAJA
    fuente         VARCHAR(80)  NOT NULL,
    actualizado_en DATETIME     NOT NULL,
    CONSTRAINT ck_pedido_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS pedido_etapas (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    area_id   BIGINT NOT NULL,
    avance    INT    NOT NULL DEFAULT 0,
    estado    VARCHAR(12) NOT NULL DEFAULT 'PENDIENTE', -- PENDIENTE | EN_PROCESO | COMPLETADO
    CONSTRAINT fk_etapa_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
    CONSTRAINT fk_etapa_area   FOREIGN KEY (area_id)   REFERENCES areas(id),
    CONSTRAINT uq_etapa UNIQUE (pedido_id, area_id),
    CONSTRAINT ck_etapa_avance CHECK (avance BETWEEN 0 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Matriz de responsables (RF03)
CREATE TABLE IF NOT EXISTS matriz_responsables (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    area_id         BIGINT      NOT NULL,
    tipo_incidencia VARCHAR(25) NOT NULL,
    cargo           VARCHAR(60) NOT NULL,
    nombre          VARCHAR(80) NOT NULL,
    contacto        VARCHAR(40) NOT NULL,
    turno           VARCHAR(30) NOT NULL,
    escalamiento    VARCHAR(80) NOT NULL,
    version         VARCHAR(10) NOT NULL,
    fecha_vigencia  DATE        NOT NULL,
    CONSTRAINT fk_matriz_area FOREIGN KEY (area_id) REFERENCES areas(id),
    CONSTRAINT uq_matriz UNIQUE (area_id, tipo_incidencia)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Incidencias: el asistente sugiere, la persona decide (RN03)
CREATE TABLE IF NOT EXISTS incidencias (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo          VARCHAR(20)  NOT NULL UNIQUE,
    area_id         BIGINT       NOT NULL,
    tipo            VARCHAR(25)  NOT NULL,
    descripcion     VARCHAR(500) NOT NULL,
    pedido_codigo   VARCHAR(10)  NULL,
    reportado_por   BIGINT       NOT NULL,
    responsable_id  BIGINT       NULL,
    estado          VARCHAR(15)  NOT NULL DEFAULT 'REPORTADA', -- REPORTADA | EN_ATENCION | CERRADA
    creada_en       DATETIME     NOT NULL,
    atendida_por    BIGINT       NULL,
    atendida_en     DATETIME     NULL,
    observacion     VARCHAR(500) NULL,
    CONSTRAINT fk_inc_area  FOREIGN KEY (area_id)        REFERENCES areas(id),
    CONSTRAINT fk_inc_rep   FOREIGN KEY (reportado_por)  REFERENCES usuarios(id),
    CONSTRAINT fk_inc_resp  FOREIGN KEY (responsable_id) REFERENCES matriz_responsables(id),
    CONSTRAINT fk_inc_aten  FOREIGN KEY (atendida_por)   REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Bitacora de consultas: trazabilidad (RN01) y vacios de conocimiento (RF05)
CREATE TABLE IF NOT EXISTS consultas (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id  BIGINT       NOT NULL,
    pregunta    VARCHAR(500) NOT NULL,
    intencion   VARCHAR(20)  NOT NULL,
    respondida  BOOLEAN      NOT NULL,
    confianza   DOUBLE       NULL,
    fuente      VARCHAR(150) NULL,
    derivada_a  VARCHAR(120) NULL,
    modo        VARCHAR(10)  NOT NULL,          -- IA | BASICO
    creada_en   DATETIME     NOT NULL,
    CONSTRAINT fk_consulta_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    INDEX idx_consulta_fecha (creada_en)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    token_hash  VARCHAR(64) NOT NULL UNIQUE,     -- SHA-256, nunca el token en claro
    usuario_id  BIGINT      NOT NULL,
    expira_en   DATETIME    NOT NULL,
    revocado    BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_rt_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Vacios de conocimiento ya documentados (RF05: cierre del ciclo de mejora)
CREATE TABLE IF NOT EXISTS vacios_resueltos (
    consulta_id      BIGINT PRIMARY KEY,
    procedimiento_id BIGINT NOT NULL,
    resuelto_por     BIGINT NOT NULL,
    resuelto_en      DATETIME NOT NULL,
    CONSTRAINT fk_vr_consulta FOREIGN KEY (consulta_id) REFERENCES consultas(id),
    CONSTRAINT fk_vr_proc     FOREIGN KEY (procedimiento_id) REFERENCES procedimientos(id),
    CONSTRAINT fk_vr_usuario  FOREIGN KEY (resuelto_por) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- Vacios descartados por no ser consultas reales (saludos, pruebas, fuera de alcance)
CREATE TABLE IF NOT EXISTS vacios_descartados (
    consulta_id    BIGINT PRIMARY KEY,
    motivo         VARCHAR(200) NOT NULL,
    descartado_por BIGINT NOT NULL,
    descartado_en  DATETIME NOT NULL,
    CONSTRAINT fk_vd_consulta FOREIGN KEY (consulta_id) REFERENCES consultas(id),
    CONSTRAINT fk_vd_usuario  FOREIGN KEY (descartado_por) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Notificaciones internas (campana)
CREATE TABLE IF NOT EXISTS notificaciones (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT       NOT NULL,
    tipo       VARCHAR(25)  NOT NULL,
    titulo     VARCHAR(150) NOT NULL,
    detalle    VARCHAR(500) NOT NULL,
    enlace     VARCHAR(60)  NOT NULL,
    leida      BOOLEAN      NOT NULL DEFAULT FALSE,
    creada_en  DATETIME     NOT NULL,
    CONSTRAINT fk_notif_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    INDEX idx_notif_usuario (usuario_id, leida, creada_en)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Historial de versiones de procedimientos (RN01 / RF04: trazabilidad de cambios)
CREATE TABLE IF NOT EXISTS procedimiento_versiones (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    procedimiento_id BIGINT       NOT NULL,
    version          VARCHAR(10)  NOT NULL,
    titulo           VARCHAR(150) NOT NULL,
    pasos            TEXT         NOT NULL,
    palabras_clave   VARCHAR(400) NOT NULL,
    fecha_vigencia   DATE         NOT NULL,
    reemplazada_por  VARCHAR(10)  NOT NULL,
    motivo_cambio    VARCHAR(300) NOT NULL,
    editado_por      BIGINT       NOT NULL,
    editado_en       DATETIME     NOT NULL,
    CONSTRAINT fk_pv_proc    FOREIGN KEY (procedimiento_id) REFERENCES procedimientos(id),
    CONSTRAINT fk_pv_usuario FOREIGN KEY (editado_por) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
