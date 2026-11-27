CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,

                       firebase_uid VARCHAR(128) NOT NULL UNIQUE,

                       username VARCHAR(50) NOT NULL UNIQUE,

                       first_name VARCHAR(50) NOT NULL,

                       last_name VARCHAR(50) NOT NULL,

                       email VARCHAR(255) NOT NULL UNIQUE,

                       profile_image_url TEXT,

                       experience_points INTEGER NOT NULL DEFAULT 0,

                       completed_missions INTEGER NOT NULL DEFAULT 0,

                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT users_experience_points_positive
                           CHECK (experience_points >= 0),

                       CONSTRAINT users_completed_missions_positive
                           CHECK (completed_missions >= 0)
);


CREATE TABLE missions (
                          id BIGSERIAL PRIMARY KEY,

                          user_id BIGINT NOT NULL,

                          title VARCHAR(100) NOT NULL,

                          description TEXT NOT NULL,

                          type VARCHAR(30) NOT NULL,

                          difficulty VARCHAR(20) NOT NULL,

                          reward INTEGER NOT NULL,

                          target_latitude DOUBLE PRECISION,

                          target_longitude DOUBLE PRECISION,

                          target_orientation DOUBLE PRECISION,

                          target_value INTEGER,

                          status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                          started_at TIMESTAMPTZ,

                          completed_at TIMESTAMPTZ,

                          ai_verified BOOLEAN,

                          ai_confidence REAL,

                          ai_explanation TEXT,

                          created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT missions_user_fk
                              FOREIGN KEY (user_id)
                                  REFERENCES users(id)
                                  ON DELETE CASCADE,

                          CONSTRAINT missions_reward_positive
                              CHECK (reward >= 0),

                          CONSTRAINT missions_type_valid
                              CHECK (
                                  type IN (
                                           'PHOTO',
                                           'LOCATION',
                                           'ORIENTATION',
                                           'SHAKE',
                                           'MOVEMENT'
                                      )
                                  ),

                          CONSTRAINT missions_difficulty_valid
                              CHECK (
                                  difficulty IN (
                                                 'EASY',
                                                 'MEDIUM',
                                                 'HARD'
                                      )
                                  ),

                          CONSTRAINT missions_status_valid
                              CHECK (
                                  status IN (
                                             'ACTIVE',
                                             'PENDING',
                                             'COMPLETED'
                                      )
                                  ),

                          CONSTRAINT missions_ai_confidence_valid
                              CHECK (
                                  ai_confidence IS NULL
                                      OR (
                                      ai_confidence >= 0
                                          AND ai_confidence <= 1
                                      )
                                  )
);


CREATE TABLE photos (
                        id BIGSERIAL PRIMARY KEY,

                        mission_id BIGINT NOT NULL UNIQUE,

                        storage_url TEXT NOT NULL,

                        captured_at TIMESTAMPTZ NOT NULL,

                        created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                        CONSTRAINT photos_mission_fk
                            FOREIGN KEY (mission_id)
                                REFERENCES missions(id)
                                ON DELETE CASCADE
);

CREATE INDEX idx_missions_user_id
    ON missions(user_id);

CREATE INDEX idx_missions_user_status
    ON missions(user_id, status);

CREATE INDEX idx_missions_user_difficulty
    ON missions(user_id, difficulty);

CREATE INDEX idx_missions_user_type
    ON missions(user_id, type);

CREATE INDEX idx_missions_status
    ON missions(status);
