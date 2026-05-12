-- Initial schema for AI Reel Publisher
-- Flyway migration V1

-- Create extension for UUID generation
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Users table (for future auth)
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    username VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Reels table
CREATE TABLE reels (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id),
    title VARCHAR(255) NOT NULL,
    topic VARCHAR(500) NOT NULL,
    style VARCHAR(100) NOT NULL,
    duration INT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'pending',
    progress INT DEFAULT 0,
    current_step VARCHAR(100),
    video_url VARCHAR(500),
    thumbnail_url VARCHAR(500),
    file_size_mb FLOAT,
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

-- Indexes for reels
CREATE INDEX idx_reels_status ON reels(status);
CREATE INDEX idx_reels_created_at ON reels(created_at);
CREATE INDEX idx_reels_user_id ON reels(user_id);

-- Reel styles (configuration with prompt templates)
CREATE TABLE reel_styles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    prompt_template TEXT NOT NULL,
    video_style VARCHAR(100),
    music_type VARCHAR(100),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    generation_time_estimate_seconds INT
);

-- Processing jobs (for async job tracking)
CREATE TABLE processing_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reel_id UUID REFERENCES reels(id) ON DELETE CASCADE,
    job_type VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'queued',
    worker_id VARCHAR(100),
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    error_details TEXT,
    retry_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for processing_jobs
CREATE INDEX idx_processing_jobs_reel_id ON processing_jobs(reel_id);
CREATE INDEX idx_processing_jobs_status ON processing_jobs(status);

-- Social media accounts (future integration)
CREATE TABLE social_media_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    platform VARCHAR(50) NOT NULL,
    account_name VARCHAR(255) NOT NULL,
    access_token VARCHAR(1000) NOT NULL,
    refresh_token VARCHAR(1000),
    expires_at TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, platform)
);

-- Social media publish history
CREATE TABLE publish_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reel_id UUID REFERENCES reels(id) ON DELETE CASCADE,
    social_media_account_id UUID REFERENCES social_media_accounts(id),
    platform VARCHAR(50) NOT NULL,
    platform_post_id VARCHAR(255),
    status VARCHAR(50) NOT NULL DEFAULT 'pending',
    published_at TIMESTAMP,
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Index for publish_history
CREATE INDEX idx_publish_history_reel_id ON publish_history(reel_id);

-- AI API rate limit tracking
CREATE TABLE api_usage (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    service_name VARCHAR(100) NOT NULL,
    request_count INT DEFAULT 1,
    daily_limit INT,
    reset_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(service_name, reset_date)
);

-- Insert default reel styles
INSERT INTO reel_styles (name, description, prompt_template, video_style, music_type, is_active, generation_time_estimate_seconds) VALUES
('cinematic', 'Professional, high-production value cinematic style with dramatic visuals and epic storytelling',
 'Write a cinematic 30-second video script about {topic}. Use dramatic, powerful language. Structure: Hook (0-5s), Build up (5-15s), Climax (15-25s), Resolution (25-30s). Include 4 scene descriptions with visual and audio directions.',
 'cinematic', 'epic', true, 600),
('casual', 'Relaxed, informal, everyday content style perfect for social media',
 'Write a casual 30-second video script about {topic}. Use friendly, conversational language. Structure: Greeting (0-5s), Main content (5-20s), Call to action (20-30s). Include 3 scene descriptions.',
 'natural', 'upbeat', true, 480),
('educational', 'Informative, structured educational content with clear explanations',
 'Write an educational 30-second video script about {topic}. Use clear, instructive language. Structure: Question/Hook (0-5s), Explanation (5-20s), Key takeaway (20-30s). Include scenes demonstrating concepts.',
 'explainer', 'calm', true, 720),
('humorous', 'Funny, entertaining, comedic style to engage and entertain viewers',
 'Write a humorous 30-second video script about {topic}. Use witty, comedic language. Structure: Setup (0-5s), Punchline development (5-20s), Funny conclusion (20-30s). Include 3 comedic scenes with timing notes.',
 'comedy', 'playful', true, 540);