-- ============================================================
-- FoodMarket_BE - Database Initialization Script (MySQL)
-- Robust & Enriched Version (15 products/shop + Detailed Blogs)
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;

-- 1. ROLES
INSERT INTO roles (name, description) VALUES
                                          ('ADMIN', 'System administrator'),
                                          ('BUYER', 'Regular customer'),
                                          ('SHOP_OWNER', 'Shop owner / Seller'),
                                          ('SHIPPER', 'Shipment personnel')
    ON DUPLICATE KEY UPDATE description=VALUES(description);

SET @admin_role_id = (SELECT id FROM roles WHERE name = 'ADMIN');
SET @buyer_role_id = (SELECT id FROM roles WHERE name = 'BUYER');
SET @shop_role_id = (SELECT id FROM roles WHERE name = 'SHOP_OWNER');
SET @shipper_role_id = (SELECT id FROM roles WHERE name = 'SHIPPER');

-- 2. CATEGORIES
INSERT INTO categories (name, description) VALUES
                                               ('Rau củ', 'Các loại rau xanh, củ quả tươi sạch'),
                                               ('Trái cây', 'Trái cây nội và ngoại nhập tươi ngon'),
                                               ('Thịt cá', 'Thực phẩm tươi sống chất lượng cao')
    ON DUPLICATE KEY UPDATE description=VALUES(description);

SET @cat_rau_cu = (SELECT category_id FROM categories WHERE name = 'Rau củ');
SET @cat_trai_cay = (SELECT category_id FROM categories WHERE name = 'Trái cây');
SET @cat_thit_ca = (SELECT category_id FROM categories WHERE name = 'Thịt cá');

-- 3. USERS
-- Admin
INSERT INTO users (email, password, role_id, status, full_name, phone_number, address)
VALUES ('admin@foodmarket.com', '$2a$12$lU/EpH6mhkL4ERuMRO2cjeeT1CPHxqAyDHGwnDctIWzojS6k/oG/K', @admin_role_id, 'ACTIVE', 'Hệ Thống Admin', '0900000000', 'Quận 1, TP.HCM')
    ON DUPLICATE KEY UPDATE email=email;
SET @admin_id = (SELECT id FROM users WHERE email = 'admin@foodmarket.com');

-- BUYER
INSERT INTO users (email, password, role_id, status, full_name, phone_number, address, description, rating_average, bank_name, bank_account, bank_account_holder)
VALUES ('buyer1@gmail.com', '$2a$12$lU/EpH6mhkL4ERuMRO2cjeeT1CPHxqAyDHGwnDctIWzojS6k/oG/K', @buyer_role_id, 'ACTIVE', 'Nguyễn Văn Người Mua', '0911111111', '88 Song Hành, An Phú, Quận 2, Thành phố Hồ Chí Minh', 'Khách hàng thân thiết', 5.0, 'VietinBank', '101888888888', 'NGUYEN VAN NGUOI MUA')
    ON DUPLICATE KEY UPDATE email=email;
SET @buyer1_id = (SELECT id FROM users WHERE email = 'buyer1@gmail.com');

-- SHIPPER
INSERT INTO users (email, password, role_id, status, full_name, phone_number, address, description, rating_average, license, vehicle_number, license_image_url, vehicle_doc_image_url)
VALUES ('shipper1@gmail.com', '$2a$12$lU/EpH6mhkL4ERuMRO2cjeeT1CPHxqAyDHGwnDctIWzojS6k/oG/K', @shipper_role_id, 'ACTIVE', 'Trần Văn Giao Hàng', '0922222222', '15 Lê Lợi, Bến Nghé, Quận 1, Thành phố Hồ Chí Minh', 'Shipper nhiệt tình chuyên nghiệp', 4.8, 'A1-99999999', '59-X1 123.45', 'https://placehold.co/600x400?text=License-Image', 'https://placehold.co/600x400?text=Vehicle-Doc')
    ON DUPLICATE KEY UPDATE email=email;
SET @shipper1_id = (SELECT id FROM users WHERE email = 'shipper1@gmail.com');

-- SHOP 1
INSERT INTO users (email, password, role_id, status, full_name, phone_number, address, shop_name, logo_url, description, rating_average, bank_name, bank_account, bank_account_holder, achievement)
VALUES ('shop1@gmail.com', '$2a$12$lU/EpH6mhkL4ERuMRO2cjeeT1CPHxqAyDHGwnDctIWzojS6k/oG/K', @shop_role_id, 'ACTIVE', 'Lệ Thị Chủ Shop 1', '0933333333', '1 Công Trường Lam Sơn, Bến Nghé, Quận 1, Thành phố Hồ Chí Minh', 'Nông Sản Sạch HCM', 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=200&h=200&fit=crop', 'Chuyên thực phẩm organic.', 4.9, 'Vietcombank', '0071000123456', 'LE THI CHU SHOP 1', 'Hạt Giống Vàng')
    ON DUPLICATE KEY UPDATE email=email;
SET @shop1_id = (SELECT id FROM users WHERE email = 'shop1@gmail.com');

-- SHOP 2
INSERT INTO users (email, password, role_id, status, full_name, phone_number, address, shop_name, logo_url, description, rating_average, bank_name, bank_account, bank_account_holder, achievement)
VALUES ('shop2@gmail.com', '$2a$12$lU/EpH6mhkL4ERuMRO2cjeeT1CPHxqAyDHGwnDctIWzojS6k/oG/K', @shop_role_id, 'ACTIVE', 'Phạm Văn Chủ Shop 2', '0944444444', '101 Tôn Dật Tiên, Tân Phú, Quận 7, Thành phố Hồ Chí Minh', 'Thực Phẩm Tươi Sống Q7', 'https://images.unsplash.com/photo-1488459711616-24745375c507?w=200&h=200&fit=crop', 'Chuyên thực phẩm tươi sống tại Q7.', 4.7, 'Techcombank', '19034567890123', 'PHAM VAN CHU SHOP 2', 'Nông Dân Tinh Hoa')
    ON DUPLICATE KEY UPDATE email=email;
SET @shop2_id = (SELECT id FROM users WHERE email = 'shop2@gmail.com');

-- 4. WALLETS
INSERT IGNORE INTO wallets (shipper_id, status, total_balance, frozen_balance, total_revenue_all_time, total_withdrawn, commission_wallet, type)
VALUES (@shipper1_id, 'ACTIVE', 0, 0, 0, 0, 0, 'SHIPPER');

INSERT IGNORE INTO wallets (shop_id, status, total_balance, frozen_balance, total_revenue_all_time, total_withdrawn, commission_wallet, type)
VALUES (@shop1_id, 'ACTIVE', 0, 0, 0, 0, 0, 'SHOP');

INSERT IGNORE INTO wallets (shop_id, status, total_balance, frozen_balance, total_revenue_all_time, total_withdrawn, commission_wallet, type)
VALUES (@shop2_id, 'ACTIVE', 0, 0, 0, 0, 0, 'SHOP');

-- 5. PRODUCTS (15 per Shop)
-- SHOP 1 (Q1)
INSERT INTO products (shop_owner_id, category_id, product_name, unit, selling_price, stock_quantity, description, status, image_url) VALUES
-- Rau củ
(@shop1_id, @cat_rau_cu, 'Cà rốt Đà Lạt', 'kg', 25000, 100, 'Tươi sạch', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916721/brands/uj1eoinkwvthfjvtpvpq.jpg'),
(@shop1_id, @cat_rau_cu, 'Khoai tây vàng', 'kg', 30000, 80, 'Dẻo ngon', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916676/brands/bmgnazybi0rro8bnxhwp.jpg'),
(@shop1_id, @cat_rau_cu, 'Bông cải xanh', 'g', 15000, 50, 'Organics', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916637/brands/ydpaytovqs8e05gix3wh.jpg'),
(@shop1_id, @cat_rau_cu, 'Xà lách mỡ', 'g', 10000, 60, 'Giòn sạch', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916585/brands/ojx1comtiw3wbpq4rlzy.jpg'),
(@shop1_id, @cat_rau_cu, 'Cà chua bi', 'kg', 45000, 40, 'Ngọt lịm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916530/brands/xjiiaehe5evwybwhmpmu.jpg'),
-- Trái cây
(@shop1_id, @cat_trai_cay, 'Táo Envy', 'kg', 120000, 30, 'Giòn ngọt', 'AVAILABLE', 'https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=600&h=400&fit=crop'),
(@shop1_id, @cat_trai_cay, 'Cam sành Tiền Giang', 'kg', 35000, 150, 'Mọng nước', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916481/brands/s5ld5232nl4s4fwczawr.jpg'),
(@shop1_id, @cat_trai_cay, 'Chuối sứ chín', 'nải', 25000, 20, 'Ngọt thơm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916917/brands/n8ykdyjv59yavetdoj2l.jpg'),
(@shop1_id, @cat_trai_cay, 'Nho đen Mỹ', 'kg', 180000, 15, 'Không hạt', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916419/brands/zdz1hvl9hcx6yyaq1wq3.jpg'),
(@shop1_id, @cat_trai_cay, 'Xoài cát Hòa Lộc', 'kg', 85000, 25, 'Thơm lừng', 'AVAILABLE', 'https://images.unsplash.com/photo-1553279768-865429fa0078?w=600&h=400&fit=crop'),
-- Thịt cá
(@shop1_id, @cat_thit_ca, 'Thịt ba rọi heo', 'kg', 150000, 20, 'Tươi sống', 'AVAILABLE', 'https://images.unsplash.com/photo-1602470520998-f4a52199a3d6?w=600&h=400&fit=crop'),
(@shop1_id, @cat_thit_ca, 'Thăn bò Úc', 'kg', 350000, 10, 'Mềm ngọt', 'AVAILABLE', 'https://images.unsplash.com/photo-1551028150-64b9f398f678?w=600&h=400&fit=crop'),
(@shop1_id, @cat_thit_ca, 'Cá điêu hồng', 'con', 65000, 15, 'Làm sạch', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916148/brands/nhygvfa0gb9vwy9reuhr.jpg'),
(@shop1_id, @cat_thit_ca, 'Cá hồi tươi', 'g', 55000, 12, 'Dinh dưỡng', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916879/brands/ttwkv7dzytw0abzdggi5.png'),
(@shop1_id, @cat_thit_ca, 'Tôm sú loại 1', 'kg', 280000, 8, 'Chắc thịt', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916806/brands/yhbmbcqm9cg5g9qczk3g.jpg');

-- SHOP 2 (Q7)
INSERT INTO products (shop_owner_id, category_id, product_name, unit, selling_price, stock_quantity, description, status, image_url) VALUES
-- Rau củ
(@shop2_id, @cat_rau_cu, 'Khổ qua rừng', 'kg', 60000, 30, 'Thảo dược', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917532/brands/bunyecwuf7p85igsdpqo.jpg'),
(@shop2_id, @cat_rau_cu, 'Bầu sao non', 'kg', 18000, 50, 'Ngọt thanh', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917494/brands/anwlmqofgtfhv2sz3fuc.jpg'),
(@shop2_id, @cat_rau_cu, 'Bí đỏ hồ lô', 'kg', 22000, 40, 'Bùi thơm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917463/brands/xjz74sedvolg7woxywpo.jpg'),
(@shop2_id, @cat_rau_cu, 'Dưa leo sạch', 'kg', 15000, 100, 'Giòn mát', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917431/brands/yif2icgotbydg5qvzvbf.jpg'),
(@shop2_id, @cat_rau_cu, 'Đậu bắp tươi', 'kg', 20000, 60, 'Xanh mướt', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917403/brands/julxwllwivzxf4r9d0ku.jpg'),
-- Trái cây
(@shop2_id, @cat_trai_cay, 'Dưa hấu đỏ', 'kg', 12000, 200, 'Mọng nước', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917373/brands/h0mivuwgipa6hssaawfi.jpg'),
(@shop2_id, @cat_trai_cay, 'Bưởi da xanh', 'kg', 65000, 50, 'Ngọt thanh', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917344/brands/c2i9gkbkl8vx7iwulwsz.png'),
(@shop2_id, @cat_trai_cay, 'Thanh long đỏ', 'kg', 35000, 80, 'Bổ dưỡng', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917308/brands/dfm7lmlxne7nztndgk0m.jpg'),
(@shop2_id, @cat_trai_cay, 'Sầu riêng Ri6', 'kg', 150000, 30, 'Cơm vàng', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917281/brands/fhlxpd2nemudrn156fbs.webp'),
(@shop2_id, @cat_trai_cay, 'Măng cụt thơm', 'kg', 95000, 40, 'Đặc sản', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917246/brands/gvi73goevqbpamiaciey.jpg'),
-- Thịt cá
(@shop2_id, @cat_thit_ca, 'Ức gà phi lê', 'kg', 95000, 40, 'Clean Food', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917212/brands/kpxchfs1mlijrxc80n8p.jpg'),
(@shop2_id, @cat_thit_ca, 'Đùi gà góc tư', 'kg', 75000, 60, 'Dày thịt', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917185/brands/pxh0igd1ebaco3mo5p7e.jpg'),
(@shop2_id, @cat_thit_ca, 'Cá thu cắt khúc', 'kg', 250000, 15, 'Tươi ngon', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917144/brands/la3bkxxl0xgyega5arxt.jpg'),
(@shop2_id, @cat_thit_ca, 'Cá lóc đồng', 'kg', 90000, 25, 'Thơm ngọt', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917113/brands/x1obmjdesbevaxhndwhw.jpg'),
(@shop2_id, @cat_thit_ca, 'Mực ống tươi', 'kg', 320000, 10, 'Dày cơm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917037/brands/lycl1oiaf0pkwftiqezw.jpg');

-- 6. BUILD COMBOS
INSERT INTO build_combos (shop_owner_id, combo_name, discount_price, description, type, region, meal_type) VALUES
                                                                                                               (@shop1_id, 'Combo Salad Sức Khỏe', 65000, 'Rau củ tươi bữa sáng organics', 'Available', 'MIEN_NAM', 'BREAKFAST'),
                                                                                                               (@shop1_id, 'Combo Bữa Trưa Gia Đình', 250000, 'Thịt heo, bông cải và khoai tây', 'Available', 'MIEN_NAM', 'LUNCH'),
                                                                                                               (@shop2_id, 'Combo Giải Nhiệt Mùa Hè', 140000, 'Dưa hấu và dưa leo mát lạnh', 'Available', 'MIEN_NAM', 'SNACK'),
                                                                                                               (@shop2_id, 'Combo Lẩu Miền Tây', 300000, 'Cá lóc, khổ qua và đùi gà', 'Available', 'MIEN_NAM', 'DINNER');

SET @combo1_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Salad Sức Khỏe');
SET @combo2_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Bữa Trưa Gia Đình');
SET @combo1_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Giải Nhiệt Mùa Hè');
SET @combo2_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Lẩu Miền Tây');

-- 7. PRODUCT COMBOS
INSERT INTO product_combo (combo_id, product_id, quantity, price) VALUES
                                                                      (@combo1_s1, (SELECT product_id FROM products WHERE product_name = 'Cà rốt Đà Lạt' AND shop_owner_id = @shop1_id), 1, 20000),
                                                                      (@combo1_s1, (SELECT product_id FROM products WHERE product_name = 'Bông cải xanh' AND shop_owner_id = @shop1_id), 2, 25000),
                                                                      (@combo2_s1, (SELECT product_id FROM products WHERE product_name = 'Thịt ba rọi heo' AND shop_owner_id = @shop1_id), 1, 140000),
                                                                      (@combo2_s1, (SELECT product_id FROM products WHERE product_name = 'Khoai tây vàng' AND shop_owner_id = @shop1_id), 2, 50000),
                                                                      (@combo1_s2, (SELECT product_id FROM products WHERE product_name = 'Dưa hấu đỏ' AND shop_owner_id = @shop2_id), 1, 10000),
                                                                      (@combo1_s2, (SELECT product_id FROM products WHERE product_name = 'Dưa leo sạch' AND shop_owner_id = @shop2_id), 2, 25000),
                                                                      (@combo2_s2, (SELECT product_id FROM products WHERE product_name = 'Khổ qua rừng' AND shop_owner_id = @shop2_id), 1, 55000),
                                                                      (@combo2_s2, (SELECT product_id FROM products WHERE product_name = 'Cá lóc đồng' AND shop_owner_id = @shop2_id), 1, 85000);

-- 8. BLOGS (Enriched Content)
INSERT INTO blogs (admin_id, title, content, picture_url, status, category, create_at) VALUES
                                                                                           (@admin_id, 'Mẹo chọn rau quả tươi ngon không hóa chất',
                                                                                            'Việc lựa chọn thực phẩm sạch là ưu tiên hàng đầu của mọi gia đình. Hãy chú ý các đặc điểm sau: \n1. Màu sắc tự nhiên, không quá bóng bẩy.\n2. Cầm chắc tay, không bị mềm nhũn.\n3. Rau lá nên có lỗ sâu nhỏ - chứng tỏ ít thuốc bảo vệ thực vật.\nHãy cùng FoodMarket bảo vệ sức khỏe gia đình bạn!',
                                                                                            'https://images.unsplash.com/photo-1542838132-92c53300491e?w=800&h=400&fit=crop', 'PUBLISHED', 'Kiến thức', NOW()),

                                                                                           (@admin_id, 'Lợi ích bất ngờ của chế độ ăn Organic',
                                                                                            'Ăn uống thực phẩm hữu cơ không chỉ giúp cơ thể nạp ít độc tố hơn mà còn tăng cường hương vị tự nhiên của món ăn. \nThực phẩm Organic giàu chất chống oxy hóa và vitamin hơn hẳn các loại thông thường.\nTại FoodMarket, chúng tôi kiểm soát chặt chẽ nguồn gốc từng bó rau, nải chuối đến tay bạn.',
                                                                                            'https://images.unsplash.com/photo-1518977676601-b53f02ac6d5d?w=800&h=400&fit=crop', 'PUBLISHED', 'Sức khỏe', NOW()),

                                                                                           (@admin_id, 'Đặc sản trái cây miền Tây mùa hè',
                                                                                            'Mùa hè là thời điểm vàng của các loại trái cây Nam Bộ. Sầu riêng Ri6 cơm vàng hạt lép, Măng cụt Lái Thiêu ngọt thanh hay Dưa hấu Long An mọng nước đang chờ đón bạn.\nĐừng bỏ lỡ các đợt khuyến mãi combo trái cây giải nhiệt tại các shop trên sàn chúng tôi!',
                                                                                            'https://images.unsplash.com/photo-1481349518771-20055b2a7b24?w=800&h=400&fit=crop', 'PUBLISHED', 'Tin tức', NOW());

SET FOREIGN_KEY_CHECKS = 1;

