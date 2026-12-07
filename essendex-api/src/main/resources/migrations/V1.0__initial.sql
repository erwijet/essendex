CREATE TABLE IF NOT EXISTS essendex.users (id uuid PRIMARY KEY, external_id VARCHAR(255) NOT NULL, email VARCHAR(255) NULL, created_at TIMESTAMP WITH TIME ZONE NOT NULL);

ALTER TABLE essendex.users ADD CONSTRAINT users_external_id_unique UNIQUE (external_id);

CREATE TABLE IF NOT EXISTS essendex.photos (id uuid PRIMARY KEY, owner_id uuid NOT NULL, object_key VARCHAR(255) NOT NULL, content_type VARCHAR(64) NOT NULL, byte_size BIGINT NOT NULL, created_at TIMESTAMP WITH TIME ZONE NOT NULL, CONSTRAINT fk_photos_owner_id__id FOREIGN KEY (owner_id) REFERENCES essendex.users(id) ON DELETE CASCADE ON UPDATE RESTRICT);

ALTER TABLE essendex.photos ADD CONSTRAINT photos_object_key_unique UNIQUE (object_key);

CREATE TABLE IF NOT EXISTS essendex.meals (id uuid PRIMARY KEY, owner_id uuid NOT NULL, title VARCHAR(255) NOT NULL, eaten_at TIMESTAMP WITH TIME ZONE NOT NULL, photo_id uuid NOT NULL, created_at TIMESTAMP WITH TIME ZONE NOT NULL, CONSTRAINT fk_meals_owner_id__id FOREIGN KEY (owner_id) REFERENCES essendex.users(id) ON DELETE CASCADE ON UPDATE RESTRICT, CONSTRAINT fk_meals_photo_id__id FOREIGN KEY (photo_id) REFERENCES essendex.photos(id) ON DELETE RESTRICT ON UPDATE RESTRICT);

CREATE INDEX meals_owner_id_eaten_at ON essendex.meals (owner_id, eaten_at);

CREATE TABLE IF NOT EXISTS essendex.sleep_samples (id uuid PRIMARY KEY, owner_id uuid NOT NULL, healthkit_id uuid NOT NULL, stage VARCHAR(16) NOT NULL, start_at TIMESTAMP WITH TIME ZONE NOT NULL, end_at TIMESTAMP WITH TIME ZONE NOT NULL, "source" VARCHAR(255) NULL, CONSTRAINT fk_sleep_samples_owner_id__id FOREIGN KEY (owner_id) REFERENCES essendex.users(id) ON DELETE CASCADE ON UPDATE RESTRICT);

ALTER TABLE essendex.sleep_samples ADD CONSTRAINT sleep_samples_owner_id_healthkit_id_unique UNIQUE (owner_id, healthkit_id);

CREATE INDEX sleep_samples_owner_id_start_at ON essendex.sleep_samples (owner_id, start_at);
