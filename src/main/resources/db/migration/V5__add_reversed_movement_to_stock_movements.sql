ALTER TABLE stock_movements
    ADD COLUMN reversed_movement_id BIGINT;

ALTER TABLE stock_movements
    ADD CONSTRAINT fk_reversed_movements
        FOREIGN KEY (reversed_movement_id) REFERENCES stock_movements(id);

ALTER TABLE stock_movements
    ADD CONSTRAINT uq_reversed_movements
        UNIQUE(reversed_movement_id);

