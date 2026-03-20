



CREATE TABLE Roles (
    id        INT PRIMARY KEY,
    role_name NVARCHAR(50) NOT NULL UNIQUE   -- ADMIN | STAFF | CUSTOMER
);


CREATE TABLE Users (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    username   VARCHAR(50)   NOT NULL UNIQUE,
    password   VARCHAR(255)  NOT NULL,
    full_name  NVARCHAR(100),
    phone      VARCHAR(15),
    email      VARCHAR(100),
    role_id    INT           NOT NULL REFERENCES Roles(id),
    is_active  BIT           NOT NULL DEFAULT 1,
    created_at DATETIME      NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME
);

CREATE TABLE Shipping_Zones (
    id             INT IDENTITY(1,1) PRIMARY KEY,
    city_name      NVARCHAR(100) NOT NULL UNIQUE,
    fee            DECIMAL(18,2) NOT NULL,
    distance_group NVARCHAR(50)  NOT NULL
    -- Nội thành | Ngoại thành gần | Ngoại thành xa
);

CREATE TABLE Addresses (
    id              INT IDENTITY(1,1) PRIMARY KEY,
    user_id         INT           NOT NULL REFERENCES Users(id),
    city_id         INT           NOT NULL REFERENCES Shipping_Zones(id),
    address_detail  NVARCHAR(255) NOT NULL,
    is_default      BIT           NOT NULL DEFAULT 0
);

CREATE TABLE Categories (
    id            INT IDENTITY(1,1) PRIMARY KEY,
    category_name NVARCHAR(100) NOT NULL UNIQUE
);


CREATE TABLE Origins (
    id           INT IDENTITY(1,1) PRIMARY KEY,
    country_name NVARCHAR(100) NOT NULL UNIQUE
);


CREATE TABLE Brands (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    brand_name NVARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE Products (
    id                INT IDENTITY(1,1) PRIMARY KEY,
    sku               VARCHAR(50)   NOT NULL UNIQUE,
    name              NVARCHAR(200) NOT NULL,
    description       NVARCHAR(MAX),
    price             DECIMAL(18,2) NOT NULL,
    main_image        VARCHAR(255),
    weight            INT,
    sold_count        INT           NOT NULL DEFAULT 0,
    total_stock       INT           NOT NULL DEFAULT 0,
    cacao_percent     INT,
    storage_condition NVARCHAR(255),
    category_id       INT           NOT NULL REFERENCES Categories(id),
    origin_id         INT           NOT NULL REFERENCES Origins(id),
    brand_id          INT           NOT NULL REFERENCES Brands(id),
    is_active         BIT           NOT NULL DEFAULT 1
);

CREATE TABLE Inventory_Batches (
    id               INT IDENTITY(1,1) PRIMARY KEY,
    product_id       INT          NOT NULL REFERENCES Products(id),
    batch_code       VARCHAR(50)  NOT NULL UNIQUE,   -- DDMMYYYY_NNN
    import_date      DATETIME     NOT NULL,
    manufacture_date DATETIME     NOT NULL,
    expiry_date      DATETIME     NOT NULL,
    import_quantity  INT          NOT NULL,
    current_quantity INT          NOT NULL,
	status           VARCHAR(50)  NOT NULL DEFAULT 'DANG_DUNG'
)
CREATE TABLE Carts (
    id      INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL UNIQUE REFERENCES Users(id)
);

CREATE TABLE Cart_Items (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    cart_id    INT NOT NULL REFERENCES Carts(id),
    product_id INT NOT NULL REFERENCES Products(id),
    quantity   INT NOT NULL DEFAULT 1,
    UNIQUE (cart_id, product_id)
);


CREATE TABLE Orders (
    id                        INT IDENTITY(1,1) PRIMARY KEY,
    order_code                VARCHAR(20)   NOT NULL UNIQUE,
    user_id                   INT           NOT NULL REFERENCES Users(id),
    recipient_name            NVARCHAR(100) NOT NULL,
    recipient_phone           VARCHAR(15)   NOT NULL,
    shipping_address_snapshot NVARCHAR(MAX) NOT NULL,
    subtotal                  DECIMAL(18,2) NOT NULL,
    vat_rate                  DECIMAL(5,2)  NOT NULL DEFAULT 8.00,
    vat_amount                DECIMAL(18,2) NOT NULL,
    shipping_fee              DECIMAL(18,2) NOT NULL,
    total_amount              DECIMAL(18,2) NOT NULL,
    order_status              NVARCHAR(50)  NOT NULL DEFAULT N'Chờ xử lý',
    -- Chờ xử lý | Đang đóng gói | Đang giao | Đã giao | Đã hủy
    created_at                DATETIME      NOT NULL DEFAULT GETDATE(),
    confirmed_at              DATETIME,
    shipped_at                DATETIME,
    completed_at              DATETIME
);

CREATE TABLE Order_Items (
    id                INT IDENTITY(1,1) PRIMARY KEY,
    order_id          INT          NOT NULL REFERENCES Orders(id),
    product_id        INT          NOT NULL REFERENCES Products(id),
    batch_id          INT          NOT NULL REFERENCES Inventory_Batches(id),
    quantity          INT          NOT NULL,
    price_at_purchase DECIMAL(18,2) NOT NULL
);

CREATE TABLE Payments (
    id             INT IDENTITY(1,1) PRIMARY KEY,
    order_id       INT           NOT NULL UNIQUE REFERENCES Orders(id),
    payment_method NVARCHAR(50)  NOT NULL,
    amount         DECIMAL(18,2) NOT NULL,
    payment_status NVARCHAR(50)  NOT NULL DEFAULT N'Chờ xử lý',
    -- Chờ xử lý | Đã thanh toán | Hoàn tiền
    evidence_image VARCHAR(255),
    paid_at        DATETIME,
    cod_received   BIT           NOT NULL,
    cod_received_at   DATETIME
);

CREATE TABLE Order_Logs (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    order_id    INT          NOT NULL REFERENCES Orders(id),
    from_status NVARCHAR(50),
    to_status   NVARCHAR(50) NOT NULL,
    updated_by  INT          NOT NULL REFERENCES Users(id),
    log_time    DATETIME     NOT NULL DEFAULT GETDATE()
);



CREATE TABLE Returns_Refunds (
    id               INT IDENTITY(1,1) PRIMARY KEY,
    order_id         INT           NOT NULL REFERENCES Orders(id),
    reason           NVARCHAR(500) NOT NULL,
    refund_amount    DECIMAL(18,2),
    evidence_image   VARCHAR(255),
    refund_proof_img VARCHAR(255),
    refund_status    NVARCHAR(50)  NOT NULL DEFAULT N'Đang xử lý',
    -- Đang xử lý | Đã hoàn tiền | Từ chối
    handled_by       INT           REFERENCES Users(id),
    created_at       DATETIME      NOT NULL DEFAULT GETDATE(),
    completed_at     DATETIME
);


