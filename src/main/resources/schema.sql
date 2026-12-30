CREATE TABLE IF NOT EXISTS scenic_spot (
    id    BIGINT        NOT NULL AUTO_INCREMENT COMMENT '景点ID',
    name  VARCHAR(100)  NOT NULL                COMMENT '景点名称',
    city  VARCHAR(50)   NOT NULL                COMMENT '所在城市',
    price DECIMAL(10,2) NOT NULL DEFAULT 0.00   COMMENT '门票价格',
    stock INT           NOT NULL DEFAULT 0      COMMENT '可售库存',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '景点表';
