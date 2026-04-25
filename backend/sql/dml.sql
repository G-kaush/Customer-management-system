USE customer_management;

INSERT INTO countries (name)
VALUES ('Sri Lanka'), ('India'), ('Singapore')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO cities (name)
VALUES ('Colombo'), ('Kandy'), ('Galle'), ('Chennai'), ('Singapore')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO customers (name, date_of_birth, nic_number)
VALUES
    ('Kamal Perera', '1988-03-11', '881111111V'),
    ('Nimali Silva', '1992-07-21', '922222222V')
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    date_of_birth = VALUES(date_of_birth);

INSERT INTO customer_mobiles (mobile_number, customer_id)
SELECT '0771234567', c.id FROM customers c WHERE c.nic_number = '881111111V'
AND NOT EXISTS (
    SELECT 1 FROM customer_mobiles m WHERE m.mobile_number = '0771234567' AND m.customer_id = c.id
);

INSERT INTO customer_addresses (address_line_1, address_line_2, city_id, country_id, customer_id)
SELECT
    'No 10, Main Street',
    'Pettah',
    ci.id,
    co.id,
    cu.id
FROM customers cu
JOIN cities ci ON ci.name = 'Colombo'
JOIN countries co ON co.name = 'Sri Lanka'
WHERE cu.nic_number = '881111111V'
AND NOT EXISTS (
    SELECT 1 FROM customer_addresses a WHERE a.customer_id = cu.id AND a.address_line_1 = 'No 10, Main Street'
);
