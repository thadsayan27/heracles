ALTER TABLE exercises
    ADD COLUMN equipment VARCHAR(255);

UPDATE exercises
SET equipment = 'OTHER'
WHERE equipment IS NULL;

ALTER TABLE exercises
    ALTER COLUMN equipment SET NOT NULL;