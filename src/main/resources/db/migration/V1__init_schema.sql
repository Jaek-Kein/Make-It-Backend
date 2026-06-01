-- PostGIS 확장
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS postgis_topology;

-- 클럽
CREATE TABLE clubs (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name         VARCHAR(128) NOT NULL,
    member_count INT          NOT NULL DEFAULT 0,
    badge        VARCHAR(32)  NOT NULL DEFAULT ''
);

-- 유저
CREATE TABLE users (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email                   VARCHAR(255) NOT NULL UNIQUE,
    password                VARCHAR(255) NOT NULL,
    name                    VARCHAR(128) NOT NULL,
    avatar_url              TEXT,
    total_km                DOUBLE PRECISION NOT NULL DEFAULT 0,
    avg_pace_seconds_per_km INT              NOT NULL DEFAULT 0,
    streak_days             INT              NOT NULL DEFAULT 0,
    total_runs              INT              NOT NULL DEFAULT 0,
    club_id                 UUID REFERENCES clubs(id) ON DELETE SET NULL,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_email   ON users(email);
CREATE INDEX idx_users_club_id ON users(club_id);

-- refresh token
CREATE TABLE refresh_tokens (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token      VARCHAR(512) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_refresh_tokens_token   ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);

-- 비밀번호 재설정 토큰
CREATE TABLE password_reset_tokens (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token      VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    used       BOOLEAN     NOT NULL DEFAULT false
);

CREATE INDEX idx_prt_token   ON password_reset_tokens(token);
CREATE INDEX idx_prt_user_id ON password_reset_tokens(user_id);

-- 러닝 기록
CREATE TABLE runs (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id                 UUID             NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name                    VARCHAR(128),
    started_at              TIMESTAMPTZ      NOT NULL,
    finished_at             TIMESTAMPTZ      NOT NULL,
    distance_km             DOUBLE PRECISION NOT NULL,
    duration_seconds        INT              NOT NULL,
    avg_pace_seconds_per_km INT              NOT NULL DEFAULT 0,
    calories                INT              NOT NULL DEFAULT 0,
    elevation_gain_m        DOUBLE PRECISION NOT NULL DEFAULT 0,
    avg_heart_bpm           INT              NOT NULL DEFAULT 0,
    cadence_spm             INT              NOT NULL DEFAULT 0,
    is_personal_record      BOOLEAN          NOT NULL DEFAULT false,
    achievement_unlocked    TEXT,
    created_at              TIMESTAMPTZ      NOT NULL DEFAULT now()
);

CREATE INDEX idx_runs_user_id    ON runs(user_id);
CREATE INDEX idx_runs_started_at ON runs(user_id, started_at DESC);

-- GPS 경로 (LINESTRINGZM — Z=고도, M=유닉스타임스탬프)
CREATE TABLE run_routes (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    run_id      UUID NOT NULL UNIQUE REFERENCES runs(id) ON DELETE CASCADE,
    -- SRID 4326 = WGS84 (GPS 표준 좌표계)
    route       GEOMETRY(LINESTRINGZM, 4326) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_run_routes_run_id ON run_routes(run_id);
CREATE INDEX idx_run_routes_route  ON run_routes USING GIST(route);

-- 원시 GPS 포인트 (선택적 상세 분석용)
CREATE TABLE run_points (
    id          BIGSERIAL PRIMARY KEY,
    run_id      UUID        NOT NULL REFERENCES runs(id) ON DELETE CASCADE,
    geom        GEOMETRY(POINTZ, 4326) NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL,
    heart_bpm   SMALLINT,
    cadence_spm SMALLINT
);

CREATE INDEX idx_run_points_run_id   ON run_points(run_id);
CREATE INDEX idx_run_points_geom     ON run_points USING GIST(geom);
CREATE INDEX idx_run_points_recorded ON run_points(run_id, recorded_at);

-- 업적
CREATE TABLE achievements (
    id             BIGSERIAL PRIMARY KEY,
    user_id        UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    achievement_id VARCHAR(64) NOT NULL,
    unlocked_at    TIMESTAMPTZ NOT NULL,
    UNIQUE (user_id, achievement_id)
);

CREATE INDEX idx_achievements_user_id ON achievements(user_id);

-- 챌린지
CREATE TABLE challenges (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title             VARCHAR(128)     NOT NULL,
    description       TEXT,
    type              VARCHAR(32)      NOT NULL,
    target_value      DOUBLE PRECISION NOT NULL,
    unit              VARCHAR(16)      NOT NULL,
    participant_count INT              NOT NULL DEFAULT 0,
    badge             VARCHAR(32)      NOT NULL DEFAULT '',
    ends_at           TIMESTAMPTZ      NOT NULL,
    created_at        TIMESTAMPTZ      NOT NULL DEFAULT now()
);

CREATE INDEX idx_challenges_ends_at ON challenges(ends_at);

-- 챌린지 참가자
CREATE TABLE challenge_participants (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    challenge_id UUID             NOT NULL REFERENCES challenges(id) ON DELETE CASCADE,
    user_id      UUID             NOT NULL REFERENCES users(id)      ON DELETE CASCADE,
    current_value DOUBLE PRECISION NOT NULL DEFAULT 0,
    joined_at    TIMESTAMPTZ      NOT NULL DEFAULT now(),
    UNIQUE (challenge_id, user_id)
);

CREATE INDEX idx_cp_challenge_id ON challenge_participants(challenge_id);
CREATE INDEX idx_cp_user_id      ON challenge_participants(user_id);
