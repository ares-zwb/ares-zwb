SELECT COUNT(*) AS total FROM textbook WHERE name LIKE '标准教材-%';
SELECT `condition`, COUNT(*) AS cnt FROM textbook WHERE name LIKE '标准教材-%' GROUP BY `condition` ORDER BY cnt DESC;
SELECT id,name,author,publisher,isbn,category,`condition`,price,quantity,status,seller_id FROM textbook WHERE name LIKE '标准教材-%' ORDER BY id DESC LIMIT 5;
