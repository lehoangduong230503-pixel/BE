# 🍫 Chocolate Shop Backend API

Spring Boot backend cho website bán socola nhập khẩu.

## 📦 Cấu trúc Package

```
com.chocolateshop
├── config/                  # SecurityConfig, WebConfig (CORS)
├── controller/              # REST API endpoints
│   ├── AuthController       # /api/auth/**
│   ├── UserController       # /api/me/**, /api/admin/users/**
│   ├── ProductController    # /api/products/**, /api/admin/products/**
│   ├── CartController       # /api/cart/**
│   ├── OrderController      # /api/orders/**, /api/admin/orders/**
│   ├── InventoryController  # /api/admin/inventory/**
│   ├── ReturnRefundController # /api/returns/**, /api/admin/returns/**
│   ├── ReportController     # /api/admin/reports/**
│   ├── ShippingZoneController
│   ├── CategoryController
│   ├── OriginController
│   └── BrandController
├── dto/
│   ├── request/             # DTO nhận dữ liệu từ client
│   └── response/            # DTO trả về cho client
├── entity/                  # JPA Entities (ánh xạ với DB)
├── enums/                   # Enum: RoleName, OrderStatus, PaymentMethod...
├── exception/               # AppException, GlobalExceptionHandler
├── repository/              # JPA Repositories
├── security/                # JWT, UserDetailsService
├── service/                 # Interface services
│   └── impl/                # Implementations + Scheduler
└── util/                    # SecurityUtils, OrderCodeGenerator
```

## 🚀 Chạy Project

### Yêu cầu
- Java 17+
- Maven 3.8+
- SQL Server (local hoặc Docker)

### Cấu hình DB
Sửa file `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=chocolate_shop_db;...
spring.datasource.username=sa
spring.datasource.password=YourPassword123
```

### Tạo Database
```sql
CREATE DATABASE chocolate_shop_db;
```

### Chạy
```bash
mvn spring-boot:run
```

## 🔐 Phân quyền

| Role     | Quyền                                              |
|----------|----------------------------------------------------|
| CUSTOMER | Đăng ký, đặt hàng, giỏ hàng, xem đơn cá nhân     |
| STAFF    | CUSTOMER + quản lý sản phẩm, đơn hàng, kho, hoàn tiền |
| ADMIN    | STAFF + báo cáo, quản lý tài khoản nhân viên       |

## 📋 API Endpoints chính

### Authentication
- `POST /api/auth/register` – Đăng ký
- `POST /api/auth/login` – Đăng nhập (trả về JWT)
- `POST /api/auth/forgot-password` – Quên mật khẩu
- `POST /api/auth/reset-password` – Đặt lại mật khẩu

### Sản phẩm (Public)
- `GET /api/products` – Danh sách (có phân trang, sort)
- `GET /api/products/{id}` – Chi tiết
- `GET /api/products/category/{id}` – Theo danh mục
- `GET /api/products/origin/{id}` – Theo xuất xứ
- `GET /api/products/search?keyword=` – Tìm kiếm

### Giỏ hàng (CUSTOMER)
- `GET /api/cart` – Xem giỏ
- `POST /api/cart/items` – Thêm sản phẩm
- `PUT /api/cart/items/{id}?quantity=` – Cập nhật số lượng
- `DELETE /api/cart/items/{id}` – Xóa sản phẩm

### Đơn hàng
- `POST /api/orders` – Đặt hàng
- `GET /api/orders/my` – Đơn của tôi
- `GET /api/orders/{code}` – Chi tiết đơn
- `POST /api/orders/{code}/payment-evidence` – Upload minh chứng chuyển khoản

### Admin - Đơn hàng
- `GET /api/admin/orders?status=` – Danh sách đơn
- `PATCH /api/admin/orders/{code}/approve` – Duyệt đơn
- `PATCH /api/admin/orders/{code}/cancel` – Hủy đơn
- `PATCH /api/admin/orders/{code}/status?newStatus=` – Cập nhật trạng thái
- `PATCH /api/admin/orders/{code}/cod-received` – Xác nhận nhận COD

### Admin - Báo cáo
- `GET /api/admin/reports/revenue?month=&year=` – Báo cáo doanh thu
- `GET /api/admin/reports/revenue/export` – Xuất Excel doanh thu
- `GET /api/admin/reports/inventory?month=&year=` – Tồn kho
- `GET /api/admin/reports/inventory/export` – Xuất Excel tồn kho
- `GET /api/admin/reports/order-count?date=` – Số đơn theo ngày
- `GET /api/admin/reports/order-count/export` – Xuất Excel số đơn

## 📌 Tài khoản Admin mặc định
- Email: `admin@chocolateshop.com`
- Password: `Admin@123`
