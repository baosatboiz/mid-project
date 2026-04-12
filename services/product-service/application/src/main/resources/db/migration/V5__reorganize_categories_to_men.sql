UPDATE categories SET name = 'Men' WHERE category_id = 'cat_shoes_01';
UPDATE products SET category_id = 'cat_shoes_01' WHERE category_id IN ('cat_shoes_02', 'cat_shoes_03');
