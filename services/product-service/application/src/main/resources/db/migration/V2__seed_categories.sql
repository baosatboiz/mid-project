INSERT INTO categories (category_id, name) VALUES
    ('cat_01', 'Laptops'),
    ('cat_02', 'Smartphones'),
    ('cat_03', 'Accessories')
ON CONFLICT (category_id) DO NOTHING;
