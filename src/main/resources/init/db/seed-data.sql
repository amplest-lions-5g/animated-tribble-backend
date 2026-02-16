CREATE TABLE IF NOT EXISTS tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
    due_date DATETIME
);

INSERT INTO tasks (title, description, status, due_date) VALUES
('Complete annual security training', 'Finish the mandatory information security and GDPR awareness modules', 'COMPLETED', '2026-01-15 09:30:00'),
('Submit quarterly performance review', 'Prepare and submit objectives and key results for Q1 review', 'IN_PROGRESS', '2026-01-20 14:00:00'),
('Update service risk register', 'Review and update the departmental risk register with current mitigations', 'IN_PROGRESS', '2026-02-01 10:15:00'),
('Prepare briefing for minister', 'Draft submission paper on proposed policy changes for ministerial approval', 'PENDING', '2026-02-10 16:45:00'),
('Respond to FOI request', 'Gather relevant documents and draft response within the 20 working day deadline', 'PENDING', '2026-02-20 11:00:00');
