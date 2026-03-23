-- ============================================================
-- FoodMarket_BE - Supplementary Data Script
-- Chạy SAU foodmarket_db_final.sql
-- Bổ sung: Cart, Conversation/ChatMessage,
--          BuildPlan/PlanDay/Meal/MealItem, Transaction
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- HELPER VARIABLES
-- ============================================================
SET @admin_id     = 1;
SET @buyer1_id    = (SELECT id FROM users WHERE email = 'buyer1@gmail.com');
SET @shipper1_id  = (SELECT id FROM users WHERE email = 'shipper1@gmail.com');
SET @shop1_id     = (SELECT id FROM users WHERE email = 'shop1@gmail.com');
SET @shop2_id     = (SELECT id FROM users WHERE email = 'shop2@gmail.com');

-- Products Shop 1
SET @p_rau_muong  = (SELECT product_id FROM products WHERE product_name = 'Rau muống'      AND shop_owner_id = @shop1_id);
SET @p_cai_ngot   = (SELECT product_id FROM products WHERE product_name = 'Cải ngọt'       AND shop_owner_id = @shop1_id);
SET @p_xa_lach    = (SELECT product_id FROM products WHERE product_name = 'Xà lách'        AND shop_owner_id = @shop1_id);
SET @p_ca_rot     = (SELECT product_id FROM products WHERE product_name = 'Cà rốt'         AND shop_owner_id = @shop1_id);
SET @p_khoai_tay  = (SELECT product_id FROM products WHERE product_name = 'Khoai tây'      AND shop_owner_id = @shop1_id);
SET @p_khoai_lang = (SELECT product_id FROM products WHERE product_name = 'Khoai lang'     AND shop_owner_id = @shop1_id);
SET @p_bong_cai   = (SELECT product_id FROM products WHERE product_name = 'Bông cải xanh'  AND shop_owner_id = @shop1_id);
SET @p_cai_bo_xoi = (SELECT product_id FROM products WHERE product_name = 'Cải bó xôi'     AND shop_owner_id = @shop1_id);
SET @p_dau_tay    = (SELECT product_id FROM products WHERE product_name = 'Dâu tây'        AND shop_owner_id = @shop1_id);
SET @p_tao        = (SELECT product_id FROM products WHERE product_name = 'Táo'            AND shop_owner_id = @shop1_id);
SET @p_chuoi      = (SELECT product_id FROM products WHERE product_name = 'Chuối'          AND shop_owner_id = @shop1_id);
SET @p_dua_leo    = (SELECT product_id FROM products WHERE product_name = 'Dưa leo'        AND shop_owner_id = @shop1_id);
SET @p_can_tay    = (SELECT product_id FROM products WHERE product_name = 'Cần tây'        AND shop_owner_id = @shop1_id);
SET @p_bi_do      = (SELECT product_id FROM products WHERE product_name = 'Bí đỏ'          AND shop_owner_id = @shop1_id);

-- Products Shop 2
SET @p2_dua_hau    = (SELECT product_id FROM products WHERE product_name = 'Dưa hấu'       AND shop_owner_id = @shop2_id);
SET @p2_xoai       = (SELECT product_id FROM products WHERE product_name = 'Xoài'          AND shop_owner_id = @shop2_id);
SET @p2_cam        = (SELECT product_id FROM products WHERE product_name = 'Cam'           AND shop_owner_id = @shop2_id);
SET @p2_buoi       = (SELECT product_id FROM products WHERE product_name = 'Bưởi'          AND shop_owner_id = @shop2_id);
SET @p2_thanh_long = (SELECT product_id FROM products WHERE product_name = 'Thanh long'    AND shop_owner_id = @shop2_id);
SET @p2_rau_mam    = (SELECT product_id FROM products WHERE product_name = 'Rau mầm'       AND shop_owner_id = @shop2_id);
SET @p2_cai_thia   = (SELECT product_id FROM products WHERE product_name = 'Cải thìa'      AND shop_owner_id = @shop2_id);
SET @p2_dau_que    = (SELECT product_id FROM products WHERE product_name = 'Đậu que'       AND shop_owner_id = @shop2_id);
SET @p2_ca_tim     = (SELECT product_id FROM products WHERE product_name = 'Cà tím'        AND shop_owner_id = @shop2_id);
SET @p2_bi_dao     = (SELECT product_id FROM products WHERE product_name = 'Bí đao'        AND shop_owner_id = @shop2_id);
SET @p2_oi         = (SELECT product_id FROM products WHERE product_name = 'Ổi'            AND shop_owner_id = @shop2_id);

-- Combos Shop 1
SET @combo_salad   = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo salad giảm cân'       AND shop_owner_id = @shop1_id);
SET @combo_detox   = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo detox xanh buổi sáng' AND shop_owner_id = @shop1_id);
SET @combo_ham     = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo hầm rau củ bổ dưỡng'  AND shop_owner_id = @shop1_id);
SET @combo_lau     = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo nấu lẩu rau củ'       AND shop_owner_id = @shop1_id);
SET @combo_trai_cay= (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo trái cây tráng miệng' AND shop_owner_id = @shop1_id);
SET @combo_xao     = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo xào rau thập cẩm'     AND shop_owner_id = @shop1_id);
SET @combo_eatclean= (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo ăn kiêng eat clean'   AND shop_owner_id = @shop1_id);

-- Combos Shop 2
SET @combo2_giam_nhiet = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo giải nhiệt mùa hè' AND shop_owner_id = @shop2_id);
SET @combo2_nhiet_doi  = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo trái cây nhiệt đới' AND shop_owner_id = @shop2_id);
SET @combo2_rau_mam    = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo rau mầm healthy'    AND shop_owner_id = @shop2_id);
SET @combo2_sup_bi     = (SELECT combo_id FROM build_combos WHERE combo_name = 'Combo súp bí đao bổ mát'  AND shop_owner_id = @shop2_id);

-- Payments đã có
SET @payment_success1  = (SELECT payment_id FROM payments WHERE payos_order_code = 'FOOD20240001' LIMIT 1);
SET @payment_success2  = (SELECT payment_id FROM payments WHERE payos_order_code = 'FOOD20240002' LIMIT 1);
SET @payment_pending3  = (SELECT payment_id FROM payments WHERE payos_order_code = 'FOOD20240003' LIMIT 1);
SET @payment_pending4  = (SELECT payment_id FROM payments WHERE payos_order_code = 'FOOD20240004' LIMIT 1);
SET @payment_pending5  = (SELECT payment_id FROM payments WHERE payos_order_code = 'FOOD20240005' LIMIT 1);

-- ============================================================
-- 1. CART + CART ITEMS
-- Buyer có giỏ hàng với vài sản phẩm đang chờ mua
-- ============================================================
INSERT INTO cart (user_id) VALUES (@buyer1_id);
SET @cart_buyer1 = (SELECT id FROM cart WHERE user_id = @buyer1_id LIMIT 1);

INSERT INTO cart_item (cart_id, product_product_id, mystery_box_id, build_combo_id, quantity) VALUES
-- Sản phẩm lẻ
(@cart_buyer1, @p_rau_muong,  NULL, NULL, 3),
(@cart_buyer1, @p_ca_rot,     NULL, NULL, 2),
(@cart_buyer1, @p_bong_cai,   NULL, NULL, 1),
(@cart_buyer1, @p2_dua_hau,   NULL, NULL, 2),
(@cart_buyer1, @p2_xoai,      NULL, NULL, 1),
-- Combo
(@cart_buyer1, NULL, NULL, @combo_salad,    1),
(@cart_buyer1, NULL, NULL, @combo2_rau_mam, 1);

-- ============================================================
-- 2. CONVERSATIONS + CHAT MESSAGES
-- Các cuộc hội thoại giữa buyer-shop1, buyer-shop2, buyer-admin
-- ============================================================

-- Conversation 1: Buyer ↔ Shop 1
INSERT INTO conversations (room_key, user1_id, user2_id, created_at, last_message_at)
VALUES (
           CONCAT(LEAST(@buyer1_id, @shop1_id), '_', GREATEST(@buyer1_id, @shop1_id)),
           LEAST(@buyer1_id, @shop1_id),
           GREATEST(@buyer1_id, @shop1_id),
           DATE_SUB(NOW(), INTERVAL 2 DAY),
           DATE_SUB(NOW(), INTERVAL 3 HOUR)
       );
SET @conv1_id = (SELECT id FROM conversations WHERE room_key = CONCAT(LEAST(@buyer1_id, @shop1_id), '_', GREATEST(@buyer1_id, @shop1_id)) LIMIT 1);

INSERT INTO chat_messages (conversation_id, sender_id, content, sent_at, is_read) VALUES
                                                                                      (@conv1_id, @buyer1_id, 'Chào shop! Bông cải xanh của shop có chứng nhận organic không vậy ạ?',             DATE_SUB(NOW(), INTERVAL 2 DAY),     TRUE),
                                                                                      (@conv1_id, @shop1_id,  'Chào bạn! Bông cải xanh của mình đạt chuẩn VietGAP, trồng tại Đà Lạt nhé bạn 🌿', DATE_SUB(NOW(), INTERVAL 2 DAY),     TRUE),
                                                                                      (@conv1_id, @buyer1_id, 'Tuyệt vời! Vậy 1kg khoảng bao nhiêu cái vậy shop?',                               DATE_SUB(NOW(), INTERVAL 47 HOUR),   TRUE),
                                                                                      (@conv1_id, @shop1_id,  'Thường khoảng 3-4 cái/kg bạn nhé, mình chọn cái vừa to vừa tươi cho bạn 😊',     DATE_SUB(NOW(), INTERVAL 46 HOUR),   TRUE),
                                                                                      (@conv1_id, @buyer1_id, 'Ok shop, cho mình đặt 2 cái được không? Với thêm 3 bó rau muống nữa.',             DATE_SUB(NOW(), INTERVAL 45 HOUR),   TRUE),
                                                                                      (@conv1_id, @shop1_id,  'Được bạn! Bạn đặt qua app nhé, mình xác nhận ngay. Giao trong 2-3 tiếng 🚚',      DATE_SUB(NOW(), INTERVAL 44 HOUR),   TRUE),
                                                                                      (@conv1_id, @buyer1_id, 'Mình đặt rồi shop ơi, kiểm tra giúp mình nhé!',                                   DATE_SUB(NOW(), INTERVAL 43 HOUR),   TRUE),
                                                                                      (@conv1_id, @shop1_id,  'Mình thấy đơn rồi bạn! Đang chuẩn bị hàng, khoảng 30 phút nữa shipper lấy nhé.', DATE_SUB(NOW(), INTERVAL 42 HOUR),   TRUE),
                                                                                      (@conv1_id, @buyer1_id, 'Cảm ơn shop nhiều! Lần sau mình sẽ tiếp tục ủng hộ 😄',                           DATE_SUB(NOW(), INTERVAL 5 HOUR),    TRUE),
                                                                                      (@conv1_id, @shop1_id,  'Cảm ơn bạn đã tin tưởng! Hàng tươi ngon đảm bảo nha 🌱',                          DATE_SUB(NOW(), INTERVAL 3 HOUR),    FALSE);

-- Conversation 2: Buyer ↔ Shop 2
INSERT INTO conversations (room_key, user1_id, user2_id, created_at, last_message_at)
VALUES (
           CONCAT(LEAST(@buyer1_id, @shop2_id), '_', GREATEST(@buyer1_id, @shop2_id)),
           LEAST(@buyer1_id, @shop2_id),
           GREATEST(@buyer1_id, @shop2_id),
           DATE_SUB(NOW(), INTERVAL 1 DAY),
           DATE_SUB(NOW(), INTERVAL 1 HOUR)
       );
SET @conv2_id = (SELECT id FROM conversations WHERE room_key = CONCAT(LEAST(@buyer1_id, @shop2_id), '_', GREATEST(@buyer1_id, @shop2_id)) LIMIT 1);

INSERT INTO chat_messages (conversation_id, sender_id, content, sent_at, is_read) VALUES
                                                                                      (@conv2_id, @buyer1_id, 'Shop ơi, xoài cát Hòa Lộc hiện tại còn hàng không ạ?',                              DATE_SUB(NOW(), INTERVAL 1 DAY),    TRUE),
                                                                                      (@conv2_id, @shop2_id,  'Còn hàng bạn ơi! Xoài đang vào mùa, ngọt lắm. Hiện còn khoảng 25kg 🥭',            DATE_SUB(NOW(), INTERVAL 23 HOUR),  TRUE),
                                                                                      (@conv2_id, @buyer1_id, 'Ngon quá! Shop cho mình hỏi là xoài có chín cây không hay chín ép vậy?',             DATE_SUB(NOW(), INTERVAL 23 HOUR),  TRUE),
                                                                                      (@conv2_id, @shop2_id,  'Toàn chín cây bạn nhé! Shop mình lấy thẳng từ vườn Tiền Giang, cam kết không ép 🌿', DATE_SUB(NOW(), INTERVAL 22 HOUR),  TRUE),
                                                                                      (@conv2_id, @buyer1_id, 'Oke shop, mình đặt 2kg xoài với 1kg bưởi da xanh nhé!',                              DATE_SUB(NOW(), INTERVAL 22 HOUR),  TRUE),
                                                                                      (@conv2_id, @shop2_id,  'Đặt ngay trên app bạn nhé! Bưởi của mình cũng đang tươi ngon lắm 🍊',               DATE_SUB(NOW(), INTERVAL 21 HOUR),  TRUE),
                                                                                      (@conv2_id, @buyer1_id, 'Shop có combo trái cây nào phù hợp cho gia đình 4 người không?',                      DATE_SUB(NOW(), INTERVAL 2 HOUR),   TRUE),
                                                                                      (@conv2_id, @shop2_id,  'Có Combo Trái Cây Nhiệt Đới bạn ơi, đủ 3 loại rất hợp gia đình. Giá 100k thôi!',   DATE_SUB(NOW(), INTERVAL 90 MINUTE),TRUE),
                                                                                      (@conv2_id, @buyer1_id, 'Nghe hay đó! Mình thử đặt xem sao 😊',                                               DATE_SUB(NOW(), INTERVAL 1 HOUR),   FALSE),
                                                                                      (@conv2_id, @shop2_id,  'Bạn cứ thử đi! Shop đảm bảo không thất vọng. Giao nhanh lắm nha 🚀',                DATE_SUB(NOW(), INTERVAL 1 HOUR),   FALSE);

-- Conversation 3: Buyer ↔ Admin (hỗ trợ)
INSERT INTO conversations (room_key, user1_id, user2_id, created_at, last_message_at)
VALUES (
           CONCAT(LEAST(@buyer1_id, @admin_id), '_', GREATEST(@buyer1_id, @admin_id)),
           LEAST(@buyer1_id, @admin_id),
           GREATEST(@buyer1_id, @admin_id),
           DATE_SUB(NOW(), INTERVAL 3 DAY),
           DATE_SUB(NOW(), INTERVAL 2 DAY)
       );
SET @conv3_id = (SELECT id FROM conversations WHERE room_key = CONCAT(LEAST(@buyer1_id, @admin_id), '_', GREATEST(@buyer1_id, @admin_id)) LIMIT 1);

INSERT INTO chat_messages (conversation_id, sender_id, content, sent_at, is_read) VALUES
                                                                                      (@conv3_id, @buyer1_id, 'Xin chào Admin, mình có đơn hàng bị giao nhầm địa chỉ, phải làm sao ạ?',               DATE_SUB(NOW(), INTERVAL 3 DAY),    TRUE),
                                                                                      (@conv3_id, @admin_id,  'Chào bạn! Bạn cung cấp mã đơn hàng cho mình kiểm tra nhé.',                             DATE_SUB(NOW(), INTERVAL 3 DAY),    TRUE),
                                                                                      (@conv3_id, @buyer1_id, 'Mã đơn là FM-001234, shipper giao nhầm số nhà ạ.',                                       DATE_SUB(NOW(), INTERVAL 3 DAY),    TRUE),
                                                                                      (@conv3_id, @admin_id,  'Mình đã xem đơn rồi. Mình sẽ liên hệ shipper ngay để xử lý. Bạn chờ khoảng 15 phút nhé.', DATE_SUB(NOW(), INTERVAL 3 DAY),  TRUE),
                                                                                      (@conv3_id, @admin_id,  'Đã liên hệ xong rồi bạn! Shipper sẽ quay lại giao đúng địa chỉ trong 20 phút.',         DATE_SUB(NOW(), INTERVAL 3 DAY),    TRUE),
                                                                                      (@conv3_id, @buyer1_id, 'Cảm ơn Admin đã hỗ trợ nhanh! 🙏',                                                      DATE_SUB(NOW(), INTERVAL 3 DAY),    TRUE),
                                                                                      (@conv3_id, @admin_id,  'Không có gì bạn! Nếu còn vấn đề gì cứ nhắn mình nhé 😊',                               DATE_SUB(NOW(), INTERVAL 2 DAY),    TRUE);

-- Conversation 4: Shop 1 ↔ Admin (tư vấn kinh doanh)
INSERT INTO conversations (room_key, user1_id, user2_id, created_at, last_message_at)
VALUES (
           CONCAT(LEAST(@shop1_id, @admin_id), '_', GREATEST(@shop1_id, @admin_id)),
           LEAST(@shop1_id, @admin_id),
           GREATEST(@shop1_id, @admin_id),
           DATE_SUB(NOW(), INTERVAL 5 DAY),
           DATE_SUB(NOW(), INTERVAL 4 DAY)
       );
SET @conv4_id = (SELECT id FROM conversations WHERE room_key = CONCAT(LEAST(@shop1_id, @admin_id), '_', GREATEST(@shop1_id, @admin_id)) LIMIT 1);

INSERT INTO chat_messages (conversation_id, sender_id, content, sent_at, is_read) VALUES
                                                                                      (@conv4_id, @shop1_id,  'Admin ơi, shop mình muốn thêm sản phẩm mới thì cần thủ tục gì không?',                  DATE_SUB(NOW(), INTERVAL 5 DAY),  TRUE),
                                                                                      (@conv4_id, @admin_id,  'Chào shop! Shop chỉ cần đăng nhập vào dashboard và thêm sản phẩm là được ngay nhé.',    DATE_SUB(NOW(), INTERVAL 5 DAY),  TRUE),
                                                                                      (@conv4_id, @shop1_id,  'Vậy có cần upload giấy tờ VietGAP không Admin?',                                         DATE_SUB(NOW(), INTERVAL 5 DAY),  TRUE),
                                                                                      (@conv4_id, @admin_id,  'Không bắt buộc, nhưng nếu có thì tỉ lệ mua hàng cao hơn ~30% bạn nhé. Nên upload!',   DATE_SUB(NOW(), INTERVAL 5 DAY),  TRUE),
                                                                                      (@conv4_id, @shop1_id,  'Hiểu rồi! Shop mình sẽ chuẩn bị. Còn về phí hoa hồng thì bao nhiêu % vậy Admin?',     DATE_SUB(NOW(), INTERVAL 4 DAY),  TRUE),
                                                                                      (@conv4_id, @admin_id,  'Hiện tại Food Market thu 3% trên mỗi đơn thành công. Không có phí cố định nhé 😊',     DATE_SUB(NOW(), INTERVAL 4 DAY),  TRUE),
                                                                                      (@conv4_id, @shop1_id,  'Oke, hợp lý! Cảm ơn Admin đã giải đáp.',                                               DATE_SUB(NOW(), INTERVAL 4 DAY),  TRUE);

-- Conversation 5: Shipper ↔ Admin
INSERT INTO conversations (room_key, user1_id, user2_id, created_at, last_message_at)
VALUES (
           CONCAT(LEAST(@shipper1_id, @admin_id), '_', GREATEST(@shipper1_id, @admin_id)),
           LEAST(@shipper1_id, @admin_id),
           GREATEST(@shipper1_id, @admin_id),
           DATE_SUB(NOW(), INTERVAL 4 DAY),
           DATE_SUB(NOW(), INTERVAL 3 DAY)
       );
SET @conv5_id = (SELECT id FROM conversations WHERE room_key = CONCAT(LEAST(@shipper1_id, @admin_id), '_', GREATEST(@shipper1_id, @admin_id)) LIMIT 1);

INSERT INTO chat_messages (conversation_id, sender_id, content, sent_at, is_read) VALUES
                                                                                      (@conv5_id, @shipper1_id,'Admin ơi, mình muốn đăng ký nhận đơn khu vực Bình Dương được không?',                  DATE_SUB(NOW(), INTERVAL 4 DAY),  TRUE),
                                                                                      (@conv5_id, @admin_id,   'Được bạn! Bạn cập nhật khu vực hoạt động trong profile là được ngay nhé.',              DATE_SUB(NOW(), INTERVAL 4 DAY),  TRUE),
                                                                                      (@conv5_id, @shipper1_id,'Khi nhận đơn Bình Dương có phụ cấp thêm không Admin?',                                  DATE_SUB(NOW(), INTERVAL 4 DAY),  TRUE),
                                                                                      (@conv5_id, @admin_id,   'Có! Thêm 5.000đ/đơn cho khu vực ngoại thành nhé. Đang áp dụng từ tháng này.',          DATE_SUB(NOW(), INTERVAL 3 DAY),  TRUE),
                                                                                      (@conv5_id, @shipper1_id,'Tuyệt! Mình đăng ký luôn. Cảm ơn Admin.',                                              DATE_SUB(NOW(), INTERVAL 3 DAY),  TRUE);

-- ============================================================
-- 3. BUILD PLANS (kế hoạch ăn uống đã lưu của buyer)
-- Cấu trúc: BuildPlan → PlanDay → Meal → MealItem → BuildCombo
-- ============================================================

-- ---- PLAN 1: Giảm cân 3 ngày ----
INSERT INTO build_plans (buyer_id, plan_name, number_of_people, number_of_days,
                         meal_type, target_budget)
VALUES (@buyer1_id, 'Kế hoạch giảm cân 3 ngày', 2, 3, 'DIET', 600000.00);
SET @plan1_id = (SELECT plan_id FROM build_plans WHERE buyer_id = @buyer1_id AND plan_name = 'Kế hoạch giảm cân 3 ngày' LIMIT 1);

-- Plan 1 - Day 1
INSERT INTO plan_day (day_index, plan_plan_id) VALUES (1, @plan1_id);
SET @plan1_day1 = (SELECT id FROM plan_day WHERE plan_plan_id = @plan1_id AND day_index = 1 LIMIT 1);

INSERT INTO meal (meal_type, day_id) VALUES
                                         (0, @plan1_day1),
                                         (1,     @plan1_day1),
                                         (2,    @plan1_day1);

SET @p1d1_breakfast = (SELECT id FROM meal WHERE day_id = @plan1_day1 AND meal_type = 0 LIMIT 1);
SET @p1d1_lunch     = (SELECT id FROM meal WHERE day_id = @plan1_day1 AND meal_type = 1     LIMIT 1);
SET @p1d1_dinner    = (SELECT id FROM meal WHERE day_id = @plan1_day1 AND meal_type = 2    LIMIT 1);

INSERT INTO meal_item (meal_id, combo_combo_id, quantity) VALUES
                                                        (@p1d1_breakfast, @combo_detox,   1),
                                                        (@p1d1_lunch,     @combo_salad,   1),
                                                        (@p1d1_dinner,    @combo_eatclean,1);

-- Plan 1 - Day 2
INSERT INTO plan_day (day_index, plan_plan_id) VALUES (2, @plan1_id);
SET @plan1_day2 = (SELECT id FROM plan_day WHERE plan_plan_id = @plan1_id AND day_index = 2 LIMIT 1);

INSERT INTO meal (meal_type, day_id) VALUES
                                         (0, @plan1_day2),
                                         (1,     @plan1_day2),
                                         (2,    @plan1_day2);

SET @p1d2_breakfast = (SELECT id FROM meal WHERE day_id = @plan1_day2 AND meal_type = 0 LIMIT 1);
SET @p1d2_lunch     = (SELECT id FROM meal WHERE day_id = @plan1_day2 AND meal_type = 1     LIMIT 1);
SET @p1d2_dinner    = (SELECT id FROM meal WHERE day_id = @plan1_day2 AND meal_type = 2    LIMIT 1);

INSERT INTO meal_item (meal_id, combo_combo_id, quantity) VALUES
                                                        (@p1d2_breakfast, @combo_detox,        1),
                                                        (@p1d2_lunch,     @combo_xao,          1),
                                                        (@p1d2_dinner,    @combo2_sup_bi,      1);

-- Plan 1 - Day 3
INSERT INTO plan_day (day_index, plan_plan_id) VALUES (3, @plan1_id);
SET @plan1_day3 = (SELECT id FROM plan_day WHERE plan_plan_id = @plan1_id AND day_index = 3 LIMIT 1);

INSERT INTO meal (meal_type, day_id) VALUES
                                         (0, @plan1_day3),
                                         (1,     @plan1_day3),
                                         (2,    @plan1_day3);

SET @p1d3_breakfast = (SELECT id FROM meal WHERE day_id = @plan1_day3 AND meal_type = 0 LIMIT 1);
SET @p1d3_lunch     = (SELECT id FROM meal WHERE day_id = @plan1_day3 AND meal_type = 1     LIMIT 1);
SET @p1d3_dinner    = (SELECT id FROM meal WHERE day_id = @plan1_day3 AND meal_type = 2    LIMIT 1);

INSERT INTO meal_item (meal_id, combo_combo_id, quantity) VALUES
                                                        (@p1d3_breakfast, @combo2_rau_mam, 1),
                                                        (@p1d3_lunch,     @combo_salad,    1),
                                                        (@p1d3_dinner,    @combo_ham,      1);

-- ---- PLAN 2: Gia đình 5 ngày ----
INSERT INTO build_plans (buyer_id, plan_name, number_of_people, number_of_days,
                         meal_type, target_budget)
VALUES (@buyer1_id, 'Thực đơn gia đình 5 ngày', 4, 5, 'FAMILY', 1500000.00);
SET @plan2_id = (SELECT plan_id FROM build_plans WHERE buyer_id = @buyer1_id AND plan_name = 'Thực đơn gia đình 5 ngày' LIMIT 1);

-- Plan 2 - Day 1
INSERT INTO plan_day (day_index, plan_plan_id) VALUES (1, @plan2_id);
SET @plan2_day1 = (SELECT id FROM plan_day WHERE plan_plan_id = @plan2_id AND day_index = 1 LIMIT 1);

INSERT INTO meal (meal_type, day_id) VALUES
                                         (0, @plan2_day1),
                                         (1,     @plan2_day1),
                                         (2,    @plan2_day1),
                                         (3,     @plan2_day1);

SET @p2d1_b = (SELECT id FROM meal WHERE day_id = @plan2_day1 AND meal_type = 0 LIMIT 1);
SET @p2d1_l = (SELECT id FROM meal WHERE day_id = @plan2_day1 AND meal_type = 1     LIMIT 1);
SET @p2d1_d = (SELECT id FROM meal WHERE day_id = @plan2_day1 AND meal_type = 2    LIMIT 1);
SET @p2d1_s = (SELECT id FROM meal WHERE day_id = @plan2_day1 AND meal_type = 3     LIMIT 1);

INSERT INTO meal_item (meal_id, combo_combo_id, quantity) VALUES
                                                        (@p2d1_b, @combo_detox,       1),
                                                        (@p2d1_l, @combo_xao,         2),
                                                        (@p2d1_d, @combo_lau,         2),
                                                        (@p2d1_s, @combo_trai_cay,    1);

-- Plan 2 - Day 2
INSERT INTO plan_day (day_index, plan_plan_id) VALUES (2, @plan2_id);
SET @plan2_day2 = (SELECT id FROM plan_day WHERE plan_plan_id = @plan2_id AND day_index = 2 LIMIT 1);

INSERT INTO meal (meal_type, day_id) VALUES
                                         (0, @plan2_day2), (1, @plan2_day2),
                                         (1,    @plan2_day2), (3, @plan2_day2);

SET @p2d2_b = (SELECT id FROM meal WHERE day_id = @plan2_day2 AND meal_type = 0 LIMIT 1);
SET @p2d2_l = (SELECT id FROM meal WHERE day_id = @plan2_day2 AND meal_type = 1     LIMIT 1);
SET @p2d2_d = (SELECT id FROM meal WHERE day_id = @plan2_day2 AND meal_type = 2    LIMIT 1);
SET @p2d2_s = (SELECT id FROM meal WHERE day_id = @plan2_day2 AND meal_type = 3     LIMIT 1);

INSERT INTO meal_item (meal_id, combo_combo_id, quantity) VALUES
                                                        (@p2d2_b, @combo2_rau_mam,  1),
                                                        (@p2d2_l, @combo_ham,       2),
                                                        (@p2d2_d, @combo_lau,       2),
                                                        (@p2d2_s, @combo2_giam_nhiet,1);

-- Plan 2 - Day 3
INSERT INTO plan_day (day_index, plan_plan_id) VALUES (3, @plan2_id);
SET @plan2_day3 = (SELECT id FROM plan_day WHERE plan_plan_id = @plan2_id AND day_index = 3 LIMIT 1);

INSERT INTO meal (meal_type, day_id) VALUES
                                         (0, @plan2_day3), (1, @plan2_day3),
                                         (2,    @plan2_day3), (3, @plan2_day3);

SET @p2d3_b = (SELECT id FROM meal WHERE day_id = @plan2_day3 AND meal_type = 0 LIMIT 1);
SET @p2d3_l = (SELECT id FROM meal WHERE day_id = @plan2_day3 AND meal_type = 1     LIMIT 1);
SET @p2d3_d = (SELECT id FROM meal WHERE day_id = @plan2_day3 AND meal_type = 2    LIMIT 1);
SET @p2d3_s = (SELECT id FROM meal WHERE day_id = @plan2_day3 AND meal_type = 3     LIMIT 1);

INSERT INTO meal_item (meal_id, combo_combo_id, quantity) VALUES
                                                        (@p2d3_b, @combo_detox,       1),
                                                        (@p2d3_l, @combo_xao,         2),
                                                        (@p2d3_d, @combo2_sup_bi,     2),
                                                        (@p2d3_s, @combo2_nhiet_doi,  1);

-- Plan 2 - Day 4
INSERT INTO plan_day (day_index, plan_plan_id) VALUES (4, @plan2_id);
SET @plan2_day4 = (SELECT id FROM plan_day WHERE plan_plan_id = @plan2_id AND day_index = 4 LIMIT 1);

INSERT INTO meal (meal_type, day_id) VALUES
                                         (0, @plan2_day4), (1, @plan2_day4),
                                         (2,    @plan2_day4), (3, @plan2_day4);

SET @p2d4_b = (SELECT id FROM meal WHERE day_id = @plan2_day4 AND meal_type = 0 LIMIT 1);
SET @p2d4_l = (SELECT id FROM meal WHERE day_id = @plan2_day4 AND meal_type = 1     LIMIT 1);
SET @p2d4_d = (SELECT id FROM meal WHERE day_id = @plan2_day4 AND meal_type = 2    LIMIT 1);
SET @p2d4_s = (SELECT id FROM meal WHERE day_id = @plan2_day4 AND meal_type = 3     LIMIT 1);

INSERT INTO meal_item (meal_id, combo_combo_id, quantity) VALUES
                                                        (@p2d4_b, @combo2_rau_mam,    1),
                                                        (@p2d4_l, @combo_salad,       2),
                                                        (@p2d4_d, @combo_lau,         2),
                                                        (@p2d4_s, @combo_trai_cay,    1);

-- Plan 2 - Day 5
INSERT INTO plan_day (day_index, plan_plan_id) VALUES (5, @plan2_id);
SET @plan2_day5 = (SELECT id FROM plan_day WHERE plan_plan_id = @plan2_id AND day_index = 5 LIMIT 1);

INSERT INTO meal (meal_type, day_id) VALUES
                                         (0, @plan2_day5), (1, @plan2_day5),
                                         (2,    @plan2_day5), (3, @plan2_day5);

SET @p2d5_b = (SELECT id FROM meal WHERE day_id = @plan2_day5 AND meal_type = 0 LIMIT 1);
SET @p2d5_l = (SELECT id FROM meal WHERE day_id = @plan2_day5 AND meal_type = 1     LIMIT 1);
SET @p2d5_d = (SELECT id FROM meal WHERE day_id = @plan2_day5 AND meal_type = 2    LIMIT 1);
SET @p2d5_s = (SELECT id FROM meal WHERE day_id = @plan2_day5 AND meal_type = 3     LIMIT 1);

INSERT INTO meal_item (meal_id, combo_combo_id, quantity) VALUES
                                                        (@p2d5_b, @combo_detox,       1),
                                                        (@p2d5_l, @combo_ham,         2),
                                                        (@p2d5_d, @combo2_sup_bi,     2),
                                                        (@p2d5_s, @combo2_giam_nhiet, 1);

-- ---- PLAN 3: Ăn chay 2 ngày ----
INSERT INTO build_plans (buyer_id, plan_name, number_of_people, number_of_days,
                         meal_type, target_budget)
VALUES (@buyer1_id, 'Thực đơn ăn chay cuối tuần', 2, 2, 'VEGAN', 350000.00);
SET @plan3_id = (SELECT plan_id FROM build_plans WHERE buyer_id = @buyer1_id AND plan_name = 'Thực đơn ăn chay cuối tuần' LIMIT 1);

-- Plan 3 - Day 1
INSERT INTO plan_day (day_index, plan_plan_id) VALUES (1, @plan3_id);
SET @plan3_day1 = (SELECT id FROM plan_day WHERE plan_plan_id = @plan3_id AND day_index = 1 LIMIT 1);

INSERT INTO meal (meal_type, day_id) VALUES
                                         (0, @plan3_day1), (1, @plan3_day1),
                                         (2,    @plan3_day1), (3, @plan3_day1);

SET @p3d1_b = (SELECT id FROM meal WHERE day_id = @plan3_day1 AND meal_type = 0 LIMIT 1);
SET @p3d1_l = (SELECT id FROM meal WHERE day_id = @plan3_day1 AND meal_type = 1     LIMIT 1);
SET @p3d1_d = (SELECT id FROM meal WHERE day_id = @plan3_day1 AND meal_type = 2    LIMIT 1);
SET @p3d1_s = (SELECT id FROM meal WHERE day_id = @plan3_day1 AND meal_type = 3     LIMIT 1);

INSERT INTO meal_item (meal_id, combo_combo_id, quantity) VALUES
                                                        (@p3d1_b, @combo2_rau_mam,   1),
                                                        (@p3d1_l, @combo_xao,        1),
                                                        (@p3d1_d, @combo2_sup_bi,    1),
                                                        (@p3d1_s, @combo2_nhiet_doi, 1);

-- Plan 3 - Day 2
INSERT INTO plan_day (day_index, plan_plan_id) VALUES (2, @plan3_id);
SET @plan3_day2 = (SELECT id FROM plan_day WHERE plan_plan_id = @plan3_id AND day_index = 2 LIMIT 1);

INSERT INTO meal (meal_type, day_id) VALUES
                                         (0, @plan3_day2), (1, @plan3_day2),
                                         (2,    @plan3_day2), (3, @plan3_day2);

SET @p3d2_b = (SELECT id FROM meal WHERE day_id = @plan3_day2 AND meal_type = 0 LIMIT 1);
SET @p3d2_l = (SELECT id FROM meal WHERE day_id = @plan3_day2 AND meal_type = 1     LIMIT 1);
SET @p3d2_d = (SELECT id FROM meal WHERE day_id = @plan3_day2 AND meal_type = 2    LIMIT 1);
SET @p3d2_s = (SELECT id FROM meal WHERE day_id = @plan3_day2 AND meal_type = 3     LIMIT 1);

INSERT INTO meal_item (meal_id, combo_combo_id, quantity) VALUES
                                                        (@p3d2_b, @combo_detox,        1),
                                                        (@p3d2_l, @combo_salad,        1),
                                                        (@p3d2_d, @combo_ham,          1),
                                                        (@p3d2_s, @combo2_giam_nhiet,  1);

-- ============================================================
-- 4. BUILD PLAN ITEMS (danh sách nguyên liệu tổng hợp từ plan)
-- Dùng cho tính năng "xem danh sách nguyên liệu cần mua"
-- ============================================================

-- Plan 1 items (giảm cân 3 ngày)
INSERT INTO build_plan_items (plan_id, meal_name, servings, meal_date, completed) VALUES
                                                                                      (@plan1_id, 'Bữa sáng ngày 1 - Detox xanh',       2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), FALSE),
                                                                                      (@plan1_id, 'Bữa trưa ngày 1 - Salad giảm cân',   2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), FALSE),
                                                                                      (@plan1_id, 'Bữa tối ngày 1 - Eat clean',          2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), FALSE),
                                                                                      (@plan1_id, 'Bữa sáng ngày 2 - Detox xanh',       2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), FALSE),
                                                                                      (@plan1_id, 'Bữa trưa ngày 2 - Xào rau thập cẩm', 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), FALSE),
                                                                                      (@plan1_id, 'Bữa tối ngày 2 - Súp bí đao',        2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), FALSE),
                                                                                      (@plan1_id, 'Bữa sáng ngày 3 - Rau mầm',          2, DATE_ADD(CURDATE(), INTERVAL 3 DAY), FALSE),
                                                                                      (@plan1_id, 'Bữa trưa ngày 3 - Salad giảm cân',   2, DATE_ADD(CURDATE(), INTERVAL 3 DAY), FALSE),
                                                                                      (@plan1_id, 'Bữa tối ngày 3 - Hầm rau củ',        2, DATE_ADD(CURDATE(), INTERVAL 3 DAY), FALSE);

SET @bpi1 = (SELECT id FROM build_plan_items WHERE plan_id = @plan1_id AND meal_name LIKE '%Detox%' AND meal_date = DATE_ADD(CURDATE(), INTERVAL 1 DAY) LIMIT 1);
SET @bpi2 = (SELECT id FROM build_plan_items WHERE plan_id = @plan1_id AND meal_name LIKE '%Salad%' AND meal_date = DATE_ADD(CURDATE(), INTERVAL 1 DAY) LIMIT 1);

-- Gắn products vào meal items (bảng meal_products)
INSERT INTO meal_products (meal_id, product_id) VALUES
                                                    (@bpi1, @p_cai_bo_xoi), (@bpi1, @p_dua_leo), (@bpi1, @p_can_tay),
                                                    (@bpi2, @p_xa_lach),    (@bpi2, @p_dua_leo);

-- Plan 2 items (gia đình 5 ngày - chỉ insert ngày 1 để demo)
INSERT INTO build_plan_items (plan_id, meal_name, servings, meal_date, completed) VALUES
                                                                                      (@plan2_id, 'Bữa sáng ngày 1 - Detox xanh',       4, DATE_ADD(CURDATE(), INTERVAL 1 DAY), FALSE),
                                                                                      (@plan2_id, 'Bữa trưa ngày 1 - Xào rau thập cẩm', 4, DATE_ADD(CURDATE(), INTERVAL 1 DAY), FALSE),
                                                                                      (@plan2_id, 'Bữa tối ngày 1 - Lẩu rau củ',        4, DATE_ADD(CURDATE(), INTERVAL 1 DAY), FALSE),
                                                                                      (@plan2_id, 'Bữa phụ ngày 1 - Trái cây tráng miệng', 4, DATE_ADD(CURDATE(), INTERVAL 1 DAY), FALSE);

-- ============================================================
-- 5. TRANSACTIONS
-- Gắn vào payments đã có, mô phỏng luồng thanh toán thật
-- TransactionStatus: SUCCESS, FAILED, PENDING
-- ============================================================

-- Transaction cho payment SUCCESS 1 (đơn DELIVERED shop1, PAYOS)
INSERT INTO transactions (payment_id, payment_gateway, amount, balance_after, status, content) VALUES
                                                                                                   (@payment_success1, 'PAYOS', 245000.00, 350000.00, 'SUCCESS',
                                                                                                    'Thanh toán đơn hàng FOOD20240001 - Dâu tây Đà Lạt, Táo Fuji, Chuối - 245.000đ'),

-- Transaction cho payment SUCCESS 2 (đơn DELIVERED shop2, PAYOS)
                                                                                                   (@payment_success2, 'PAYOS', 217000.00, 280000.00, 'SUCCESS',
                                                                                                    'Thanh toán đơn hàng FOOD20240002 - Xoài cát, Bưởi da xanh, Cam sành - 217.000đ'),

-- Transaction cho payment PENDING 3 (đơn SHIPPING shop1)
                                                                                                   (@payment_pending3, 'PAYOS', 225000.00, 0.00, 'PENDING',
                                                                                                    'Đang xử lý thanh toán đơn hàng FOOD20240003 - Cà rốt, Khoai tây, Bí đỏ - 225.000đ'),

-- Transaction cho payment PENDING 4 (đơn SHIPPING shop2)
                                                                                                   (@payment_pending4, 'PAYOS', 188000.00, 0.00, 'PENDING',
                                                                                                    'Đang xử lý thanh toán đơn hàng FOOD20240004 - Cam sành, Bưởi da xanh - 188.000đ'),

-- Transaction cho payment PENDING 5 (đơn PENDING shop1)
                                                                                                   (@payment_pending5, 'PAYOS', 125000.00, 0.00, 'PENDING',
                                                                                                    'Khởi tạo thanh toán đơn hàng FOOD20240005 - Bông cải xanh, Xà lách - 125.000đ'),

-- Transaction FAILED (thanh toán thất bại - demo)
                                                                                                   (@payment_pending3, 'PAYOS', 225000.00, 0.00, 'FAILED',
                                                                                                    'Thanh toán thất bại - hết hạn QR code - đơn FOOD20240003 lần 1'),

-- Thêm transaction rút tiền shop1 (withdraw SUCCESS)
                                                                                                   (NULL, 'PAYOS', 128000.00, 222000.00, 'SUCCESS',
                                                                                                    'Rút tiền doanh thu về tài khoản Vietcombank 0071000123456 - Trần Văn Kiệt'),

-- Thêm transaction rút tiền shop2 (withdraw PENDING)
                                                                                                   (NULL, 'PAYOS', 150000.00, 130000.00, 'PENDING',
                                                                                                    'Đang xử lý rút tiền về tài khoản Techcombank 19034567890123 - Lệ Thị Ngọc');

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- SUMMARY
-- ============================================================
-- Cart:           1 giỏ hàng buyer với 7 items (5 sản phẩm + 2 combo)
-- Conversations:  5 cuộc hội thoại (buyer-shop1, buyer-shop2,
--                 buyer-admin, shop1-admin, shipper-admin)
-- ChatMessages:   42 tin nhắn thực tế đa dạng nội dung
-- BuildPlans:     3 kế hoạch (giảm cân 3 ngày, gia đình 5 ngày,
--                 ăn chay 2 ngày)
-- PlanDays:       10 ngày tổng cộng
-- Meals:          36 bữa ăn (3-4 bữa/ngày)
-- MealItems:      36 items gắn combo vào từng bữa
-- BuildPlanItems: 13 items tổng hợp nguyên liệu
-- Transactions:   8 giao dịch (SUCCESS, PENDING, FAILED đủ loại)
-- ============================================================