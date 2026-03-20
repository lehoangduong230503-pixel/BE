
-- Roles
INSERT INTO Roles (id,role_name) VALUES (1,'ADMIN');
INSERT INTO Roles (id,role_name) VALUES (2,'STAFF');
INSERT INTO Roles (id,role_name) VALUES (3,'CUSTOMER');

-- Admin account mặc định (password: Admin@123)
INSERT INTO Users (username, password, full_name, email, phone, role_id, is_active, created_at, updated_at)
VALUES ('admin', '$2a$10$4l.IXZRhJvbmriXB.gkxg.hRrH3zQbSA1nFNLbBkv8kHdAZqTfWAm',
        N'Quản trị viên', 'admin@chocolateshop.com', '0901234567', 1, 1, GETDATE(), GETDATE());

-- Khu vực giao hàng
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Hà Nội', 20000, N'Nội thành');
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Thái Nguyên', 40000, N'Ngoại thành');
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Vĩnh Phúc', 40000, N'Ngoại thành');
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Hà Nam', 40000, N'Ngoại thành');
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Hòa Bình', 40000, N'Ngoại thành');
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Bắc Giang', 40000, N'Ngoại thành');
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Bắc Ninh', 40000, N'Ngoại thành');
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Hưng Yên', 40000, N'Ngoại thành');
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Phú Thọ', 40000, N'Ngoại thành');
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Hải Phòng', 60000, N'Xa');
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Thái Bình', 60000, N'Xa');
INSERT INTO Shipping_Zones (city_name, fee, distance_group) VALUES (N'Hải Dương', 60000, N'Xa');

-- Xóa dữ liệu cũ
DELETE FROM products;
DELETE FROM brands;
DELETE FROM origins;
DELETE FROM categories;

-- CATEGORIES
INSERT INTO categories (category_name) VALUES
(N'Dark Chocolate'),
(N'Milk Chocolate'),
(N'White Chocolate'),
(N'Praline & Truffle'),
(N'Gift Box'),
(N'Organic');

-- ORIGINS
INSERT INTO origins (country_name) VALUES
(N'Bỉ'), (N'Pháp'), (N'Thụy Sĩ'), (N'Nhật Bản');

-- BRANDS
INSERT INTO brands (brand_name) VALUES
(N'Godiva'), (N'Lindt'), (N'Valrhona'), (N'Meiji');

-- PRODUCTS
INSERT INTO products (sku, name, description, price, cacao_percent, weight, storage_condition, is_active, category_id, origin_id, brand_id, sold_count, total_stock) VALUES
(N'GODIVA-DARK72', N'Godiva Dark Chocolate 72%', N'Socola đen Bỉ với hàm lượng cacao 72%, vị đắng nhẹ quyến rũ', 285000, 72, 100, N'18-22°C, tránh ánh sáng trực tiếp', 1,
 (SELECT id FROM categories WHERE category_name=N'Dark Chocolate'),
 (SELECT id FROM origins WHERE country_name=N'Bỉ'),
 (SELECT id FROM brands WHERE brand_name=N'Godiva'), 45, 100),

(N'GODIVA-MILK', N'Godiva Milk Chocolate Classic', N'Socola sữa truyền thống Bỉ, béo ngậy thơm ngon', 265000, 35, 100, N'18-22°C', 1,
 (SELECT id FROM categories WHERE category_name=N'Milk Chocolate'),
 (SELECT id FROM origins WHERE country_name=N'Bỉ'),
 (SELECT id FROM brands WHERE brand_name=N'Godiva'), 78, 100),

(N'LINDT-DARK85', N'Lindt Excellence Dark 85%', N'Socola đen Thụy Sĩ 85% cacao, dành cho người sành socola', 195000, 85, 100, N'18-22°C, tránh ẩm', 1,
 (SELECT id FROM categories WHERE category_name=N'Dark Chocolate'),
 (SELECT id FROM origins WHERE country_name=N'Thụy Sĩ'),
 (SELECT id FROM brands WHERE brand_name=N'Lindt'), 120, 150),

(N'LINDT-WHITE', N'Lindt Hello White Coconut', N'Socola trắng Thụy Sĩ vị dừa nhiệt đới', 175000, 0, 100, N'18-22°C', 1,
 (SELECT id FROM categories WHERE category_name=N'White Chocolate'),
 (SELECT id FROM origins WHERE country_name=N'Thụy Sĩ'),
 (SELECT id FROM brands WHERE brand_name=N'Lindt'), 56, 80),

(N'VALRHONA-P125', N'Valrhona Pralinoise P125', N'Praline socola Pháp hảo hạng, nhân hạnh nhân giòn tan', 420000, 55, 120, N'16-18°C, tránh ẩm', 1,
 (SELECT id FROM categories WHERE category_name=N'Praline & Truffle'),
 (SELECT id FROM origins WHERE country_name=N'Pháp'),
 (SELECT id FROM brands WHERE brand_name=N'Valrhona'), 33, 60),

(N'MEIJI-MILK', N'Meiji The Chocolate Milk', N'Socola sữa Nhật Bản ngọt dịu, tan chảy trong miệng', 145000, 40, 75, N'18-22°C', 1,
 (SELECT id FROM categories WHERE category_name=N'Milk Chocolate'),
 (SELECT id FROM origins WHERE country_name=N'Nhật Bản'),
 (SELECT id FROM brands WHERE brand_name=N'Meiji'), 89, 200),

(N'GODIVA-GIFT', N'Godiva Gift Box 24 viên', N'Hộp quà 24 viên praline Godiva cao cấp, sang trọng', 890000, 0, 300, N'16-18°C', 1,
 (SELECT id FROM categories WHERE category_name=N'Gift Box'),
 (SELECT id FROM origins WHERE country_name=N'Bỉ'),
 (SELECT id FROM brands WHERE brand_name=N'Godiva'), 22, 50),

(N'LINDT-TRUFFLE', N'Lindt Lindor Truffle Assorted', N'Hộp truffle Lindt mix vị: đen, sữa, trắng, dâu', 320000, 45, 200, N'18-22°C', 1,
 (SELECT id FROM categories WHERE category_name=N'Praline & Truffle'),
 (SELECT id FROM origins WHERE country_name=N'Thụy Sĩ'),
 (SELECT id FROM brands WHERE brand_name=N'Lindt'), 67, 120);

INSERT INTO Inventory_Batches (product_id, batch_code, import_date, manufacture_date, expiry_date, import_quantity, current_quantity, status)
VALUES 
((SELECT id FROM Products WHERE sku='GODIVA-DARK72'), 'BATCH-GODIVA-DARK72-01', GETDATE(), '2025-01-01', '2027-01-01', 100, 100, 'DANG_DUNG'),
((SELECT id FROM Products WHERE sku='GODIVA-MILK'),   'BATCH-GODIVA-MILK-01',   GETDATE(), '2025-01-01', '2027-01-01', 100, 100, 'DANG_DUNG'),
((SELECT id FROM Products WHERE sku='LINDT-DARK85'),  'BATCH-LINDT-DARK85-01',  GETDATE(), '2025-01-01', '2025-04-04', 150, 150, 'DANG_DUNG'),
((SELECT id FROM Products WHERE sku='LINDT-WHITE'),   'BATCH-LINDT-WHITE-01',   GETDATE(), '2025-01-01', '2027-01-01', 80,  80,  'DANG_DUNG'),
((SELECT id FROM Products WHERE sku='VALRHONA-P125'), 'BATCH-VALRHONA-P125-01', GETDATE(), '2025-01-01', '2027-01-01', 60,  60,  'DANG_DUNG'),
((SELECT id FROM Products WHERE sku='MEIJI-MILK'),    'BATCH-MEIJI-MILK-01',    GETDATE(), '2025-01-01', '2027-01-01', 200, 200, 'DANG_DUNG'),
((SELECT id FROM Products WHERE sku='GODIVA-GIFT'),   'BATCH-GODIVA-GIFT-01',   GETDATE(), '2025-01-01', '2027-01-01', 50,  50,  'DANG_DUNG'),
((SELECT id FROM Products WHERE sku='LINDT-TRUFFLE'), 'BATCH-LINDT-TRUFFLE-01', GETDATE(), '2025-01-01', '2027-01-01', 120, 120, 'DANG_DUNG');

select*from Products
select*from Shipping_Zones
select*from Inventory_Batches
select*from Brands
select*from Categories

