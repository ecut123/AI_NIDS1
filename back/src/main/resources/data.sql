CREATE TABLE IF NOT EXISTS user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(100) UNIQUE,
  password VARCHAR(100),
  role VARCHAR(50)
);

INSERT INTO user(username, password, role)
SELECT 'admin', '123456', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = 'admin');