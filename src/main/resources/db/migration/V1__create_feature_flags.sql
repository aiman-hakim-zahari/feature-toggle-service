CREATE TABLE feature_flags (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    flag_key           VARCHAR(100) NOT NULL,
    name               VARCHAR(150) NOT NULL,
    description        VARCHAR(500),
    enabled            BOOLEAN      NOT NULL DEFAULT FALSE,
    rollout_percentage INT          NOT NULL DEFAULT 100,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_feature_flags PRIMARY KEY (id),
    CONSTRAINT uq_feature_flags_flag_key UNIQUE (flag_key)
) ENGINE = InnoDB;
