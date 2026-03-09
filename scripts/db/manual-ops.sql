SHOW TABLES;

SELECT COUNT(*) AS user_count FROM sys_user;
SELECT COUNT(*) AS textbook_count FROM textbook;
SELECT COUNT(*) AS order_count FROM orders;
SELECT COUNT(*) AS message_count FROM message;
SELECT COUNT(*) AS announcement_count FROM announcement;

SELECT id, username, role, audit_status, enabled
FROM sys_user
ORDER BY id DESC;

SELECT id, name, price, quantity, status, seller_id
FROM textbook
ORDER BY id DESC;

SELECT id, order_no, buyer_id, seller_id, total_amount, status
FROM orders
ORDER BY id DESC;

SELECT id, sender_id, receiver_id, LEFT(content, 50) AS preview, is_read
FROM message
ORDER BY id DESC;

UPDATE sys_user
SET enabled = 0
WHERE username = 'student_demo';

UPDATE textbook
SET status = 'APPROVED', quantity = 10
WHERE id = 1;

DELETE FROM message
WHERE id = 1;
