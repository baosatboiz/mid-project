INSERT INTO categories (category_id, name) VALUES
    ('cat_shoes_04', 'Women'),
    ('cat_shoes_05', 'Kids'),
    ('cat_shoes_06', 'Sale')
ON CONFLICT (category_id) DO NOTHING;

INSERT INTO products (product_id, name, description, price, stock, is_deleted, category_id) VALUES
    -- Women
    ('prod_shoe_09', 'NMD_W1 WOMEN', 'Designed with women in mind, offering ultimate comfort and sleek styling.', 150.00, 100, false, 'cat_shoes_04'),
    ('prod_shoe_10', 'PUREBOOST 22 WOMEN', 'Daily running shoes made with recycled materials and a responsive Boost midsole.', 130.00, 150, false, 'cat_shoes_04'),
    -- Kids
    ('prod_shoe_11', 'SUPERSTAR KIDS', 'The iconic shell-toe shoe, scaled down for the next generation of creators.', 80.00, 200, false, 'cat_shoes_05'),
    ('prod_shoe_12', 'STAN SMITH KIDS', 'Classic tennis style updated with elastic laces for easy on and off.', 70.00, 180, false, 'cat_shoes_05'),
    -- Sale
    ('prod_shoe_13', 'X_PLRPHASE SALE', 'Push your boundaries in these shoes featuring hybrid Bounce and BOOST cushioning. Now on sale.', 90.00, 50, false, 'cat_shoes_06'),
    ('prod_shoe_14', 'ULTRABOOST 22 SALE', 'Last season''s top-tier running shoe at an unbeatable price.', 120.00, 30, false, 'cat_shoes_06')
ON CONFLICT (product_id) DO NOTHING;

INSERT INTO product_images (product_id, image_url) VALUES
    ('prod_shoe_09', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/01f05ad22fd94acab88a1b5501b899ef_9366/NMD_W1_Shoes_White_IE4769_01_standard.jpg'),
    ('prod_shoe_10', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/2989b53298c04ec5afd3af42010887df_9366/Pureboost_22_Shoes_Black_HQ1472_01_standard.jpg'),
    ('prod_shoe_11', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/00db1bb50f754fc3a01ead8300ea901a_9366/Superstar_Shoes_White_C77154_01_standard.jpg'),
    ('prod_shoe_12', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/94747683ca5444ca9e9fa71500bb43c6_9366/Stan_Smith_Shoes_White_M20605_01_standard.jpg'),
    ('prod_shoe_13', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/586c07ab237542d1acfe5cf19bf2e3d3_9366/X_PLR_Phase_Shoes_Grey_IG4768_01_standard.jpg'),
    ('prod_shoe_14', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/fbaf991a78bc4896a3e9ad7800abcec6_9366/Ultraboost_22_Shoes_Black_GZ0127_01_standard.jpg');
