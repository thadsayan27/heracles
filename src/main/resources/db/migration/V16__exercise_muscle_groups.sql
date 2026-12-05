CREATE TABLE exercise_muscle_groups
(
    exercise_id  UUID         NOT NULL,
    muscle_group VARCHAR(255) NOT NULL,
    role         VARCHAR(16)  NOT NULL,
    CONSTRAINT pk_exercise_muscle_groups PRIMARY KEY (exercise_id, muscle_group),
    CONSTRAINT fk_exercise_muscle_groups_on_exercise
        FOREIGN KEY (exercise_id) REFERENCES exercises (id) ON DELETE CASCADE,
    CONSTRAINT chk_exercise_muscle_groups_role CHECK (role IN ('PRIMARY', 'SECONDARY'))
);


INSERT INTO exercise_muscle_groups (exercise_id, muscle_group, role)
SELECT id, primary_muscle_group, 'PRIMARY'
FROM exercises;

CREATE INDEX idx_emg_muscle_role ON exercise_muscle_groups (muscle_group, role, exercise_id);

DROP INDEX IF EXISTS idx_exercises_primary_muscle_group;
ALTER TABLE exercises DROP COLUMN primary_muscle_group;