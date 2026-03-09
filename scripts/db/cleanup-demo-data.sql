SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM audit_log
WHERE user_id IN (
    SELECT id FROM sys_user WHERE username IN ('admin', 'merchant_demo', 'student_demo')
);

DELETE FROM message
WHERE sender_id IN (
    SELECT id FROM sys_user WHERE username IN ('admin', 'merchant_demo', 'student_demo')
)
   OR receiver_id IN (
    SELECT id FROM sys_user WHERE username IN ('admin', 'merchant_demo', 'student_demo')
);

DELETE FROM order_item
WHERE order_id IN (
    SELECT id FROM orders
    WHERE buyer_id IN (
        SELECT id FROM sys_user WHERE username IN ('admin', 'merchant_demo', 'student_demo')
    )
       OR seller_id IN (
        SELECT id FROM sys_user WHERE username IN ('admin', 'merchant_demo', 'student_demo')
    )
);

DELETE FROM orders
WHERE buyer_id IN (
    SELECT id FROM sys_user WHERE username IN ('admin', 'merchant_demo', 'student_demo')
)
   OR seller_id IN (
    SELECT id FROM sys_user WHERE username IN ('admin', 'merchant_demo', 'student_demo')
);

DELETE FROM textbook
WHERE seller_id IN (
    SELECT id FROM sys_user WHERE username IN ('merchant_demo', 'student_demo')
);

DELETE FROM store
WHERE merchant_id IN (
    SELECT id FROM sys_user WHERE username = 'merchant_demo'
);

DELETE FROM announcement
WHERE title IN ('平台试运行通知', '交易安全提醒');

DELETE FROM sys_user
WHERE username IN ('merchant_demo', 'student_demo');

SET FOREIGN_KEY_CHECKS = 1;
