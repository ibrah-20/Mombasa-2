-- Standalone SQL update for Drink Variety and Pricing
USE drink_distribution;

-- Clear current seed to prevent duplicates/confusion (keep orders integrity if possible)
-- Here we just ensure the drinks are correct.

DELETE FROM stock WHERE branch_name = 'Mombasa';
DELETE FROM drinks;

INSERT INTO drinks (drink_id, drink_name, price) VALUES 
(1, 'Fanta 500ml', 80.00),
(2, 'Fanta 1L', 130.00),
(3, 'Coca Cola 500ml', 80.00),
(4, 'Coca Cola 1L', 130.00),
(5, 'Sprite 500ml', 80.00),
(6, 'Sprite 1L', 130.00);

INSERT INTO stock (branch_name, drink_id, quantity, minimum_threshold) VALUES
('Mombasa', 1, 100, 10),
('Mombasa', 2, 100, 10),
('Mombasa', 3, 100, 10),
('Mombasa', 4, 100, 10),
('Mombasa', 5, 100, 10),
('Mombasa', 6, 100, 10);
