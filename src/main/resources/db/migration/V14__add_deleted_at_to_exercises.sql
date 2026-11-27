ALTER TABLE exercises ADD COLUMN deleted_at TIMESTAMP WITH TIME ZONE;

CREATE INDEX IF NOT EXISTS idx_exercises_user_id_active ON exercises (user_id) WHERE deleted_at IS NULL;