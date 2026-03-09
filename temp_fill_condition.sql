UPDATE textbook
SET `condition` = ELT(((CAST(RIGHT(name,3) AS UNSIGNED) - 1) % 5) + 1, '全新', '九五新', '九成新', '八五新', '八成新')
WHERE name LIKE '标准教材-%';

SELECT `condition`, COUNT(*) AS cnt
FROM textbook
WHERE name LIKE '标准教材-%'
GROUP BY `condition`
ORDER BY cnt DESC;
