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
(@shop1_id, @cat_thit_ca, 'Tôm sú loại 1', 'kg', 280000, 8, 'Chắc thịt', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773916806/brands/yhbmbcqm9cg5g9qczk3g.jpg'),
-- Rau củ
(@shop1_id, @cat_rau_cu, 'Củ cải trắng', 'kg', 18000, 70, 'Ngọt thanh', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943219/brands/dysl261o6o2bapfwurmf.jpg'),
(@shop1_id, @cat_rau_cu, 'Hành lá', 'g', 8000, 100, 'Tươi xanh', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943193/brands/fzg3tlvbf7kx09nhznxd.jpg'),
(@shop1_id, @cat_rau_cu, 'Rau muống', 'bó', 12000, 90, 'Xanh sạch', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943166/brands/ezrip6hvips9nwmyottf.jpg'),
(@shop1_id, @cat_rau_cu, 'Cải ngọt', 'bó', 15000, 60, 'Tươi non', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943139/brands/mhfnqgigq3xwxivi3r0u.jpg'),
(@shop1_id, @cat_rau_cu, 'Ớt đỏ', 'kg', 50000, 40, 'Cay nồng', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943106/brands/eburdvo8w0tnequetwte.jpg'),

-- Trái cây
(@shop1_id, @cat_trai_cay, 'Dâu tây Đà Lạt', 'kg', 180000, 20, 'Ngọt chua', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943061/brands/qtspypfmdjcxtsbme7xi.jpg'),
(@shop1_id, @cat_trai_cay, 'Lê Hàn Quốc', 'kg', 95000, 25, 'Giòn mát', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943005/brands/bx8sdidhzvxjo6uly8ef.jpg'),
(@shop1_id, @cat_trai_cay, 'Kiwi xanh', 'kg', 140000, 15, 'Vitamin C cao', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773942978/brands/ntd28ddodibkyb5cajrt.jpg'),
(@shop1_id, @cat_trai_cay, 'Ổi ruột đỏ', 'kg', 30000, 50, 'Ngọt thơm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773942953/brands/ohl0lsjzhcq6pmqp4qmu.jpg'),
(@shop1_id, @cat_trai_cay, 'Chanh không hạt', 'kg', 20000, 80, 'Giải nhiệt', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773942918/brands/k0vrcordtjk0w4cjopxe.jpg'),

-- Thịt cá
(@shop1_id, @cat_thit_ca, 'Cá basa phi lê', 'kg', 80000, 40, 'Ít xương', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773942890/brands/cy4t40lvyyy8yziiynx8.jpg'),
(@shop1_id, @cat_thit_ca, 'Sườn non heo', 'kg', 170000, 25, 'Mềm ngon', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773942862/brands/aykldjwijsps6kfxlq9e.jpg'),
(@shop1_id, @cat_thit_ca, 'Thịt gà ta', 'kg', 130000, 20, 'Chắc thịt', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773942830/brands/ehvpuqp0zffupqomdi0k.jpg'),
(@shop1_id, @cat_thit_ca, 'Cá nục tươi', 'kg', 60000, 35, 'Biển sạch', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773942791/brands/c00uclu2vzukzdho6xgv.jpg'),
(@shop1_id, @cat_thit_ca, 'Tôm thẻ', 'kg', 200000, 15, 'Ngọt thịt', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773942739/brands/jbuknh4bniyh7ma4wurj.jpg');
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
(@shop2_id, @cat_thit_ca, 'Mực ống tươi', 'kg', 320000, 10, 'Dày cơm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773917037/brands/lycl1oiaf0pkwftiqezw.jpg'),
-- Rau củ
(@shop2_id, @cat_rau_cu, 'Cải thìa', 'bó', 14000, 80, 'Xanh mát', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943732/brands/e2cs62np0m1fup69b2vq.jpg'),
(@shop2_id, @cat_rau_cu, 'Su su', 'kg', 20000, 60, 'Ngọt nhẹ', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943711/brands/tjr6dujcccbiyqdpr4qk.jpg'),
(@shop2_id, @cat_rau_cu, 'Cà tím', 'kg', 22000, 50, 'Mềm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943685/brands/sn8j7wqbpp6uhtitk5nf.jpg'),
(@shop2_id, @cat_rau_cu, 'Hành tím', 'kg', 45000, 40, 'Thơm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943658/brands/qieeuppupbnypfoenpwg.jpg'),
(@shop2_id, @cat_rau_cu, 'Tỏi ta', 'kg', 90000, 30, 'Đậm vị', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943632/brands/zhw2ww8qghsqscht29xb.jpg'),

-- Trái cây
(@shop2_id, @cat_trai_cay, 'Me chín', 'kg', 25000, 70, 'Chua ngọt', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943605/brands/pxyd2mcdh1ry7egnfeqo.jpg'),
(@shop2_id, @cat_trai_cay, 'Mít Thái', 'kg', 40000, 50, 'Ngọt đậm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943583/brands/p1emuoplmjhmtgmzqeti.jpg'),
(@shop2_id, @cat_trai_cay, 'Nhãn lồng', 'kg', 60000, 40, 'Thơm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943555/brands/zus1nc9sfdpmqi4pn2oy.jpg'),
(@shop2_id, @cat_trai_cay, 'Sapoche', 'kg', 35000, 30, 'Ngọt mềm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943529/brands/xbuoxrabhn2lrutuaivf.jpg'),
(@shop2_id, @cat_trai_cay, 'Dừa xiêm', 'trái', 15000, 100, 'Mát', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943489/brands/srcil6vkp2pv7l4ty4i5.jpg'),

-- Thịt cá
(@shop2_id, @cat_thit_ca, 'Ba rọi bò', 'kg', 320000, 15, 'Mềm', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943458/brands/jdhe4qwxuvva7qjnipox.jpg'),
(@shop2_id, @cat_thit_ca, 'Cá trê', 'kg', 70000, 30, 'Đậm vị', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943433/brands/usaugdxekabtgsr68qhz.jpg'),
(@shop2_id, @cat_thit_ca, 'Cá rô phi', 'kg', 50000, 40, 'Tươi', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943407/brands/nvhcjrgvdev9ka2r2z24.jpg'),
(@shop2_id, @cat_thit_ca, 'Tôm đất', 'kg', 180000, 20, 'Ngọt', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943380/brands/okaxqfeiscsqou6sqogr.jpg'),
(@shop2_id, @cat_thit_ca, 'Mực lá', 'kg', 300000, 10, 'Dày', 'AVAILABLE', 'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773943318/brands/higdske3szxw9tj4ugtd.jpg');

-- 6. BUILD COMBOS
-- SHOP 1
INSERT INTO build_combos (shop_owner_id, combo_name, discount_price, description, type, region, meal_type) VALUES
                                                                                                               (@shop1_id, 'Combo Salad Sức Khỏe', 65000, 'Rau củ tươi bữa sáng organics', 'Available', 'MIEN_NAM', 'BREAKFAST'),
                                                                                                               (@shop1_id, 'Combo Bữa Trưa Gia Đình', 250000, 'Thịt heo, bông cải và khoai tây', 'Available', 'MIEN_NAM', 'LUNCH'),
                                                                                                               (@shop1_id, 'Combo Detox Xanh', 90000, 'Thanh lọc cơ thể', 'Available', 'MIEN_NAM', 'BREAKFAST'),
                                                                                                               (@shop1_id, 'Combo Trái Cây Tươi Mát', 120000, 'Mix trái cây cao cấp', 'Available', 'MIEN_NAM', 'SNACK'),
                                                                                                               (@shop1_id, 'Combo Cơm Nhà Ấm Áp', 270000, 'Bữa cơm gia đình', 'Available', 'MIEN_NAM', 'LUNCH'),
                                                                                                               (@shop1_id, 'Combo Cá Tươi Dinh Dưỡng', 320000, 'Cá và rau sạch', 'Available', 'MIEN_NAM', 'DINNER'),
                                                                                                               (@shop1_id, 'Combo Eat Clean', 150000, 'Ít calo - nhiều chất', 'Available', 'MIEN_NAM', 'BREAKFAST'),
                                                                                                               (@shop1_id, 'Combo Rau Củ Mix', 180000, 'Rau củ đa dạng', 'Available', 'MIEN_NAM', 'LUNCH'),
                                                                                                               (@shop1_id, 'Combo BBQ Tại Gia', 350000, 'Thịt nướng hấp dẫn', 'Available', 'MIEN_NAM', 'DINNER'),
                                                                                                               (@shop1_id, 'Combo Hải Sản Cao Cấp', 400000, 'Tôm cá chất lượng cao', 'Available', 'MIEN_NAM', 'DINNER');

-- SHOP 2
INSERT INTO build_combos (shop_owner_id, combo_name, discount_price, description, type, region, meal_type) VALUES
                                                                                                               (@shop2_id, 'Combo Giải Nhiệt Mùa Hè', 140000, 'Dưa hấu và dưa leo mát lạnh', 'Available', 'MIEN_NAM', 'SNACK'),
                                                                                                               (@shop2_id, 'Combo Lẩu Miền Tây', 300000, 'Cá lóc, khổ qua và đùi gà', 'Available', 'MIEN_NAM', 'DINNER'),
                                                                                                               (@shop2_id, 'Combo Sáng Nhẹ Nhàng', 80000, 'Ăn sáng đơn giản', 'Available', 'MIEN_NAM', 'BREAKFAST'),
                                                                                                               (@shop2_id, 'Combo Trái Cây Nhiệt Đới', 100000, 'Đặc sản miền Nam', 'Available', 'MIEN_NAM', 'SNACK'),
                                                                                                               (@shop2_id, 'Combo Cơm Sinh Viên', 230000, 'Ngon - bổ - rẻ', 'Available', 'MIEN_NAM', 'LUNCH'),
                                                                                                               (@shop2_id, 'Combo Cá Đồng Quê', 300000, 'Cá đồng tươi ngon', 'Available', 'MIEN_NAM', 'DINNER'),
                                                                                                               (@shop2_id, 'Combo Healthy Mỗi Ngày', 140000, 'Ăn sạch sống khỏe', 'Available', 'MIEN_NAM', 'BREAKFAST'),
                                                                                                               (@shop2_id, 'Combo Gia Đình Tiết Kiệm', 170000, 'Tiết kiệm chi phí', 'Available', 'MIEN_NAM', 'LUNCH'),
                                                                                                               (@shop2_id, 'Combo Hải Sản Tươi Sống', 330000, 'Mực tôm tươi', 'Available', 'MIEN_NAM', 'DINNER'),
                                                                                                               (@shop2_id, 'Combo Đặc Sản Miền Tây', 390000, 'Tinh hoa ẩm thực', 'Available', 'MIEN_NAM', 'DINNER');SET @combo3_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo S1 3');
-- =========================
-- SHOP 1
-- =========================
SET @combo1_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Salad Sức Khỏe');
SET @combo2_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Bữa Trưa Gia Đình');
SET @combo3_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Detox Xanh');
SET @combo4_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Trái Cây Tươi Mát');
SET @combo5_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Cơm Nhà Ấm Áp');
SET @combo6_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Cá Tươi Dinh Dưỡng');
SET @combo7_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Eat Clean');
SET @combo8_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Rau Củ Mix');
SET @combo9_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo BBQ Tại Gia');
SET @combo10_s1 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Hải Sản Cao Cấp');

-- =========================
-- SHOP 2
-- =========================
SET @combo1_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Giải Nhiệt Mùa Hè');
SET @combo2_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Lẩu Miền Tây');
SET @combo3_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Sáng Nhẹ Nhàng');
SET @combo4_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Trái Cây Nhiệt Đới');
SET @combo5_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Cơm Sinh Viên');
SET @combo6_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Cá Đồng Quê');
SET @combo7_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Healthy Mỗi Ngày');
SET @combo8_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Gia Đình Tiết Kiệm');
SET @combo9_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Hải Sản Tươi Sống');
SET @combo10_s2 = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo Đặc Sản Miền Tây');
-- 7. PRODUCT COMBOS
INSERT INTO product_combo (combo_id, product_id, quantity, price) VALUES

-- =========================
-- SHOP 1 (Mỗi combo 3-5 món)
-- =========================

-- Combo Detox Xanh
(@combo3_s1, (SELECT product_id FROM products WHERE product_name = 'Cà rốt Đà Lạt' AND shop_owner_id = @shop1_id), 1, 20000),
(@combo3_s1, (SELECT product_id FROM products WHERE product_name = 'Xà lách mỡ' AND shop_owner_id = @shop1_id), 1, 10000),
(@combo3_s1, (SELECT product_id FROM products WHERE product_name = 'Cà chua bi' AND shop_owner_id = @shop1_id), 1, 15000),

-- Combo Trái Cây Tươi Mát
(@combo4_s1, (SELECT product_id FROM products WHERE product_name = 'Táo Envy' AND shop_owner_id = @shop1_id), 1, 100000),
(@combo4_s1, (SELECT product_id FROM products WHERE product_name = 'Chuối sứ chín' AND shop_owner_id = @shop1_id), 1, 20000),
(@combo4_s1, (SELECT product_id FROM products WHERE product_name = 'Cam sành Tiền Giang' AND shop_owner_id = @shop1_id), 2, 30000),

-- Combo Cơm Nhà Ấm Áp
(@combo5_s1, (SELECT product_id FROM products WHERE product_name = 'Thịt ba rọi heo' AND shop_owner_id = @shop1_id), 1, 140000),
(@combo5_s1, (SELECT product_id FROM products WHERE product_name = 'Cải ngọt' AND shop_owner_id = @shop1_id), 2, 30000),
(@combo5_s1, (SELECT product_id FROM products WHERE product_name = 'Gạo' AND shop_owner_id = @shop1_id LIMIT 1), 1, 50000),

-- Combo Cá Tươi Dinh Dưỡng
(@combo6_s1, (SELECT product_id FROM products WHERE product_name = 'Cá hồi tươi' AND shop_owner_id = @shop1_id), 1, 50000),
(@combo6_s1, (SELECT product_id FROM products WHERE product_name = 'Bông cải xanh' AND shop_owner_id = @shop1_id), 2, 25000),
(@combo6_s1, (SELECT product_id FROM products WHERE product_name = 'Cà rốt Đà Lạt' AND shop_owner_id = @shop1_id), 1, 20000),

-- Combo Eat Clean
(@combo7_s1, (SELECT product_id FROM products WHERE product_name = 'Bông cải xanh' AND shop_owner_id = @shop1_id), 2, 25000),
(@combo7_s1, (SELECT product_id FROM products WHERE product_name = 'Xà lách mỡ' AND shop_owner_id = @shop1_id), 1, 10000),
(@combo7_s1, (SELECT product_id FROM products WHERE product_name = 'Táo Envy' AND shop_owner_id = @shop1_id), 1, 100000),

-- Combo Rau Củ Mix
(@combo8_s1, (SELECT product_id FROM products WHERE product_name = 'Khoai tây vàng' AND shop_owner_id = @shop1_id), 2, 50000),
(@combo8_s1, (SELECT product_id FROM products WHERE product_name = 'Cà rốt Đà Lạt' AND shop_owner_id = @shop1_id), 1, 20000),
(@combo8_s1, (SELECT product_id FROM products WHERE product_name = 'Củ cải trắng' AND shop_owner_id = @shop1_id), 1, 15000),

-- Combo BBQ Tại Gia
(@combo9_s1, (SELECT product_id FROM products WHERE product_name = 'Thăn bò Úc' AND shop_owner_id = @shop1_id), 1, 300000),
(@combo9_s1, (SELECT product_id FROM products WHERE product_name = 'Ớt đỏ' AND shop_owner_id = @shop1_id), 1, 20000),
(@combo9_s1, (SELECT product_id FROM products WHERE product_name = 'Hành lá' AND shop_owner_id = @shop1_id), 1, 10000),

-- Combo Hải Sản Cao Cấp
(@combo10_s1, (SELECT product_id FROM products WHERE product_name = 'Tôm sú loại 1' AND shop_owner_id = @shop1_id), 1, 250000),
(@combo10_s1, (SELECT product_id FROM products WHERE product_name = 'Cá điêu hồng' AND shop_owner_id = @shop1_id), 1, 60000),
(@combo10_s1, (SELECT product_id FROM products WHERE product_name = 'Chanh không hạt' AND shop_owner_id = @shop1_id), 2, 20000),

-- =========================
-- SHOP 2
-- =========================

-- Combo Sáng Nhẹ Nhàng
(@combo3_s2, (SELECT product_id FROM products WHERE product_name = 'Dưa leo sạch' AND shop_owner_id = @shop2_id), 2, 20000),
(@combo3_s2, (SELECT product_id FROM products WHERE product_name = 'Thanh long đỏ' AND shop_owner_id = @shop2_id), 1, 30000),

-- Combo Trái Cây Nhiệt Đới
(@combo4_s2, (SELECT product_id FROM products WHERE product_name = 'Dưa hấu đỏ' AND shop_owner_id = @shop2_id), 1, 10000),
(@combo4_s2, (SELECT product_id FROM products WHERE product_name = 'Bưởi da xanh' AND shop_owner_id = @shop2_id), 1, 50000),
(@combo4_s2, (SELECT product_id FROM products WHERE product_name = 'Thanh long đỏ' AND shop_owner_id = @shop2_id), 1, 30000),

-- Combo Cơm Sinh Viên
(@combo5_s2, (SELECT product_id FROM products WHERE product_name = 'Ức gà phi lê' AND shop_owner_id = @shop2_id), 1, 90000),
(@combo5_s2, (SELECT product_id FROM products WHERE product_name = 'Cải thìa' AND shop_owner_id = @shop2_id), 1, 15000),

-- Combo Cá Đồng Quê
(@combo6_s2, (SELECT product_id FROM products WHERE product_name = 'Cá thu cắt khúc' AND shop_owner_id = @shop2_id), 1, 200000),
(@combo6_s2, (SELECT product_id FROM products WHERE product_name = 'Bầu sao non' AND shop_owner_id = @shop2_id), 1, 15000),
(@combo6_s2, (SELECT product_id FROM products WHERE product_name = 'Hành tím' AND shop_owner_id = @shop2_id), 1, 20000),

-- Combo Healthy
(@combo7_s2, (SELECT product_id FROM products WHERE product_name = 'Đậu bắp tươi' AND shop_owner_id = @shop2_id), 2, 20000),
(@combo7_s2, (SELECT product_id FROM products WHERE product_name = 'Dưa leo sạch' AND shop_owner_id = @shop2_id), 1, 15000),

-- Combo Gia Đình
(@combo8_s2, (SELECT product_id FROM products WHERE product_name = 'Bầu sao non' AND shop_owner_id = @shop2_id), 1, 15000),
(@combo8_s2, (SELECT product_id FROM products WHERE product_name = 'Đùi gà góc tư' AND shop_owner_id = @shop2_id), 1, 70000),

-- Combo Hải Sản
(@combo9_s2, (SELECT product_id FROM products WHERE product_name = 'Mực ống tươi' AND shop_owner_id = @shop2_id), 1, 300000),
(@combo9_s2, (SELECT product_id FROM products WHERE product_name = 'Tôm đất' AND shop_owner_id = @shop2_id), 1, 150000),

-- Combo Đặc Sản
(@combo10_s2, (SELECT product_id FROM products WHERE product_name = 'Sầu riêng Ri6' AND shop_owner_id = @shop2_id), 1, 140000),
(@combo10_s2, (SELECT product_id FROM products WHERE product_name = 'Măng cụt thơm' AND shop_owner_id = @shop2_id), 1, 90000);
-- 8. BLOGS (Enriched Content)
INSERT INTO blogs (admin_id, title, content, picture_url, status, category, create_at) VALUES
                                                                                           (1, 'Mẹo chọn rau quả tươi ngon không hóa chất',
                                                                                            'Việc lựa chọn thực phẩm sạch là ưu tiên hàng đầu của mọi gia đình. Hãy chú ý các đặc điểm sau: \n1. Màu sắc tự nhiên, không quá bóng bẩy.\n2. Cầm chắc tay, không bị mềm nhũn.\n3. Rau lá nên có lỗ sâu nhỏ - chứng tỏ ít thuốc bảo vệ thực vật.\nHãy cùng FoodMarket bảo vệ sức khỏe gia đình bạn!',
                                                                                            'https://images.unsplash.com/photo-1542838132-92c53300491e?w=800&h=400&fit=crop', 'PUBLISHED', 'Kiến thức', NOW()),

                                                                                           (1, 'Lợi ích bất ngờ của chế độ ăn Organic',
                                                                                            'Ăn uống thực phẩm hữu cơ không chỉ giúp cơ thể nạp ít độc tố hơn mà còn tăng cường hương vị tự nhiên của món ăn. \nThực phẩm Organic giàu chất chống oxy hóa và vitamin hơn hẳn các loại thông thường.\nTại FoodMarket, chúng tôi kiểm soát chặt chẽ nguồn gốc từng bó rau, nải chuối đến tay bạn.',
                                                                                            'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773920858/brands/a23bsuby6hhu2ty2r3bb.jpg', 'PUBLISHED', 'Sức khỏe', NOW()),

                                                                                           (1, 'Đặc sản trái cây miền Tây mùa hè',
                                                                                            'Mùa hè là thời điểm vàng của các loại trái cây Nam Bộ. Sầu riêng Ri6 cơm vàng hạt lép, Măng cụt Lái Thiêu ngọt thanh hay Dưa hấu Long An mọng nước đang chờ đón bạn.\nĐừng bỏ lỡ các đợt khuyến mãi combo trái cây giải nhiệt tại các shop trên sàn chúng tôi!',
                                                                                            'https://res.cloudinary.com/dfp44sbsj/image/upload/v1773921072/brands/zhzaxj3de5vhhuw2ankp.jpg', 'PUBLISHED', 'Tin tức', NOW());

SET FOREIGN_KEY_CHECKS = 1;

