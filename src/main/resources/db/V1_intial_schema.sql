-- =====================================================
-- AI INTERVIEW DATABASE SETUP SCRIPT
-- Run this entire script in pgAdmin to create the database
-- =====================================================

-- Step 1: Create the database (optional - uncomment if needed)
-- CREATE DATABASE ai_interview_db;
-- \c ai_interview_db;

-- Step 2: Enable necessary extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";
CREATE EXTENSION IF NOT EXISTS "btree_gin";

-- =====================================================
-- CREATE TABLES
-- =====================================================

-- Roles Table
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE,
    description TEXT,
    is_active BOOLEAN DEFAULT true NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version BIGINT DEFAULT 0 NOT NULL,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    CONSTRAINT chk_role_name CHECK (name ~ '^ROLE_[A-Z_]+$'),
    CONSTRAINT chk_role_description CHECK (description IS NULL OR LENGTH(description) >= 10)
);

-- Users Table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID DEFAULT uuid_generate_v4() UNIQUE NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(120) NOT NULL,
    specialization VARCHAR(100),
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    phone VARCHAR(20),
    avatar_url TEXT,
    bio TEXT,
    location VARCHAR(100),
    website_url TEXT,
    linkedin_url TEXT,
    github_url TEXT,
    enabled BOOLEAN DEFAULT true NOT NULL,
    email_verified BOOLEAN DEFAULT false NOT NULL,
    account_locked BOOLEAN DEFAULT false NOT NULL,
    account_expired BOOLEAN DEFAULT false NOT NULL,
    credentials_expired BOOLEAN DEFAULT false NOT NULL,
    last_login_at TIMESTAMP WITH TIME ZONE,
    login_attempts INTEGER DEFAULT 0 NOT NULL,
    locked_until TIMESTAMP WITH TIME ZONE,
    password_changed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    timezone VARCHAR(50) DEFAULT 'UTC',
    language VARCHAR(5) DEFAULT 'en',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version BIGINT DEFAULT 0 NOT NULL,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    deleted_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT chk_username_format CHECK (username ~ '^[a-zA-Z0-9._-]+$' AND LENGTH(username) >= 3),
    CONSTRAINT chk_email_format CHECK (email ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$'),
    CONSTRAINT chk_password_length CHECK (LENGTH(password) >= 8),
    CONSTRAINT chk_phone_format CHECK (phone IS NULL OR phone ~ '^\+?[1-9]\d{1,14}$'),
    CONSTRAINT chk_login_attempts CHECK (login_attempts >= 0 AND login_attempts <= 5),
    CONSTRAINT chk_timezone CHECK (timezone IS NULL OR timezone ~ '^[A-Za-z/_]+$'),
    CONSTRAINT chk_language CHECK (language ~ '^[a-z]{2}(-[A-Z]{2})?$')
);

-- User Roles Junction Table
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    assigned_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    assigned_by VARCHAR(50),
    expires_at TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN DEFAULT true NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE,
    CONSTRAINT chk_role_expiry CHECK (expires_at IS NULL OR expires_at > assigned_at)
);

-- Questions Table
CREATE TABLE questions (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID DEFAULT uuid_generate_v4() UNIQUE NOT NULL,
    question_text TEXT NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    subcategory VARCHAR(50),
    difficulty_level VARCHAR(20) NOT NULL,
    question_type VARCHAR(20) DEFAULT 'OPEN_ENDED',
    expected_answer TEXT,
    hints TEXT[],
    tags TEXT[],
    time_limit_minutes INTEGER DEFAULT 10,
    points INTEGER DEFAULT 10,
    is_active BOOLEAN DEFAULT true NOT NULL,
    usage_count INTEGER DEFAULT 0 NOT NULL,
    average_rating DECIMAL(3,2) DEFAULT 0.00,
    rating_count INTEGER DEFAULT 0 NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version BIGINT DEFAULT 0 NOT NULL,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    deleted_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT chk_difficulty_level CHECK (difficulty_level IN ('EASY', 'MEDIUM', 'HARD')),
    CONSTRAINT chk_question_type CHECK (question_type IN ('OPEN_ENDED', 'MULTIPLE_CHOICE', 'CODING', 'SYSTEM_DESIGN')),
    CONSTRAINT chk_time_limit CHECK (time_limit_minutes > 0 AND time_limit_minutes <= 120),
    CONSTRAINT chk_points CHECK (points > 0 AND points <= 100),
    CONSTRAINT chk_rating CHECK (average_rating >= 0.00 AND average_rating <= 5.00),
    CONSTRAINT chk_rating_count CHECK (rating_count >= 0),
    CONSTRAINT chk_usage_count CHECK (usage_count >= 0)
);

-- Interview Sessions Table
CREATE TABLE interview_sessions (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID DEFAULT uuid_generate_v4() UNIQUE NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    specialization VARCHAR(100) NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) DEFAULT 'CREATED' NOT NULL,
    session_type VARCHAR(20) DEFAULT 'PRACTICE' NOT NULL,
    difficulty_preference VARCHAR(20) DEFAULT 'MIXED',
    question_count INTEGER DEFAULT 5,
    time_limit_minutes INTEGER,
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    total_score INTEGER DEFAULT 0,
    max_possible_score INTEGER DEFAULT 0,
    average_score DECIMAL(5,2) DEFAULT 0.00,
    completion_percentage DECIMAL(5,2) DEFAULT 0.00,
    time_taken_minutes INTEGER DEFAULT 0,
    is_public BOOLEAN DEFAULT false,
    allow_retakes BOOLEAN DEFAULT true,
    max_retakes INTEGER DEFAULT 3,
    retake_count INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version BIGINT DEFAULT 0 NOT NULL,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    deleted_at TIMESTAMP WITH TIME ZONE,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_session_status CHECK (status IN ('CREATED', 'IN_PROGRESS', 'PAUSED', 'COMPLETED', 'CANCELLED', 'EXPIRED')),
    CONSTRAINT chk_session_type CHECK (session_type IN ('PRACTICE', 'ASSESSMENT', 'MOCK_INTERVIEW', 'CERTIFICATION')),
    CONSTRAINT chk_difficulty_preference CHECK (difficulty_preference IN ('EASY', 'MEDIUM', 'HARD', 'MIXED')),
    CONSTRAINT chk_question_count CHECK (question_count > 0 AND question_count <= 50),
    CONSTRAINT chk_time_limit CHECK (time_limit_minutes IS NULL OR (time_limit_minutes > 0 AND time_limit_minutes <= 480)),
    CONSTRAINT chk_scores CHECK (total_score >= 0 AND max_possible_score >= 0 AND total_score <= max_possible_score),
    CONSTRAINT chk_completion_percentage CHECK (completion_percentage >= 0.00 AND completion_percentage <= 100.00),
    CONSTRAINT chk_time_taken CHECK (time_taken_minutes >= 0),
    CONSTRAINT chk_retakes CHECK (retake_count >= 0 AND retake_count <= max_retakes),
    CONSTRAINT chk_session_dates CHECK (
        (started_at IS NULL OR started_at >= created_at) AND
        (completed_at IS NULL OR completed_at >= COALESCE(started_at, created_at))
    )
);

-- Answers Table
CREATE TABLE answers (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID DEFAULT uuid_generate_v4() UNIQUE NOT NULL,
    session_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    user_answer TEXT NOT NULL,
    ai_feedback TEXT,
    detailed_feedback JSONB,
    score INTEGER,
    max_score INTEGER DEFAULT 10,
    time_spent_seconds INTEGER DEFAULT 0,
    attempt_number INTEGER DEFAULT 1,
    is_correct BOOLEAN,
    confidence_score DECIMAL(3,2),
    keywords_used TEXT[],
    answer_quality_score DECIMAL(3,2),
    grammar_score DECIMAL(3,2),
    completeness_score DECIMAL(3,2),
    technical_accuracy_score DECIMAL(3,2),
    submitted_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP WITH TIME ZONE,
    reviewed_by VARCHAR(50),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version BIGINT DEFAULT 0 NOT NULL,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    deleted_at TIMESTAMP WITH TIME ZONE,
    FOREIGN KEY (session_id) REFERENCES interview_sessions (id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions (id) ON DELETE CASCADE,
    CONSTRAINT chk_score CHECK (score IS NULL OR (score >= 0 AND score <= max_score)),
    CONSTRAINT chk_max_score CHECK (max_score > 0 AND max_score <= 100),
    CONSTRAINT chk_time_spent CHECK (time_spent_seconds >= 0),
    CONSTRAINT chk_attempt_number CHECK (attempt_number > 0),
    CONSTRAINT chk_confidence_score CHECK (confidence_score IS NULL OR (confidence_score >= 0.00 AND confidence_score <= 1.00)),
    CONSTRAINT chk_quality_scores CHECK (
        (answer_quality_score IS NULL OR (answer_quality_score >= 0.00 AND answer_quality_score <= 1.00)) AND
        (grammar_score IS NULL OR (grammar_score >= 0.00 AND grammar_score <= 1.00)) AND
        (completeness_score IS NULL OR (completeness_score >= 0.00 AND completeness_score <= 1.00)) AND
        (technical_accuracy_score IS NULL OR (technical_accuracy_score >= 0.00 AND technical_accuracy_score <= 1.00))
    ),
    CONSTRAINT chk_submitted_before_reviewed CHECK (reviewed_at IS NULL OR reviewed_at >= submitted_at)
);

-- Session Questions Junction Table
CREATE TABLE session_questions (
    session_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    order_index INTEGER NOT NULL,
    assigned_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (session_id, question_id),
    FOREIGN KEY (session_id) REFERENCES interview_sessions (id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions (id) ON DELETE CASCADE,
    CONSTRAINT chk_order_index CHECK (order_index > 0)
);

-- User Progress Table
CREATE TABLE user_progress (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    total_sessions INTEGER DEFAULT 0 NOT NULL,
    completed_sessions INTEGER DEFAULT 0 NOT NULL,
    average_score DECIMAL(5,2) DEFAULT 0.00,
    total_time_minutes INTEGER DEFAULT 0 NOT NULL,
    questions_answered INTEGER DEFAULT 0 NOT NULL,
    correct_answers INTEGER DEFAULT 0 NOT NULL,
    last_activity_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    UNIQUE(user_id, specialization),
    CONSTRAINT chk_progress_counts CHECK (
        completed_sessions >= 0 AND completed_sessions <= total_sessions AND
        correct_answers >= 0 AND correct_answers <= questions_answered AND
        questions_answered >= 0 AND total_time_minutes >= 0
    )
);

-- Audit Log Table
CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    table_name VARCHAR(50) NOT NULL,
    record_id BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL,
    old_values JSONB,
    new_values JSONB,
    changed_by VARCHAR(50),
    changed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    ip_address INET,
    user_agent TEXT,
    CONSTRAINT chk_audit_action CHECK (action IN ('INSERT', 'UPDATE', 'DELETE', 'SELECT'))
);

-- =====================================================
-- CREATE INDEXES
-- =====================================================

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_uuid ON users(uuid);
CREATE INDEX idx_users_enabled ON users(enabled) WHERE enabled = true;
CREATE INDEX idx_users_deleted_at ON users(deleted_at) WHERE deleted_at IS NULL;
CREATE INDEX idx_users_specialization ON users(specialization);
CREATE INDEX idx_users_last_login ON users(last_login_at);

CREATE INDEX idx_questions_specialization ON questions(specialization);
CREATE INDEX idx_questions_difficulty ON questions(difficulty_level);
CREATE INDEX idx_questions_active ON questions(is_active) WHERE is_active = true;
CREATE INDEX idx_questions_deleted_at ON questions(deleted_at) WHERE deleted_at IS NULL;
CREATE INDEX idx_questions_tags ON questions USING GIN(tags);
CREATE INDEX idx_questions_text_search ON questions USING GIN(to_tsvector('english', question_text));

CREATE INDEX idx_sessions_user_id ON interview_sessions(user_id);
CREATE INDEX idx_sessions_status ON interview_sessions(status);
CREATE INDEX idx_sessions_type ON interview_sessions(session_type);
CREATE INDEX idx_sessions_specialization ON interview_sessions(specialization);
CREATE INDEX idx_sessions_created_at ON interview_sessions(created_at);
CREATE INDEX idx_sessions_completed_at ON interview_sessions(completed_at) WHERE completed_at IS NOT NULL;
CREATE INDEX idx_sessions_uuid ON interview_sessions(uuid);

CREATE INDEX idx_answers_session_id ON answers(session_id);
CREATE INDEX idx_answers_question_id ON answers(question_id);
CREATE INDEX idx_answers_submitted_at ON answers(submitted_at);
CREATE INDEX idx_answers_score ON answers(score);
CREATE INDEX idx_answers_uuid ON answers(uuid);

CREATE INDEX idx_sessions_user_status ON interview_sessions(user_id, status);
CREATE INDEX idx_answers_session_question ON answers(session_id, question_id);
CREATE INDEX idx_user_roles_active ON user_roles(user_id, is_active) WHERE is_active = true;

CREATE INDEX idx_questions_fulltext ON questions USING GIN(to_tsvector('english', question_text || ' ' || COALESCE(expected_answer, '')));
CREATE INDEX idx_answers_fulltext ON answers USING GIN(to_tsvector('english', user_answer || ' ' || COALESCE(ai_feedback, '')));

-- =====================================================
-- CREATE TRIGGERS AND FUNCTIONS
-- =====================================================

-- Function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Apply updated_at triggers
CREATE TRIGGER update_roles_updated_at BEFORE UPDATE ON roles FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_questions_updated_at BEFORE UPDATE ON questions FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_sessions_updated_at BEFORE UPDATE ON interview_sessions FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_answers_updated_at BEFORE UPDATE ON answers FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Function to increment question usage count
CREATE OR REPLACE FUNCTION increment_question_usage()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE questions SET usage_count = usage_count + 1 WHERE id = NEW.question_id;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER increment_question_usage_trigger 
    AFTER INSERT ON answers 
    FOR EACH ROW EXECUTE FUNCTION increment_question_usage();

-- Function to update session statistics
CREATE OR REPLACE FUNCTION update_session_stats()
RETURNS TRIGGER AS $$
DECLARE
    session_total_score INTEGER;
    session_max_score INTEGER;
    session_completion DECIMAL(5,2);
    session_answers_count INTEGER;
    session_total_answers INTEGER;
BEGIN
    SELECT 
        COALESCE(SUM(score), 0),
        COALESCE(SUM(max_score), 0),
        COUNT(*),
        (SELECT question_count FROM interview_sessions WHERE id = NEW.session_id)
    INTO session_total_score, session_max_score, session_answers_count, session_total_answers
    FROM answers 
    WHERE session_id = NEW.session_id AND deleted_at IS NULL;
    
    session_completion := CASE 
        WHEN session_total_answers > 0 THEN (session_answers_count::DECIMAL / session_total_answers) * 100
        ELSE 0
    END;
    
    UPDATE interview_sessions 
    SET 
        total_score = session_total_score,
        max_possible_score = session_max_score,
        completion_percentage = session_completion,
        updated_at = CURRENT_TIMESTAMP
    WHERE id = NEW.session_id;
    
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_session_stats_trigger 
    AFTER INSERT OR UPDATE ON answers 
    FOR EACH ROW EXECUTE FUNCTION update_session_stats();

-- Audit trigger function
CREATE OR REPLACE FUNCTION audit_trigger_function()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'DELETE' THEN
        INSERT INTO audit_log (table_name, record_id, action, old_values, changed_by, changed_at)
        VALUES (TG_TABLE_NAME, OLD.id, TG_OP, row_to_json(OLD), current_user, CURRENT_TIMESTAMP);
        RETURN OLD;
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO audit_log (table_name, record_id, action, old_values, new_values, changed_by, changed_at)
        VALUES (TG_TABLE_NAME, NEW.id, TG_OP, row_to_json(OLD), row_to_json(NEW), current_user, CURRENT_TIMESTAMP);
        RETURN NEW;
    ELSIF TG_OP = 'INSERT' THEN
        INSERT INTO audit_log (table_name, record_id, action, new_values, changed_by, changed_at)
        VALUES (TG_TABLE_NAME, NEW.id, TG_OP, row_to_json(NEW), current_user, CURRENT_TIMESTAMP);
        RETURN NEW;
    END IF;
    RETURN NULL;
END;
$$ language 'plpgsql';

-- Apply audit triggers
CREATE TRIGGER audit_users_trigger AFTER INSERT OR UPDATE OR DELETE ON users FOR EACH ROW EXECUTE FUNCTION audit_trigger_function();
CREATE TRIGGER audit_questions_trigger AFTER INSERT OR UPDATE OR DELETE ON questions FOR EACH ROW EXECUTE FUNCTION audit_trigger_function();
CREATE TRIGGER audit_sessions_trigger AFTER INSERT OR UPDATE OR DELETE ON interview_sessions FOR EACH ROW EXECUTE FUNCTION audit_trigger_function();

-- =====================================================
-- CREATE VIEWS
-- =====================================================

CREATE VIEW user_performance_summary AS
SELECT 
    u.id,
    u.username,
    u.email,
    u.specialization,
    COUNT(DISTINCT s.id) as total_sessions,
    COUNT(DISTINCT CASE WHEN s.status = 'COMPLETED' THEN s.id END) as completed_sessions,
    AVG(s.average_score) as avg_session_score,
    SUM(s.time_taken_minutes) as total_time_minutes,
    COUNT(a.id) as total_answers,
    COUNT(CASE WHEN a.is_correct = true THEN 1 END) as correct_answers,
    ROUND((COUNT(CASE WHEN a.is_correct = true THEN 1 END)::DECIMAL / NULLIF(COUNT(a.id), 0)) * 100, 2) as accuracy_percentage
FROM users u
LEFT JOIN interview_sessions s ON u.id = s.user_id AND s.deleted_at IS NULL
LEFT JOIN answers a ON s.id = a.session_id AND a.deleted_at IS NULL
WHERE u.deleted_at IS NULL
GROUP BY u.id, u.username, u.email, u.specialization;

CREATE VIEW question_analytics AS
SELECT 
    q.id,
    q.question_text,
    q.specialization,
    q.difficulty_level,
    q.usage_count,
    q.average_rating,
    COUNT(a.id) as total_attempts,
    AVG(a.score::DECIMAL / NULLIF(a.max_score, 0)) as avg_score_percentage,
    AVG(a.time_spent_seconds) as avg_time_spent,
    COUNT(CASE WHEN a.is_correct = true THEN 1 END) as correct_attempts
FROM questions q
LEFT JOIN answers a ON q.id = a.question_id AND a.deleted_at IS NULL
WHERE q.deleted_at IS NULL
GROUP BY q.id, q.question_text, q.specialization, q.difficulty_level, q.usage_count, q.average_rating;

-- =====================================================
-- INSERT INITIAL DATA
-- =====================================================

-- Insert roles
INSERT INTO roles (name, description) VALUES 
('ROLE_USER', 'Standard user with access to practice interviews and basic features'),
('ROLE_MODERATOR', 'Moderator with access to review content and manage questions'),
('ROLE_ADMIN', 'Administrator with full system access and user management capabilities');

-- Insert sample questions
INSERT INTO questions (question_text, specialization, category, difficulty_level, question_type, expected_answer, tags, time_limit_minutes, points) VALUES
('What are the SOLID principles in object-oriented programming?', 'Software Engineering', 'Design Patterns', 'MEDIUM', 'OPEN_ENDED', 
 'SOLID principles include: Single Responsibility, Open/Closed, Liskov Substitution, Interface Segregation, and Dependency Inversion', 
 ARRAY['SOLID', 'OOP', 'Design Patterns', 'Clean Code'], 15, 20),

('What is the difference between a Class and an Object?', 'Software Engineering', 'OOP Basics', 'EASY', 'OPEN_ENDED',
 'Class is a blueprint or template, Object is an instance of a class with actual data and behavior',
 ARRAY['OOP', 'Class', 'Object', 'Programming Basics'], 10, 15),

('How does Garbage Collection work in Java?', 'Software Engineering', 'Memory Management', 'HARD', 'OPEN_ENDED',
 'Garbage Collection automatically manages memory by identifying and removing unused objects from heap memory',
 ARRAY['Java', 'Memory Management', 'Garbage Collection', 'JVM'], 20, 25),

('What is Overfitting and how can it be avoided?', 'Data Science', 'Machine Learning', 'MEDIUM', 'OPEN_ENDED',
 'Overfitting occurs when model learns training data too well. Can be avoided using cross-validation, regularization, and more data',
 ARRAY['Machine Learning', 'Overfitting', 'Model Validation', 'Statistics'], 15, 20),

('What is the difference between Supervised and Unsupervised Learning?', 'Data Science', 'Machine Learning', 'EASY', 'OPEN_ENDED',
 'Supervised learning uses labeled data, unsupervised learning finds patterns in unlabeled data',
 ARRAY['Machine Learning', 'Supervised Learning', 'Unsupervised Learning', 'AI'], 10, 15),

('How does the Random Forest algorithm work?', 'Data Science', 'Algorithms', 'HARD', 'OPEN_ENDED',
 'Random Forest combines multiple decision trees using bagging and random feature selection for improved accuracy and reduced overfitting',
 ARRAY['Random Forest', 'Ensemble Methods', 'Decision Trees', 'Machine Learning'], 25, 30),

('Explain the concept of RESTful APIs and their principles.', 'Software Engineering', 'Web Development', 'MEDIUM', 'OPEN_ENDED',
 'REST (Representational State Transfer) is an architectural style using HTTP methods (GET, POST, PUT, DELETE) for stateless communication between client and server',
 ARRAY['REST', 'API', 'HTTP', 'Web Services'], 15, 20),

('What is the difference between SQL and NoSQL databases?', 'Software Engineering', 'Database', 'EASY', 'OPEN_ENDED',
 'SQL databases are relational with ACID properties, while NoSQL databases are non-relational and more flexible for unstructured data',
 ARRAY['SQL', 'NoSQL', 'Database', 'Data Storage'], 12, 18),

('Explain the CAP theorem and its implications.', 'Software Engineering', 'Distributed Systems', 'HARD', 'OPEN_ENDED',
 'CAP theorem states that in a distributed system, you can only guarantee two of: Consistency, Availability, and Partition tolerance',
 ARRAY['CAP Theorem', 'Distributed Systems', 'Consistency', 'Availability'], 20, 25),

('What is the difference between Microservices and Monolithic architecture?', 'Software Engineering', 'Architecture', 'MEDIUM', 'OPEN_ENDED',
 'Microservices are small, independent services that communicate over networks, while monolithic architecture is a single, unified application',
 ARRAY['Microservices', 'Monolith', 'Architecture', 'Scalability'], 18, 22),

('How does Docker containerization work?', 'DevOps', 'Containerization', 'MEDIUM', 'OPEN_ENDED',
 'Docker packages applications and dependencies into lightweight, portable containers that run consistently across different environments',
 ARRAY['Docker', 'Containers', 'DevOps', 'Deployment'], 15, 20),

('Explain the concept of CI/CD in software development.', 'DevOps', 'Automation', 'EASY', 'OPEN_ENDED',
 'CI/CD (Continuous Integration/Continuous Deployment) automates the process of building, testing, and deploying software changes',
 ARRAY['CI/CD', 'DevOps', 'Automation', 'Deployment'], 12, 15),

('What is the difference between correlation and causation?', 'Data Science', 'Statistics', 'EASY', 'OPEN_ENDED',
 'Correlation indicates a relationship between variables, while causation means one variable directly influences another',
 ARRAY['Statistics', 'Correlation', 'Causation', 'Data Analysis'], 10, 15),

('Explain the concept of feature engineering in machine learning.', 'Data Science', 'Machine Learning', 'MEDIUM', 'OPEN_ENDED',
 'Feature engineering is the process of selecting, modifying, or creating new features from raw data to improve model performance',
 ARRAY['Feature Engineering', 'Machine Learning', 'Data Preprocessing', 'ML Pipeline'], 18, 20),

('What are the main differences between React and Vue.js?', 'Frontend Development', 'JavaScript Frameworks', 'MEDIUM', 'OPEN_ENDED',
 'React uses JSX and has a larger ecosystem, while Vue.js has a simpler learning curve and built-in state management',
 ARRAY['React', 'Vue.js', 'JavaScript', 'Frontend'], 15, 18);

-- =====================================================
-- COMPLETION MESSAGE
-- =====================================================

DO $$
BEGIN
    RAISE NOTICE '===========================================';
    RAISE NOTICE 'AI Interview Database created successfully!';
    RAISE NOTICE '===========================================';
    RAISE NOTICE 'Tables: 9 tables created';
    RAISE NOTICE 'Roles: 3 roles inserted';
    RAISE NOTICE 'Questions: 15 sample questions inserted';
    RAISE NOTICE 'Ready to use!';
END $$;
