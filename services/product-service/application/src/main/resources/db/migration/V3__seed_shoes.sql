INSERT INTO categories (category_id, name) VALUES
    ('cat_shoes_01', 'Running Shoes'),
    ('cat_shoes_02', 'Lifestyle'),
    ('cat_shoes_03', 'Athletics')
ON CONFLICT (category_id) DO NOTHING;

INSERT INTO products (product_id, name, description, price, stock, is_deleted, category_id) VALUES
    ('prod_shoe_01', 'ULTRABOOST LIGHT RUNNING', 'Experience epic energy with the new Ultraboost Light, our lightest ever. The magic lies in the Light BOOST midsole.', 190.00, 150, false, 'cat_shoes_01'),
    ('prod_shoe_02', 'NMD_R1 V3', 'These NMD shoes continue to build on the franchise''s legacy with futuristic tech and modern details.', 160.00, 200, false, 'cat_shoes_02'),
    ('prod_shoe_03', 'SAMBA CLASSIC', 'Born on the pitch, the Samba is a timeless icon of street style. This silhouette stays true to its legacy with a low-profile soft leather upper.', 100.00, 50, false, 'cat_shoes_02'),
    ('prod_shoe_04', 'ADIZERO BOSTON 12', 'The Adizero Boston 12 are built for mid to long-distance running. They bring a race-day feel to training with a propulsive feel.', 160.00, 80, false, 'cat_shoes_01'),
    ('prod_shoe_05', 'FORUM LOW MENS', 'More than just a shoe, it''s a statement. The adidas Forum hit the scene in ''84 and gained major love on both the hardwood and in the music biz.', 110.00, 100, false, 'cat_shoes_02'),
    ('prod_shoe_06', 'SUPERNOVA STRIDE', 'Whether you''re running your first mile or your first marathon, Supernova is designed for comfort.', 110.00, 120, false, 'cat_shoes_01'),
    ('prod_shoe_07', 'TERREX FREE HIKER 2', 'Hiking has never felt better. Every ingredient in these shoes aims to bring comfort on long distance hikes.', 220.00, 30, false, 'cat_shoes_03'),
    ('prod_shoe_08', 'TRAE UNLIMITED', 'Trae Young plays to his own beat. His signature adidas basketball shoes feature a low cut and a Bounce midsole that responds to your every move.', 95.00, 75, false, 'cat_shoes_03')
ON CONFLICT (product_id) DO NOTHING;

INSERT INTO product_images (product_id, image_url) VALUES
    ('prod_shoe_01', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/254ba5daaa85458593a6ad10eafb54e7_9366/Ultraboost_Light_Running_Shoes_Black_HQ6339_01_standard.jpg'),
    ('prod_shoe_02', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/f4bbdb5d2e054ee4a408aec00109ba47_9366/NMD_R1_V3_Shoes_White_HP2910_01_standard.jpg'),
    ('prod_shoe_03', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/1a5323924f0a4428800ba8b100bbbedc_9366/Samba_Classic_Shoes_White_034563_01_standard.jpg'),
    ('prod_shoe_04', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/434b9d0dc823485d95e09fbee4ab3d5f_9366/Adizero_Boston_12_Running_Shoes_White_HP9705_01_standard.jpg'),
    ('prod_shoe_05', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/d405b63fa2e646279f0f9b69b6113b2c_9366/Forum_Low_Shoes_White_FY7756_01_standard.jpg'),
    ('prod_shoe_06', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/25ad75775c744dbbba58de599d1fa98a_9366/Supernova_Stride_Running_Shoes_Black_IG8309_01_standard.jpg'),
    ('prod_shoe_07', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/2b7a86f1e8e24dcbb6e1aede00f51d56_9366/Terrex_Free_Hiker_2.0_GORE-TEX_Hiking_Shoes_Black_HQ8394_01_standard.jpg'),
    ('prod_shoe_08', 'https://assets.adidas.com/images/h_840,f_auto,q_auto,fl_lossy,c_fill,g_auto/e2ab5cc469274296bda9a6914b3014c4_9366/Trae_Unlimited_Basketball_Shoes_Grey_IF5614_01_standard.jpg');
