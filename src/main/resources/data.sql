INSERT INTO users (username, password, phone, role, status, create_time)
SELECT 'admin', '123456', '13800138000', 'ADMIN', 1, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (username, password, phone, role, status, create_time)
SELECT 'user', '123456', '13900139000', 'USER', 1, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'user');

INSERT INTO equipment (name, description, fee, total_quantity, lab_name, model, status_desc, status, create_time)
SELECT '显微镜', '高分辨率科研显微镜', 20.00, 3, '生物实验室', 'MX-100', '空闲', 1, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM equipment WHERE name = '显微镜');

INSERT INTO equipment (name, description, fee, total_quantity, lab_name, model, status_desc, status, create_time)
SELECT '超声波清洗器', '实验室通用清洗设备', 15.00, 2, '化学实验室', 'US-200', '空闲', 1, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM equipment WHERE name = '超声波清洗器');
