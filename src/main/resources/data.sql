-- Run this ONCE after starting the app (tables are auto-created by JPA)
-- Password: Admin@123  (bcrypt hash)
INSERT IGNORE INTO users (name, email, password, role, created_at)
VALUES ('Administrator', 'admin@vote.com',
        '$2b$10$rQZ9uAVhFxIGZpjXNj3oXOqzVgNV.1.LjFxFvNp2R.XNXXXVgH0Vy',
        'admin', NOW());

-- Sample election
INSERT IGNORE INTO elections (title, description, start_time, end_time, status, created_at)
VALUES ('General Election 2025',
        'Annual general election for board members',
        '2025-01-01 00:00:00', '2025-12-31 23:59:59', 'active', NOW());

INSERT IGNORE INTO elections (title, description, start_time, end_time, status, created_at)
VALUES ('Student Council Election 2026',
        'Voting for the head of the student council',
        '2026-04-06 08:00:00', '2026-04-08 18:00:00', 'upcoming', NOW());

-- Sample Candidates for Election ID 2 (Student Council Election 2026)
INSERT IGNORE INTO candidates (name, party, bio, election_id, created_at)
VALUES ('Alice Smith', 'Science Club Party', 'Passionate about organizing more tech events.', 2, NOW());

INSERT IGNORE INTO candidates (name, party, bio, election_id, created_at)
VALUES ('Bob Johnson', 'Sports Initiative', 'Dedicated to funding intramural sports leagues.', 2, NOW());

INSERT IGNORE INTO candidates (name, party, bio, election_id, created_at)
VALUES ('Charlie Davis', 'Arts Coalition', 'Aiming to bring back the annual talent show.', 2, NOW());

-- Candidates for General Election 2025 (Election ID 1)
INSERT IGNORE INTO candidates (name, party, bio, election_id, created_at)
VALUES ('Sarah Connor', 'Resistance Party', 'Fighting for a better future for all citizens.', 1, NOW());

INSERT IGNORE INTO candidates (name, party, bio, election_id, created_at)
VALUES ('John Doe', 'Progressive Front', 'Ensuring equal rights and opportunities.', 1, NOW());

-- New Election: City Council Election (ID 3)
INSERT IGNORE INTO elections (title, description, start_time, end_time, status, created_at)
VALUES ('City Council Election 2025',
        'Election for local city council representatives',
        '2025-05-01 00:00:00', '2025-05-31 23:59:59', 'active', NOW());

-- Sample Candidates for Election ID 3 (City Council Election)
INSERT IGNORE INTO candidates (name, party, bio, election_id, created_at)
VALUES ('Emily Chen', 'Green Earth Coalition', 'Focusing on sustainable urban development.', 3, NOW());

INSERT IGNORE INTO candidates (name, party, bio, election_id, created_at)
VALUES ('Michael Brown', 'Business Alliance', 'Promoting local business and economic growth.', 3, NOW());

-- Sample Voters (Password is Admin@123)
INSERT IGNORE INTO users (name, email, password, role, created_at)
VALUES ('ravi', 'ravi@gmail.com',
        '123456',
        'voter', NOW());

INSERT IGNORE INTO users (name, email, password, role, created_at)
VALUES ('sai', 'sai@gmail.com',
        '123456',
        'voter', NOW());
