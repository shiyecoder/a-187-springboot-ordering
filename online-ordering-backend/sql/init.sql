-- ============================================================
-- 网上订餐系统数据库初始化脚本
-- 数据库名称: online_ordering
-- 创建时间: 2026-04-15
-- 说明: 包含所有表结构、菜单权限、角色分配及测试数据
-- ============================================================

-- 创建数据库（如果不存在）并设置字符集为utf8mb4
DROP DATABASE IF EXISTS online_ordering;
CREATE DATABASE online_ordering DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE online_ordering;

-- ============================================================
-- 一、系统管理相关表
-- ============================================================

-- -----------------------------------------------------------
-- 1. 用户表 sys_user
-- 说明: 存储系统所有用户信息，包括普通用户、商家、管理员
-- user_type: 1-普通用户 2-商家 3-管理员
-- gender: 0-未知 1-男 2-女
-- status: 0-禁用 1-正常
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键自增',
    username    VARCHAR(50)  NOT NULL                COMMENT '登录用户名，唯一',
    password    VARCHAR(100) NOT NULL                COMMENT '登录密码，MD5加密存储',
    nickname    VARCHAR(50)  DEFAULT NULL            COMMENT '用户昵称/显示名称',
    phone       VARCHAR(20)  DEFAULT NULL            COMMENT '手机号码',
    email       VARCHAR(100) DEFAULT NULL            COMMENT '电子邮箱',
    avatar      VARCHAR(255) DEFAULT NULL            COMMENT '用户头像URL地址',
    gender      TINYINT      DEFAULT 0               COMMENT '性别: 0-未知 1-男 2-女',
    status      TINYINT      DEFAULT 1               COMMENT '账号状态: 0-禁用 1-正常',
    user_type   TINYINT      NOT NULL DEFAULT 1      COMMENT '用户类型: 1-普通用户 2-商家 3-管理员',
    balance     DECIMAL(10,2) NOT NULL DEFAULT 0.00  COMMENT '账户余额（元）',
    pay_password VARCHAR(100) DEFAULT NULL           COMMENT '支付密码（MD5加密）',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 用户余额流水表
DROP TABLE IF EXISTS user_balance_log;
CREATE TABLE user_balance_log (
    id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '流水ID',
    user_id         BIGINT        NOT NULL                COMMENT '用户ID',
    type            TINYINT       NOT NULL                COMMENT '类型: 1-充值 2-消费 3-退款 4-调整',
    amount          DECIMAL(10,2) NOT NULL                COMMENT '变动金额（正数：增加；负数：减少）',
    balance_after   DECIMAL(10,2) NOT NULL                COMMENT '变动后余额',
    related_order_id BIGINT       DEFAULT NULL            COMMENT '关联订单ID',
    remark          VARCHAR(255)  DEFAULT NULL            COMMENT '备注',
    create_time     DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户余额流水表';

-- -----------------------------------------------------------
-- 2. 角色表 sys_role
-- 说明: 定义系统角色（管理员、商家、普通用户）
-- status: 0-禁用 1-正常
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID，主键自增',
    role_name   VARCHAR(50)  NOT NULL                COMMENT '角色名称（中文）',
    role_key    VARCHAR(50)  NOT NULL                COMMENT '角色标识（英文key）',
    status      TINYINT      DEFAULT 1               COMMENT '角色状态: 0-禁用 1-正常',
    remark      VARCHAR(255) DEFAULT NULL            COMMENT '角色描述/备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

-- -----------------------------------------------------------
-- 3. 菜单表 sys_menu
-- 说明: 系统菜单/权限树，支持多级菜单
-- menu_type: M-目录 C-菜单 F-按钮
-- visible: 0-隐藏 1-显示
-- status: 0-禁用 1-正常
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '菜单ID，主键自增',
    menu_name   VARCHAR(50)  NOT NULL                COMMENT '菜单名称',
    parent_id   BIGINT       DEFAULT 0               COMMENT '父菜单ID，0表示顶级菜单',
    order_num   INT          DEFAULT 0               COMMENT '排序号，值越小越靠前',
    path        VARCHAR(200) DEFAULT NULL            COMMENT '路由地址/前端路径',
    component   VARCHAR(200) DEFAULT NULL            COMMENT '前端组件路径',
    menu_type   CHAR(1)      DEFAULT 'C'             COMMENT '菜单类型: M-目录 C-菜单 F-按钮',
    visible     TINYINT      DEFAULT 1               COMMENT '是否可见: 0-隐藏 1-显示',
    icon        VARCHAR(100) DEFAULT NULL            COMMENT '菜单图标',
    status      TINYINT      DEFAULT 1               COMMENT '菜单状态: 0-禁用 1-正常',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统菜单权限表';

-- -----------------------------------------------------------
-- 4. 用户角色关联表 sys_user_role
-- 说明: 用户与角色的多对多关系
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- -----------------------------------------------------------
-- 5. 角色菜单关联表 sys_role_menu
-- 说明: 角色与菜单的多对多关系，控制角色能看到哪些菜单
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ============================================================
-- 二、商家与菜品相关表
-- ============================================================

-- -----------------------------------------------------------
-- 6. 商家表 merchant
-- 说明: 商家/店铺详细信息
-- status: 0-待审核 1-已通过 2-已拒绝
-- -----------------------------------------------------------
DROP TABLE IF EXISTS merchant;
CREATE TABLE merchant (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '商家ID，主键自增',
    user_id        BIGINT        NOT NULL                COMMENT '关联的用户ID（sys_user表）',
    store_name     VARCHAR(100)  NOT NULL                COMMENT '店铺名称',
    store_logo     VARCHAR(255)  DEFAULT NULL            COMMENT '店铺Logo图片URL',
    store_image    VARCHAR(255)  DEFAULT NULL            COMMENT '店铺封面图片URL',
    description    VARCHAR(500)  DEFAULT NULL            COMMENT '店铺简介/描述',
    address        VARCHAR(255)  DEFAULT NULL            COMMENT '店铺地址',
    phone          VARCHAR(20)   DEFAULT NULL            COMMENT '店铺联系电话',
    business_hours VARCHAR(100)  DEFAULT NULL            COMMENT '营业时间，如 08:00-22:00',
    status         TINYINT       DEFAULT 0               COMMENT '审核状态: 0-待审核 1-已通过 2-已拒绝',
    rating         DECIMAL(2,1)  DEFAULT 5.0             COMMENT '店铺评分，1.0-5.0',
    monthly_sales  INT           DEFAULT 0               COMMENT '月销量',
    min_price      DECIMAL(10,2) DEFAULT 0.00            COMMENT '起送价格',
    delivery_fee   DECIMAL(10,2) DEFAULT 0.00            COMMENT '配送费',
    create_time    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家店铺表';

-- -----------------------------------------------------------
-- 7. 菜品分类表 dish_category
-- 说明: 每个商家自定义的菜品分类
-- status: 0-禁用 1-正常
-- -----------------------------------------------------------
DROP TABLE IF EXISTS dish_category;
CREATE TABLE dish_category (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID，主键自增',
    merchant_id   BIGINT      NOT NULL                COMMENT '所属商家ID',
    category_name VARCHAR(50) NOT NULL                COMMENT '分类名称',
    sort_order    INT         DEFAULT 0               COMMENT '排序号，值越小越靠前',
    status        TINYINT     DEFAULT 1               COMMENT '分类状态: 0-禁用 1-正常',
    create_time   DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_merchant_id (merchant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

-- -----------------------------------------------------------
-- 8. 菜品表 dish
-- 说明: 商家的具体菜品信息
-- status: 0-下架 1-上架
-- -----------------------------------------------------------
DROP TABLE IF EXISTS dish;
CREATE TABLE dish (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '菜品ID，主键自增',
    merchant_id    BIGINT        NOT NULL                COMMENT '所属商家ID',
    category_id    BIGINT        NOT NULL                COMMENT '所属分类ID',
    dish_name      VARCHAR(100)  NOT NULL                COMMENT '菜品名称',
    image          VARCHAR(255)  DEFAULT NULL            COMMENT '菜品图片URL',
    price          DECIMAL(10,2) NOT NULL                COMMENT '当前售价',
    original_price DECIMAL(10,2) DEFAULT NULL            COMMENT '原价（用于显示折扣）',
    description    VARCHAR(500)  DEFAULT NULL            COMMENT '菜品描述/介绍',
    sales          INT           DEFAULT 0               COMMENT '累计销量',
    status         TINYINT       DEFAULT 1               COMMENT '上架状态: 0-下架 1-上架',
    create_time    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_merchant_id (merchant_id),
    KEY idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- ============================================================
-- 三、购物与订单相关表
-- ============================================================

-- -----------------------------------------------------------
-- 9. 购物车表 cart
-- 说明: 用户的购物车条目，每条记录对应一个菜品
-- -----------------------------------------------------------
DROP TABLE IF EXISTS cart;
CREATE TABLE cart (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '购物车记录ID，主键自增',
    user_id     BIGINT   NOT NULL                COMMENT '用户ID',
    merchant_id BIGINT   NOT NULL                COMMENT '商家ID（冗余字段，方便按店铺分组）',
    dish_id     BIGINT   NOT NULL                COMMENT '菜品ID',
    quantity    INT      NOT NULL DEFAULT 1       COMMENT '数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加入购物车时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- -----------------------------------------------------------
-- 10. 收货地址表 address
-- 说明: 用户的收货地址，支持设置默认地址
-- is_default: 0-否 1-是
-- -----------------------------------------------------------
DROP TABLE IF EXISTS address;
CREATE TABLE address (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '地址ID，主键自增',
    user_id        BIGINT       NOT NULL                COMMENT '用户ID',
    contact_name   VARCHAR(50)  NOT NULL                COMMENT '联系人姓名',
    contact_phone  VARCHAR(20)  NOT NULL                COMMENT '联系人电话',
    address        VARCHAR(255) NOT NULL                COMMENT '地址（省市区）',
    detail_address VARCHAR(255) DEFAULT NULL            COMMENT '详细地址（门牌号等）',
    is_default     TINYINT      DEFAULT 0               COMMENT '是否默认地址: 0-否 1-是',
    create_time    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- -----------------------------------------------------------
-- 11. 订单表 orders
-- 说明: 用户下单后生成的主订单记录
-- status: 0-待支付 1-已支付待接单 2-已接单 3-配送中 4-已完成 5-已取消 6-已退款
-- -----------------------------------------------------------
DROP TABLE IF EXISTS orders;
CREATE TABLE orders (
    id               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单ID，主键自增',
    order_no         VARCHAR(50)   NOT NULL                COMMENT '订单编号，唯一',
    user_id          BIGINT        NOT NULL                COMMENT '下单用户ID',
    merchant_id      BIGINT        NOT NULL                COMMENT '商家ID',
    address_id       BIGINT        DEFAULT NULL            COMMENT '收货地址ID',
    total_amount     DECIMAL(10,2) NOT NULL                COMMENT '商品总金额',
    delivery_fee     DECIMAL(10,2) DEFAULT 0.00            COMMENT '配送费',
    pay_amount       DECIMAL(10,2) NOT NULL                COMMENT '实际支付金额（总金额+配送费）',
    status           TINYINT       DEFAULT 0               COMMENT '订单状态: 0-待支付 1-已支付待接单 2-已接单 3-配送中 4-已完成 5-已取消 6-已退款',
    reviewed         TINYINT       NOT NULL DEFAULT 0      COMMENT '是否已评价: 0-否 1-是',
    refunded         TINYINT       NOT NULL DEFAULT 0      COMMENT '是否已退款: 0-否 1-是',
    urge_count       INT           NOT NULL DEFAULT 0      COMMENT '用户催单次数',
    last_urge_time   DATETIME      DEFAULT NULL            COMMENT '最近一次催单时间',
    pay_time         DATETIME      DEFAULT NULL            COMMENT '支付时间',
    delivery_time    DATETIME      DEFAULT NULL            COMMENT '开始配送时间',
    complete_time    DATETIME      DEFAULT NULL            COMMENT '订单完成时间',
    cancel_time      DATETIME      DEFAULT NULL            COMMENT '取消时间',
    cancel_reason    VARCHAR(255)  DEFAULT NULL            COMMENT '取消原因',
    remark           VARCHAR(255)  DEFAULT NULL            COMMENT '用户备注（如：少放辣）',
    contact_name     VARCHAR(50)   DEFAULT NULL            COMMENT '收货人姓名（快照）',
    contact_phone    VARCHAR(20)   DEFAULT NULL            COMMENT '收货人电话（快照）',
    delivery_address VARCHAR(255)  DEFAULT NULL            COMMENT '配送地址（快照）',
    create_time      DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_id (user_id),
    KEY idx_merchant_id (merchant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- -----------------------------------------------------------
-- 12. 订单明细表 order_item
-- 说明: 订单中包含的每个菜品条目（快照方式保存菜品信息）
-- -----------------------------------------------------------
DROP TABLE IF EXISTS order_item;
CREATE TABLE order_item (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '明细ID，主键自增',
    order_id    BIGINT        NOT NULL                COMMENT '所属订单ID',
    dish_id     BIGINT        NOT NULL                COMMENT '菜品ID',
    dish_name   VARCHAR(100)  NOT NULL                COMMENT '菜品名称（快照）',
    dish_image  VARCHAR(255)  DEFAULT NULL            COMMENT '菜品图片（快照）',
    price       DECIMAL(10,2) NOT NULL                COMMENT '下单时单价（快照）',
    quantity    INT           NOT NULL DEFAULT 1       COMMENT '购买数量',
    subtotal    DECIMAL(10,2) NOT NULL                COMMENT '小计金额（单价×数量）',
    create_time DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ============================================================
-- 四、评价、投诉、公告、收藏相关表
-- ============================================================

-- -----------------------------------------------------------
-- 13. 评价表 review
-- 说明: 用户对已完成订单的评价
-- rating: 1-5分
-- status: 0-待审核 1-已通过 2-已屏蔽
-- -----------------------------------------------------------
DROP TABLE IF EXISTS review;
CREATE TABLE review (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评价ID，主键自增',
    order_id    BIGINT       NOT NULL                COMMENT '关联订单ID',
    user_id     BIGINT       NOT NULL                COMMENT '评价用户ID',
    merchant_id BIGINT       NOT NULL                COMMENT '被评价商家ID',
    rating      TINYINT      NOT NULL                COMMENT '评分: 1-5分',
    content     VARCHAR(500) DEFAULT NULL            COMMENT '评价内容',
    images      VARCHAR(1000) DEFAULT NULL           COMMENT '评价图片，多张以逗号分隔',
    reply       VARCHAR(500) DEFAULT NULL            COMMENT '商家回复内容',
    reply_time  DATETIME     DEFAULT NULL            COMMENT '商家回复时间',
    status      TINYINT      DEFAULT 1               COMMENT '评价状态: 0-待审核 1-已通过 2-已屏蔽',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_order_id (order_id),
    KEY idx_merchant_id (merchant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- -----------------------------------------------------------
-- 14. 投诉表 complaint
-- 说明: 用户对商家或订单的投诉
-- type: 1-食品质量 2-配送问题 3-服务态度
-- status: 0-待处理 1-处理中 2-已处理
-- -----------------------------------------------------------
DROP TABLE IF EXISTS complaint;
CREATE TABLE complaint (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '投诉ID，主键自增',
    user_id     BIGINT       NOT NULL                COMMENT '投诉用户ID',
    merchant_id BIGINT       DEFAULT NULL            COMMENT '被投诉商家ID',
    order_id    BIGINT       DEFAULT NULL            COMMENT '关联订单ID',
    type        TINYINT      NOT NULL                COMMENT '投诉类型: 1-食品质量 2-配送问题 3-服务态度',
    content     VARCHAR(500) NOT NULL                COMMENT '投诉内容描述',
    images      VARCHAR(1000) DEFAULT NULL           COMMENT '投诉图片，多张以逗号分隔',
    status      TINYINT      DEFAULT 0               COMMENT '处理状态: 0-待处理 1-处理中 2-已处理',
    reply       VARCHAR(500) DEFAULT NULL            COMMENT '处理回复内容',
    reply_time  DATETIME     DEFAULT NULL            COMMENT '回复时间',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_merchant_id (merchant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投诉表';

-- -----------------------------------------------------------
-- 15. 公告表 announcement
-- 说明: 系统公告和活动通知
-- type: 1-系统公告 2-活动通知
-- status: 0-草稿 1-已发布
-- -----------------------------------------------------------
DROP TABLE IF EXISTS announcement;
CREATE TABLE announcement (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '公告ID，主键自增',
    title       VARCHAR(200) NOT NULL                COMMENT '公告标题',
    content     TEXT         NOT NULL                COMMENT '公告内容',
    image       VARCHAR(500) DEFAULT NULL            COMMENT '轮播图URL（首页轮播展示）',
    type        TINYINT      NOT NULL DEFAULT 1      COMMENT '公告类型: 1-系统公告 2-活动通知',
    status      TINYINT      DEFAULT 0               COMMENT '发布状态: 0-草稿 1-已发布',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- -----------------------------------------------------------
-- 16. 收藏表 favorite
-- 说明: 用户收藏的商家
-- -----------------------------------------------------------
DROP TABLE IF EXISTS favorite;
CREATE TABLE favorite (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '收藏ID，主键自增',
    user_id     BIGINT   NOT NULL                COMMENT '用户ID',
    merchant_id BIGINT   NOT NULL                COMMENT '商家ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_merchant (user_id, merchant_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- ============================================================
-- 五、插入基础数据 - 角色
-- ============================================================

-- 三种角色：管理员、商家、普通用户
INSERT INTO sys_role (id, role_name, role_key, status, remark, create_time, update_time) VALUES
(1, '管理员', 'admin',    1, '系统管理员，拥有所有权限',       '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(2, '商家',   'merchant', 1, '商家角色，管理自己的店铺和菜品', '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(3, '普通用户', 'user',   1, '普通用户，可浏览下单',          '2026-01-15 09:00:00', '2026-01-15 09:00:00');

-- ============================================================
-- 六、插入基础数据 - 菜单
-- ============================================================

-- ------------- 管理员菜单 (id: 1-12) -------------
-- 管理员首页
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, menu_type, visible, icon, status, create_time, update_time) VALUES
(1,  '首页',     0, 1,  '/admin/dashboard',     'admin/Dashboard',     'C', 1, 'el-icon-s-home',      1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(2,  '用户管理', 0, 2,  '/admin/users',         'admin/Users',         'C', 1, 'el-icon-user',        1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(3,  '商家管理', 0, 3,  '/admin/merchants',     'admin/Merchants',     'C', 1, 'el-icon-s-shop',      1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(4,  '订单管理', 0, 4,  '/admin/orders',        'admin/Orders',        'C', 1, 'el-icon-s-order',     1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(5,  '菜品管理', 0, 5,  '/admin/dishes',        'admin/Dishes',        'C', 1, 'el-icon-food',        1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(6,  '评价管理', 0, 6,  '/admin/reviews',       'admin/Reviews',       'C', 1, 'el-icon-chat-dot-round', 1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(7,  '投诉管理', 0, 7,  '/admin/complaints',    'admin/Complaints',    'C', 1, 'el-icon-warning',     1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(8,  '公告管理', 0, 8,  '/admin/announcements', 'admin/Announcements', 'C', 1, 'el-icon-bell',        1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
-- 系统管理（目录类型，包含子菜单）
(9,  '系统管理', 0, 9,  '/admin/system',        NULL,                  'M', 1, 'el-icon-setting',     1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(10, '角色管理', 9, 1,  '/admin/roles',         'admin/Roles',         'C', 1, 'el-icon-s-custom',    1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(11, '菜单管理', 9, 2,  '/admin/menus',         'admin/Menus',         'C', 0, 'el-icon-menu',        1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(12, '分配菜单', 9, 3,  '/admin/role-menus',    'admin/RoleMenus',     'C', 0, 'el-icon-s-tools',     1, '2026-01-15 09:00:00', '2026-01-15 09:00:00');

-- ------------- 商家菜单 (id: 13-18) -------------
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, menu_type, visible, icon, status, create_time, update_time) VALUES
(13, '首页',     0, 1, '/merchant/dashboard',  'merchant/Dashboard',  'C', 1, 'el-icon-s-home',      1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(14, '店铺管理', 0, 2, '/merchant/store',      'merchant/Store',      'C', 1, 'el-icon-s-shop',      1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(15, '菜品分类', 0, 3, '/merchant/categories', 'merchant/Categories', 'C', 1, 'el-icon-s-grid',      1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(16, '菜品管理', 0, 4, '/merchant/dishes',     'merchant/Dishes',     'C', 1, 'el-icon-food',        1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(17, '订单管理', 0, 5, '/merchant/orders',     'merchant/Orders',     'C', 1, 'el-icon-s-order',     1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(18, '评价管理', 0, 6, '/merchant/reviews',    'merchant/Reviews',    'C', 1, 'el-icon-chat-dot-round', 1, '2026-01-15 09:00:00', '2026-01-15 09:00:00');

-- ------------- 用户菜单 (id: 19-25) -------------
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, menu_type, visible, icon, status, create_time, update_time) VALUES
(19, '首页',     0, 1, '/user/home',       'user/Home',       'C', 1, 'el-icon-s-home',         1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(20, '购物车',   0, 2, '/user/cart',       'user/Cart',       'C', 1, 'el-icon-shopping-cart-2', 1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(21, '我的订单', 0, 3, '/user/orders',     'user/Orders',     'C', 1, 'el-icon-s-order',        1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(22, '收货地址', 0, 4, '/user/addresses',  'user/Addresses',  'C', 1, 'el-icon-location',       1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(23, '我的收藏', 0, 5, '/user/favorites',  'user/Favorites',  'C', 1, 'el-icon-star-off',       1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(24, '我的评价', 0, 6, '/user/reviews',    'user/Reviews',    'C', 1, 'el-icon-chat-dot-round', 1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(25, '投诉反馈', 0, 7, '/user/complaints', 'user/Complaints', 'C', 1, 'el-icon-warning',        1, '2026-01-15 09:00:00', '2026-01-15 09:00:00');

-- ============================================================
-- 七、角色菜单关联 - 分配菜单权限给各角色
-- ============================================================

-- 管理员角色拥有所有管理员菜单（id: 1-12）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12);

-- 商家角色拥有商家菜单（id: 13-18）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 13), (2, 14), (2, 15), (2, 16), (2, 17), (2, 18);

-- 普通用户角色拥有用户菜单（id: 19-25）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3, 19), (3, 20), (3, 21), (3, 22), (3, 23), (3, 24), (3, 25);

-- ============================================================
-- 八、插入测试数据 - 用户
-- 所有用户密码均为 123456，MD5值: e10adc3949ba59abbe56e057f20f883e
-- ============================================================

-- 3个管理员用户 (user_type=3)
INSERT INTO sys_user (id, username, password, nickname, phone, email, avatar, gender, status, user_type, create_time, update_time) VALUES
(1,  'admin',    'e10adc3949ba59abbe56e057f20f883e', '超级管理员', '13800000001', 'admin@ordering.com',  NULL, 1, 1, 3, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(2,  'admin2',   'e10adc3949ba59abbe56e057f20f883e', '管理员小李', '13800000002', 'admin2@ordering.com', NULL, 1, 1, 3, '2026-01-18 10:30:00', '2026-01-18 10:30:00'),
(3,  'admin3',   'e10adc3949ba59abbe56e057f20f883e', '管理员小张', '13800000003', 'admin3@ordering.com', NULL, 2, 1, 3, '2026-01-20 14:00:00', '2026-01-20 14:00:00');

-- 5个商家用户 (user_type=2)
INSERT INTO sys_user (id, username, password, nickname, phone, email, avatar, gender, status, user_type, create_time, update_time) VALUES
(4,  'merchant1', 'e10adc3949ba59abbe56e057f20f883e', '美味轩老板',   '13900000001', 'merchant1@ordering.com', NULL, 1, 1, 2, '2026-01-22 09:00:00', '2026-01-22 09:00:00'),
(5,  'merchant2', 'e10adc3949ba59abbe56e057f20f883e', '香辣坊老板',   '13900000002', 'merchant2@ordering.com', NULL, 1, 1, 2, '2026-01-25 10:00:00', '2026-01-25 10:00:00'),
(6,  'merchant3', 'e10adc3949ba59abbe56e057f20f883e', '江南小厨掌柜', '13900000003', 'merchant3@ordering.com', NULL, 2, 1, 2, '2026-02-01 11:00:00', '2026-02-01 11:00:00'),
(7,  'merchant4', 'e10adc3949ba59abbe56e057f20f883e', '老北京掌柜',   '13900000004', 'merchant4@ordering.com', NULL, 1, 1, 2, '2026-02-05 09:30:00', '2026-02-05 09:30:00'),
(8,  'merchant5', 'e10adc3949ba59abbe56e057f20f883e', '鲜味阁店长',   '13900000005', 'merchant5@ordering.com', NULL, 2, 1, 2, '2026-02-10 14:00:00', '2026-02-10 14:00:00');

-- 8个普通用户 (user_type=1)
INSERT INTO sys_user (id, username, password, nickname, phone, email, avatar, gender, status, user_type, create_time, update_time) VALUES
(9,  'user1', 'e10adc3949ba59abbe56e057f20f883e', '吃货小王',   '13700000001', 'user1@ordering.com', NULL, 1, 1, 1, '2026-02-15 08:00:00', '2026-02-15 08:00:00'),
(10, 'user2', 'e10adc3949ba59abbe56e057f20f883e', '美食达人',   '13700000002', 'user2@ordering.com', NULL, 2, 1, 1, '2026-02-18 09:00:00', '2026-02-18 09:00:00'),
(11, 'user3', 'e10adc3949ba59abbe56e057f20f883e', '干饭人小陈', '13700000003', 'user3@ordering.com', NULL, 1, 1, 1, '2026-02-20 10:30:00', '2026-02-20 10:30:00'),
(12, 'user4', 'e10adc3949ba59abbe56e057f20f883e', '外卖达人',   '13700000004', 'user4@ordering.com', NULL, 2, 1, 1, '2026-02-25 11:00:00', '2026-02-25 11:00:00'),
(13, 'user5', 'e10adc3949ba59abbe56e057f20f883e', '小李同学',   '13700000005', 'user5@ordering.com', NULL, 1, 1, 1, '2026-03-01 14:00:00', '2026-03-01 14:00:00'),
(14, 'user6', 'e10adc3949ba59abbe56e057f20f883e', '加班族老赵', '13700000006', 'user6@ordering.com', NULL, 1, 1, 1, '2026-03-05 15:30:00', '2026-03-05 15:30:00'),
(15, 'user7', 'e10adc3949ba59abbe56e057f20f883e', '减肥中的我', '13700000007', 'user7@ordering.com', NULL, 2, 1, 1, '2026-03-10 16:00:00', '2026-03-10 16:00:00'),
(16, 'user8', 'e10adc3949ba59abbe56e057f20f883e', '吃遍天下',   '13700000008', 'user8@ordering.com', NULL, 1, 1, 1, '2026-03-15 08:30:00', '2026-03-15 08:30:00');

-- ============================================================
-- 九、用户角色关联
-- ============================================================

-- 管理员用户绑定管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 1), (3, 1);

-- 商家用户绑定商家角色
INSERT INTO sys_user_role (user_id, role_id) VALUES
(4, 2), (5, 2), (6, 2), (7, 2), (8, 2);

-- 普通用户绑定用户角色
INSERT INTO sys_user_role (user_id, role_id) VALUES
(9, 3), (10, 3), (11, 3), (12, 3), (13, 3), (14, 3), (15, 3), (16, 3);

-- 给所有普通用户初始化 100 元余额，支付密码默认 123456 (MD5: e10adc3949ba59abbe56e057f20f883e)
UPDATE sys_user
   SET balance = 100.00,
       pay_password = 'e10adc3949ba59abbe56e057f20f883e'
 WHERE user_type = 1;

-- ============================================================
-- 十、插入测试数据 - 商家店铺
-- ============================================================

INSERT INTO merchant (id, user_id, store_name, store_logo, store_image, description, address, phone, business_hours, status, rating, monthly_sales, min_price, delivery_fee, create_time, update_time) VALUES
(1, 4, '美味轩',       '/images/store/mwx_logo.jpg', '/images/store/mwx.jpg', '传承经典中餐，精选新鲜食材，匠心烹饪每一道菜品', '北京市朝阳区建国路88号', '010-88880001', '08:00-22:00', 1, 4.8, 1256, 20.00, 3.00, '2026-01-22 10:00:00', '2026-04-10 10:00:00'),
(2, 5, '香辣坊',       '/images/store/xlf_logo.jpg', '/images/store/xlf.jpg', '正宗川湘风味，麻辣鲜香，让您回味无穷',           '北京市海淀区中关村大街66号', '010-88880002', '09:00-23:00', 1, 4.5, 980,  15.00, 4.00, '2026-01-25 11:00:00', '2026-04-08 11:00:00'),
(3, 6, '江南小厨',     '/images/store/jnxc_logo.jpg', '/images/store/jnxc.jpg', '地道江南风味，清淡养生，小桥流水人家般的味道', '北京市西城区金融街28号', '010-88880003', '10:00-21:00', 1, 4.7, 756,  25.00, 5.00, '2026-02-01 12:00:00', '2026-04-05 12:00:00'),
(4, 7, '老北京涮肉',   '/images/store/lbj_logo.jpg', '/images/store/lbj.jpg', '百年老字号涮肉，铜锅炭火，地道北京味儿',        '北京市东城区南锣鼓巷12号', '010-88880004', '11:00-22:00', 1, 4.6, 632,  30.00, 0.00, '2026-02-05 10:30:00', '2026-04-01 10:30:00'),
(5, 8, '鲜味阁',       '/images/store/xwg_logo.jpg', '/images/store/xwg.jpg', '主打海鲜与粤式煲汤，新鲜直达，营养美味',        '北京市丰台区丽泽商务区9号', '010-88880005', '09:30-21:30', 1, 4.9, 520,  35.00, 6.00, '2026-02-10 15:00:00', '2026-03-28 15:00:00');

-- ============================================================
-- 十一、插入测试数据 - 菜品分类（每个商家3-4个分类）
-- ============================================================

-- 美味轩 (merchant_id=1) 的分类
INSERT INTO dish_category (id, merchant_id, category_name, sort_order, status, create_time, update_time) VALUES
(1,  1, '招牌热菜', 1, 1, '2026-01-23 09:00:00', '2026-01-23 09:00:00'),
(2,  1, '凉菜小食', 2, 1, '2026-01-23 09:00:00', '2026-01-23 09:00:00'),
(3,  1, '主食面点', 3, 1, '2026-01-23 09:00:00', '2026-01-23 09:00:00'),
(4,  1, '汤品饮料', 4, 1, '2026-01-23 09:00:00', '2026-01-23 09:00:00');

-- 香辣坊 (merchant_id=2) 的分类
INSERT INTO dish_category (id, merchant_id, category_name, sort_order, status, create_time, update_time) VALUES
(5,  2, '招牌川菜', 1, 1, '2026-01-26 09:00:00', '2026-01-26 09:00:00'),
(6,  2, '湘味特色', 2, 1, '2026-01-26 09:00:00', '2026-01-26 09:00:00'),
(7,  2, '主食',     3, 1, '2026-01-26 09:00:00', '2026-01-26 09:00:00');

-- 江南小厨 (merchant_id=3) 的分类
INSERT INTO dish_category (id, merchant_id, category_name, sort_order, status, create_time, update_time) VALUES
(8,  3, '江浙名菜', 1, 1, '2026-02-02 09:00:00', '2026-02-02 09:00:00'),
(9,  3, '精品点心', 2, 1, '2026-02-02 09:00:00', '2026-02-02 09:00:00'),
(10, 3, '时令汤羹', 3, 1, '2026-02-02 09:00:00', '2026-02-02 09:00:00'),
(11, 3, '饮品甜品', 4, 1, '2026-02-02 09:00:00', '2026-02-02 09:00:00');

-- 老北京涮肉 (merchant_id=4) 的分类
INSERT INTO dish_category (id, merchant_id, category_name, sort_order, status, create_time, update_time) VALUES
(12, 4, '涮肉拼盘', 1, 1, '2026-02-06 09:00:00', '2026-02-06 09:00:00'),
(13, 4, '蔬菜菌菇', 2, 1, '2026-02-06 09:00:00', '2026-02-06 09:00:00'),
(14, 4, '小料主食', 3, 1, '2026-02-06 09:00:00', '2026-02-06 09:00:00');

-- 鲜味阁 (merchant_id=5) 的分类
INSERT INTO dish_category (id, merchant_id, category_name, sort_order, status, create_time, update_time) VALUES
(15, 5, '招牌海鲜', 1, 1, '2026-02-11 09:00:00', '2026-02-11 09:00:00'),
(16, 5, '粤式煲汤', 2, 1, '2026-02-11 09:00:00', '2026-02-11 09:00:00'),
(17, 5, '港式点心', 3, 1, '2026-02-11 09:00:00', '2026-02-11 09:00:00'),
(18, 5, '饮品',     4, 1, '2026-02-11 09:00:00', '2026-02-11 09:00:00');

-- ============================================================
-- 十二、插入测试数据 - 菜品（每个商家8-12道菜）
-- ============================================================

-- ========== 美味轩 (merchant_id=1) 的菜品 ==========
INSERT INTO dish (id, merchant_id, category_id, dish_name, image, price, original_price, description, sales, status, create_time, update_time) VALUES
(1,  1, 1, '红烧狮子头',   '/images/dish/1_1.jpg',  38.00, 45.00, '精选五花肉手工制作，汤汁浓郁，入口即化', 326, 1, '2026-01-23 10:00:00', '2026-04-10 10:00:00'),
(2,  1, 1, '糖醋里脊',     '/images/dish/1_2.jpg',  32.00, 38.00, '外酥里嫩，酸甜可口，经典中式菜肴',       289, 1, '2026-01-23 10:00:00', '2026-04-10 10:00:00'),
(3,  1, 1, '宫保鸡丁',     '/images/dish/1_3.jpg',  28.00, 35.00, '花生酥脆鸡丁嫩滑，微辣口味老少皆宜',     412, 1, '2026-01-23 10:00:00', '2026-04-10 10:00:00'),
(4,  1, 2, '凉拌黄瓜',     '/images/dish/1_4.jpg',  12.00, NULL,  '新鲜黄瓜拍碎拌制，清爽开胃',             198, 1, '2026-01-23 10:00:00', '2026-04-10 10:00:00'),
(5,  1, 2, '口水鸡',       '/images/dish/1_5.jpg',  26.00, 30.00, '麻辣鲜香，鸡肉嫩滑多汁',                 156, 1, '2026-01-23 10:00:00', '2026-04-10 10:00:00'),
(6,  1, 3, '扬州炒饭',     '/images/dish/1_6.jpg',  16.00, NULL,  '粒粒分明，配料丰富，经典炒饭',           520, 1, '2026-01-23 10:00:00', '2026-04-10 10:00:00'),
(7,  1, 3, '葱油拌面',     '/images/dish/1_7.jpg',  14.00, NULL,  '葱香四溢，面条劲道弹牙',                 345, 1, '2026-01-23 10:00:00', '2026-04-10 10:00:00'),
(8,  1, 4, '番茄蛋花汤',   '/images/dish/1_8.jpg',  10.00, NULL,  '酸甜浓郁，营养丰富',                     267, 1, '2026-01-23 10:00:00', '2026-04-10 10:00:00'),
(9,  1, 4, '酸梅汤',       '/images/dish/1_9.jpg',   8.00, NULL,  '冰镇酸梅汤，消暑解腻',                   189, 1, '2026-01-23 10:00:00', '2026-04-10 10:00:00'),
(10, 1, 1, '鱼香肉丝',     '/images/dish/1_10.jpg', 30.00, 36.00, '酸甜微辣，下饭神器',                     378, 1, '2026-01-23 10:00:00', '2026-04-10 10:00:00');

-- ========== 香辣坊 (merchant_id=2) 的菜品 ==========
INSERT INTO dish (id, merchant_id, category_id, dish_name, image, price, original_price, description, sales, status, create_time, update_time) VALUES
(11, 2, 5, '麻婆豆腐',     '/images/dish/2_1.jpg',  22.00, 26.00, '正宗川味麻婆豆腐，麻辣鲜烫',             456, 1, '2026-01-27 10:00:00', '2026-04-08 10:00:00'),
(12, 2, 5, '水煮鱼片',     '/images/dish/2_2.jpg',  48.00, 58.00, '鲜嫩鱼片配上麻辣汤底，超级过瘾',         312, 1, '2026-01-27 10:00:00', '2026-04-08 10:00:00'),
(13, 2, 5, '回锅肉',       '/images/dish/2_3.jpg',  34.00, 40.00, '肥而不腻，搭配蒜苗豆瓣酱完美融合',       278, 1, '2026-01-27 10:00:00', '2026-04-08 10:00:00'),
(14, 2, 5, '辣子鸡',       '/images/dish/2_4.jpg',  36.00, 42.00, '干辣椒爆炒鸡块，香辣酥脆',               234, 1, '2026-01-27 10:00:00', '2026-04-08 10:00:00'),
(15, 2, 6, '剁椒鱼头',     '/images/dish/2_5.jpg',  52.00, 62.00, '湖南名菜，鲜辣过瘾',                     187, 1, '2026-01-27 10:00:00', '2026-04-08 10:00:00'),
(16, 2, 6, '小炒黄牛肉',   '/images/dish/2_6.jpg',  42.00, 50.00, '湘菜经典，牛肉嫩滑入味',                 203, 1, '2026-01-27 10:00:00', '2026-04-08 10:00:00'),
(17, 2, 6, '农家小炒肉',   '/images/dish/2_7.jpg',  28.00, 33.00, '五花肉搭配青椒，家常味道',               345, 1, '2026-01-27 10:00:00', '2026-04-08 10:00:00'),
(18, 2, 7, '蛋炒饭',       '/images/dish/2_8.jpg',  14.00, NULL,  '简单美味，粒粒分明',                     467, 1, '2026-01-27 10:00:00', '2026-04-08 10:00:00'),
(19, 2, 7, '酸辣粉',       '/images/dish/2_9.jpg',  15.00, NULL,  '红薯粉条配酸辣汤底，劲道爽滑',           389, 1, '2026-01-27 10:00:00', '2026-04-08 10:00:00'),
(20, 2, 5, '毛血旺',       '/images/dish/2_10.jpg', 46.00, 55.00, '重庆名菜，食材丰富麻辣鲜香',             198, 1, '2026-01-27 10:00:00', '2026-04-08 10:00:00');

-- ========== 江南小厨 (merchant_id=3) 的菜品 ==========
INSERT INTO dish (id, merchant_id, category_id, dish_name, image, price, original_price, description, sales, status, create_time, update_time) VALUES
(21, 3, 8,  '东坡肉',       '/images/dish/3_1.jpg',  42.00, 50.00, '慢火炖制三小时，酥烂入味肥而不腻', 198, 1, '2026-02-03 10:00:00', '2026-04-05 10:00:00'),
(22, 3, 8,  '西湖醋鱼',     '/images/dish/3_2.jpg',  56.00, 68.00, '杭帮名菜，醋香浓郁鱼肉细嫩',       145, 1, '2026-02-03 10:00:00', '2026-04-05 10:00:00'),
(23, 3, 8,  '龙井虾仁',     '/images/dish/3_3.jpg',  48.00, 58.00, '明前龙井配鲜虾仁，清香淡雅',       167, 1, '2026-02-03 10:00:00', '2026-04-05 10:00:00'),
(24, 3, 9,  '小笼包',       '/images/dish/3_4.jpg',  18.00, 22.00, '薄皮大馅汤汁丰富，一口一个',       356, 1, '2026-02-03 10:00:00', '2026-04-05 10:00:00'),
(25, 3, 9,  '蟹黄烧卖',     '/images/dish/3_5.jpg',  28.00, 35.00, '蟹黄饱满，面皮薄透',               234, 1, '2026-02-03 10:00:00', '2026-04-05 10:00:00'),
(26, 3, 9,  '桂花糯米藕',   '/images/dish/3_6.jpg',  22.00, NULL,  '软糯香甜，桂花清香',               189, 1, '2026-02-03 10:00:00', '2026-04-05 10:00:00'),
(27, 3, 10, '西湖牛肉羹',   '/images/dish/3_7.jpg',  16.00, NULL,  '丝滑浓郁，鲜美可口',               278, 1, '2026-02-03 10:00:00', '2026-04-05 10:00:00'),
(28, 3, 10, '竹荪老鸭汤',   '/images/dish/3_8.jpg',  38.00, 45.00, '文火慢炖四小时，汤鲜味美',         145, 1, '2026-02-03 10:00:00', '2026-04-05 10:00:00'),
(29, 3, 11, '杨枝甘露',     '/images/dish/3_9.jpg',  16.00, NULL,  '芒果椰汁西米露，清甜解暑',         267, 1, '2026-02-03 10:00:00', '2026-04-05 10:00:00'),
(30, 3, 8,  '清炒河虾仁',   '/images/dish/3_10.jpg', 45.00, 52.00, '时令河虾现炒，鲜嫩弹牙',           123, 1, '2026-02-03 10:00:00', '2026-04-05 10:00:00');

-- ========== 老北京涮肉 (merchant_id=4) 的菜品 ==========
INSERT INTO dish (id, merchant_id, category_id, dish_name, image, price, original_price, description, sales, status, create_time, update_time) VALUES
(31, 4, 12, '手切鲜羊肉',   '/images/dish/4_1.jpg',  58.00, 68.00, '内蒙古锡盟羊肉，手工现切',   198, 1, '2026-02-07 10:00:00', '2026-04-01 10:00:00'),
(32, 4, 12, '肥牛卷',       '/images/dish/4_2.jpg',  48.00, 56.00, '进口肥牛，薄如蝉翼',         167, 1, '2026-02-07 10:00:00', '2026-04-01 10:00:00'),
(33, 4, 12, '百叶毛肚拼盘', '/images/dish/4_3.jpg',  42.00, 50.00, '新鲜百叶和毛肚，涮煮即食',   145, 1, '2026-02-07 10:00:00', '2026-04-01 10:00:00'),
(34, 4, 13, '生菜拼盘',     '/images/dish/4_4.jpg',  16.00, NULL,  '新鲜时蔬拼盘，健康搭配',     234, 1, '2026-02-07 10:00:00', '2026-04-01 10:00:00'),
(35, 4, 13, '金针菇拼盘',   '/images/dish/4_5.jpg',  14.00, NULL,  '菌菇组合，营养丰富',         198, 1, '2026-02-07 10:00:00', '2026-04-01 10:00:00'),
(36, 4, 13, '冻豆腐',       '/images/dish/4_6.jpg',  10.00, NULL,  '吸满汤汁的冻豆腐，越煮越入味', 267, 1, '2026-02-07 10:00:00', '2026-04-01 10:00:00'),
(37, 4, 14, '麻酱小料',     '/images/dish/4_7.jpg',   8.00, NULL,  '老北京风味麻酱调料',         356, 1, '2026-02-07 10:00:00', '2026-04-01 10:00:00'),
(38, 4, 14, '烧饼',         '/images/dish/4_8.jpg',   3.00, NULL,  '芝麻烧饼，外酥里嫩',         445, 1, '2026-02-07 10:00:00', '2026-04-01 10:00:00'),
(39, 4, 12, '羊肉串(10串)', '/images/dish/4_9.jpg',  35.00, 40.00, '炭火烤制，孜然飘香',         189, 1, '2026-02-07 10:00:00', '2026-04-01 10:00:00'),
(40, 4, 14, '老北京酸梅汤', '/images/dish/4_10.jpg',  6.00, NULL,  '古法熬制，消食解腻',         378, 1, '2026-02-07 10:00:00', '2026-04-01 10:00:00');

-- ========== 鲜味阁 (merchant_id=5) 的菜品 ==========
INSERT INTO dish (id, merchant_id, category_id, dish_name, image, price, original_price, description, sales, status, create_time, update_time) VALUES
(41, 5, 15, '清蒸石斑鱼',   '/images/dish/5_1.jpg',  88.00, 108.00, '鲜活石斑清蒸，原汁原味',   98,  1, '2026-02-12 10:00:00', '2026-03-28 10:00:00'),
(42, 5, 15, '蒜蓉粉丝蒸扇贝', '/images/dish/5_2.jpg', 38.00, 45.00, '新鲜扇贝配蒜蓉粉丝，鲜甜无比', 145, 1, '2026-02-12 10:00:00', '2026-03-28 10:00:00'),
(43, 5, 15, '白灼基围虾',   '/images/dish/5_3.jpg',  52.00, 62.00, '活虾白灼，蘸酱食用',       167, 1, '2026-02-12 10:00:00', '2026-03-28 10:00:00'),
(44, 5, 15, '椒盐皮皮虾',   '/images/dish/5_4.jpg',  58.00, 68.00, '外酥里嫩，椒盐味十足',     134, 1, '2026-02-12 10:00:00', '2026-03-28 10:00:00'),
(45, 5, 16, '花胶鸡煲汤',   '/images/dish/5_5.jpg',  68.00, 80.00, '花胶炖鸡汤，滋补养颜',     87,  1, '2026-02-12 10:00:00', '2026-03-28 10:00:00'),
(46, 5, 16, '虫草花排骨汤', '/images/dish/5_6.jpg',  45.00, 55.00, '虫草花炖排骨，营养丰富',   112, 1, '2026-02-12 10:00:00', '2026-03-28 10:00:00'),
(47, 5, 17, '虾饺皇',       '/images/dish/5_7.jpg',  28.00, 32.00, '水晶虾饺，皮薄馅大',       256, 1, '2026-02-12 10:00:00', '2026-03-28 10:00:00'),
(48, 5, 17, '流沙包',       '/images/dish/5_8.jpg',  22.00, 26.00, '金沙流心，香甜软糯',       198, 1, '2026-02-12 10:00:00', '2026-03-28 10:00:00'),
(49, 5, 17, '肠粉',         '/images/dish/5_9.jpg',  18.00, NULL,  '鲜虾肠粉，嫩滑爽口',       312, 1, '2026-02-12 10:00:00', '2026-03-28 10:00:00'),
(50, 5, 18, '柠檬红茶',     '/images/dish/5_10.jpg', 12.00, NULL,  '现泡红茶配新鲜柠檬',       345, 1, '2026-02-12 10:00:00', '2026-03-28 10:00:00'),
(51, 5, 18, '椰汁西米露',   '/images/dish/5_11.jpg', 15.00, NULL,  '椰香浓郁，西米Q弹',        267, 1, '2026-02-12 10:00:00', '2026-03-28 10:00:00'),
(52, 5, 15, '姜葱焗龙虾',   '/images/dish/5_12.jpg', 128.00, 158.00, '整只波龙姜葱焗制，鲜香诱人', 56, 1, '2026-02-12 10:00:00', '2026-03-28 10:00:00');

-- ============================================================
-- 十三、插入测试数据 - 收货地址（5个用户各2-3个地址）
-- ============================================================

INSERT INTO address (id, user_id, contact_name, contact_phone, address, detail_address, is_default, create_time, update_time) VALUES
-- user1 (id=9) 的地址
(1,  9,  '王明',   '13700000001', '北京市朝阳区', '建国路100号院3号楼1501', 1, '2026-02-16 10:00:00', '2026-02-16 10:00:00'),
(2,  9,  '王明',   '13700000001', '北京市海淀区', '西二旗大街8号院2号楼302', 0, '2026-02-16 10:30:00', '2026-02-16 10:30:00'),
-- user2 (id=10) 的地址
(3,  10, '李芳',   '13700000002', '北京市西城区', '金融街15号公寓A座808',   1, '2026-02-20 11:00:00', '2026-02-20 11:00:00'),
(4,  10, '李芳',   '13700000002', '北京市东城区', '王府井大街88号3层',       0, '2026-02-20 11:30:00', '2026-02-20 11:30:00'),
(5,  10, '李芳妈妈', '13800001234', '北京市丰台区', '丽泽路12号院6号楼201',  0, '2026-03-01 09:00:00', '2026-03-01 09:00:00'),
-- user3 (id=11) 的地址
(6,  11, '陈伟',   '13700000003', '北京市朝阳区', '望京SOHO T1 15层',       1, '2026-02-22 14:00:00', '2026-02-22 14:00:00'),
(7,  11, '陈伟',   '13700000003', '北京市顺义区', '后沙峪翡翠湖小区12栋',    0, '2026-02-22 14:30:00', '2026-02-22 14:30:00'),
(8,  11, '陈伟',   '13700000003', '北京市昌平区', '回龙观龙跃苑3区5号楼',    0, '2026-03-10 10:00:00', '2026-03-10 10:00:00'),
-- user4 (id=12) 的地址
(9,  12, '赵丽',   '13700000004', '北京市海淀区', '五道口华清嘉园8号楼601',  1, '2026-02-26 09:00:00', '2026-02-26 09:00:00'),
(10, 12, '赵丽',   '13700000004', '北京市朝阳区', '国贸CBD中海广场A座1202', 0, '2026-02-26 09:30:00', '2026-02-26 09:30:00'),
-- user5 (id=13) 的地址
(11, 13, '李同学', '13700000005', '北京市海淀区', '北京大学宿舍32号楼405',   1, '2026-03-02 08:00:00', '2026-03-02 08:00:00'),
(12, 13, '李同学', '13700000005', '北京市海淀区', '清华科技园创新大厦B座3层', 0, '2026-03-02 08:30:00', '2026-03-02 08:30:00');

-- ============================================================
-- 十四、插入测试数据 - 购物车
-- ============================================================

INSERT INTO cart (id, user_id, merchant_id, dish_id, quantity, create_time, update_time) VALUES
(1, 9,  1, 1,  2, '2026-04-14 12:00:00', '2026-04-14 12:00:00'),
(2, 9,  1, 6,  1, '2026-04-14 12:05:00', '2026-04-14 12:05:00'),
(3, 10, 2, 11, 1, '2026-04-14 18:00:00', '2026-04-14 18:00:00'),
(4, 10, 2, 12, 1, '2026-04-14 18:02:00', '2026-04-14 18:02:00'),
(5, 11, 3, 24, 3, '2026-04-15 09:00:00', '2026-04-15 09:00:00'),
(6, 11, 3, 27, 1, '2026-04-15 09:05:00', '2026-04-15 09:05:00'),
(7, 12, 5, 47, 2, '2026-04-15 11:30:00', '2026-04-15 11:30:00'),
(8, 13, 4, 31, 1, '2026-04-15 12:00:00', '2026-04-15 12:00:00'),
(9, 13, 4, 37, 2, '2026-04-15 12:02:00', '2026-04-15 12:02:00');

-- ============================================================
-- 十五、插入测试数据 - 订单（25+订单，覆盖所有状态）
-- ============================================================

INSERT INTO orders (id, order_no, user_id, merchant_id, address_id, total_amount, delivery_fee, pay_amount, status, pay_time, delivery_time, complete_time, cancel_time, cancel_reason, remark, contact_name, contact_phone, delivery_address, create_time, update_time) VALUES
-- 已完成的订单 (status=4)
(1,  'ORD20260220001', 9,  1, 1, 86.00,  3.00, 89.00,  4, '2026-02-20 12:05:00', '2026-02-20 12:30:00', '2026-02-20 13:00:00', NULL, NULL, '少放辣',     '王明', '13700000001', '北京市朝阳区建国路100号院3号楼1501', '2026-02-20 12:00:00', '2026-02-20 13:00:00'),
(2,  'ORD20260225001', 9,  2, 1, 70.00,  4.00, 74.00,  4, '2026-02-25 18:10:00', '2026-02-25 18:35:00', '2026-02-25 19:05:00', NULL, NULL, NULL,         '王明', '13700000001', '北京市朝阳区建国路100号院3号楼1501', '2026-02-25 18:05:00', '2026-02-25 19:05:00'),
(3,  'ORD20260301001', 10, 1, 3, 54.00,  3.00, 57.00,  4, '2026-03-01 12:15:00', '2026-03-01 12:40:00', '2026-03-01 13:10:00', NULL, NULL, '多放醋',     '李芳', '13700000002', '北京市西城区金融街15号公寓A座808',   '2026-03-01 12:10:00', '2026-03-01 13:10:00'),
(4,  'ORD20260305001', 10, 3, 3, 86.00,  5.00, 91.00,  4, '2026-03-05 11:35:00', '2026-03-05 12:00:00', '2026-03-05 12:30:00', NULL, NULL, NULL,         '李芳', '13700000002', '北京市西城区金融街15号公寓A座808',   '2026-03-05 11:30:00', '2026-03-05 12:30:00'),
(5,  'ORD20260310001', 11, 2, 6, 48.00,  4.00, 52.00,  4, '2026-03-10 19:05:00', '2026-03-10 19:30:00', '2026-03-10 20:00:00', NULL, NULL, '加辣',       '陈伟', '13700000003', '北京市朝阳区望京SOHO T1 15层',       '2026-03-10 19:00:00', '2026-03-10 20:00:00'),
(6,  'ORD20260312001', 11, 4, 6, 132.00, 0.00, 132.00, 4, '2026-03-12 12:10:00', '2026-03-12 12:35:00', '2026-03-12 13:05:00', NULL, NULL, '多要麻酱',   '陈伟', '13700000003', '北京市朝阳区望京SOHO T1 15层',       '2026-03-12 12:05:00', '2026-03-12 13:05:00'),
(7,  'ORD20260315001', 12, 5, 9, 106.00, 6.00, 112.00, 4, '2026-03-15 12:20:00', '2026-03-15 12:50:00', '2026-03-15 13:20:00', NULL, NULL, NULL,         '赵丽', '13700000004', '北京市海淀区五道口华清嘉园8号楼601',  '2026-03-15 12:15:00', '2026-03-15 13:20:00'),
(8,  'ORD20260320001', 13, 1, 11, 60.00, 3.00, 63.00,  4, '2026-03-20 11:35:00', '2026-03-20 12:00:00', '2026-03-20 12:30:00', NULL, NULL, '不要香菜',   '李同学', '13700000005', '北京市海淀区北京大学宿舍32号楼405', '2026-03-20 11:30:00', '2026-03-20 12:30:00'),
(9,  'ORD20260325001', 14, 3, NULL, 74.00, 5.00, 79.00, 4, '2026-03-25 12:10:00', '2026-03-25 12:35:00', '2026-03-25 13:05:00', NULL, NULL, NULL,        '赵先生', '13700000006', '北京市朝阳区某小区',                 '2026-03-25 12:05:00', '2026-03-25 13:05:00'),
(10, 'ORD20260328001', 15, 5, NULL, 90.00, 6.00, 96.00, 4, '2026-03-28 18:20:00', '2026-03-28 18:50:00', '2026-03-28 19:20:00', NULL, NULL, '少油少盐',  '小周', '13700000007', '北京市海淀区某公寓',                  '2026-03-28 18:15:00', '2026-03-28 19:20:00'),

-- 已支付待接单 (status=1)
(11, 'ORD20260410001', 9,  3, 1, 66.00,  5.00, 71.00,  1, '2026-04-10 12:05:00', NULL, NULL, NULL, NULL, '快点送',   '王明', '13700000001', '北京市朝阳区建国路100号院3号楼1501', '2026-04-10 12:00:00', '2026-04-10 12:05:00'),
(12, 'ORD20260411001', 10, 4, 3, 119.00, 0.00, 119.00, 1, '2026-04-11 18:15:00', NULL, NULL, NULL, NULL, NULL,       '李芳', '13700000002', '北京市西城区金融街15号公寓A座808',   '2026-04-11 18:10:00', '2026-04-11 18:15:00'),

-- 已接单 (status=2)
(13, 'ORD20260412001', 11, 1, 6, 76.00,  3.00, 79.00,  2, '2026-04-12 12:05:00', NULL, NULL, NULL, NULL, NULL,       '陈伟', '13700000003', '北京市朝阳区望京SOHO T1 15层',       '2026-04-12 12:00:00', '2026-04-12 12:05:00'),
(14, 'ORD20260412002', 16, 2, NULL, 82.00, 4.00, 86.00, 2, '2026-04-12 19:10:00', NULL, NULL, NULL, NULL, '微辣',    '老孙', '13700000008', '北京市通州区某小区',                  '2026-04-12 19:05:00', '2026-04-12 19:10:00'),

-- 配送中 (status=3)
(15, 'ORD20260413001', 12, 5, 9, 156.00, 6.00, 162.00, 3, '2026-04-13 12:10:00', '2026-04-13 12:35:00', NULL, NULL, NULL, NULL,       '赵丽', '13700000004', '北京市海淀区五道口华清嘉园8号楼601',  '2026-04-13 12:05:00', '2026-04-13 12:35:00'),
(16, 'ORD20260414001', 9,  4, 2, 124.00, 0.00, 124.00, 3, '2026-04-14 12:10:00', '2026-04-14 12:30:00', NULL, NULL, NULL, '加烧饼', '王明', '13700000001', '北京市海淀区西二旗大街8号院2号楼302', '2026-04-14 12:05:00', '2026-04-14 12:30:00'),

-- 待支付 (status=0)
(17, 'ORD20260415001', 13, 1, 11, 44.00, 3.00, 47.00,  0, NULL, NULL, NULL, NULL, NULL, NULL,            '李同学', '13700000005', '北京市海淀区北京大学宿舍32号楼405', '2026-04-15 11:00:00', '2026-04-15 11:00:00'),
(18, 'ORD20260415002', 14, 2, NULL, 62.00, 4.00, 66.00, 0, NULL, NULL, NULL, NULL, NULL, NULL,           '赵先生', '13700000006', '北京市朝阳区某小区',                 '2026-04-15 12:30:00', '2026-04-15 12:30:00'),

-- 已取消 (status=5)
(19, 'ORD20260228001', 9,  1, 1, 38.00,  3.00, 41.00,  5, NULL, NULL, NULL, '2026-02-28 12:30:00', '下单错了',       NULL, '王明', '13700000001', '北京市朝阳区建国路100号院3号楼1501', '2026-02-28 12:20:00', '2026-02-28 12:30:00'),
(20, 'ORD20260308001', 12, 3, 9, 56.00,  5.00, 61.00,  5, '2026-03-08 11:15:00', NULL, NULL, '2026-03-08 11:20:00', '商家太慢了', NULL, '赵丽', '13700000004', '北京市海淀区五道口华清嘉园8号楼601', '2026-03-08 11:10:00', '2026-03-08 11:20:00'),
(21, 'ORD20260402001', 15, 1, NULL, 30.00, 3.00, 33.00, 5, NULL, NULL, NULL, '2026-04-02 13:10:00', '不想吃了',      NULL, '小周', '13700000007', '北京市海淀区某公寓',                  '2026-04-02 13:00:00', '2026-04-02 13:10:00'),

-- 已退款 (status=6)
(22, 'ORD20260318001', 10, 2, 3, 48.00,  4.00, 52.00,  6, '2026-03-18 12:10:00', '2026-03-18 12:35:00', NULL, NULL, '食品有异物', NULL, '李芳', '13700000002', '北京市西城区金融街15号公寓A座808', '2026-03-18 12:05:00', '2026-03-18 13:00:00'),
(23, 'ORD20260405001', 16, 5, NULL, 68.00, 6.00, 74.00, 6, '2026-04-05 18:15:00', '2026-04-05 18:40:00', NULL, NULL, '菜品与描述不符', NULL, '老孙', '13700000008', '北京市通州区某小区', '2026-04-05 18:10:00', '2026-04-05 19:00:00'),

-- 更多已完成订单以丰富数据
(24, 'ORD20260330001', 16, 1, NULL, 62.00, 3.00, 65.00, 4, '2026-03-30 12:10:00', '2026-03-30 12:35:00', '2026-03-30 13:05:00', NULL, NULL, NULL, '老孙', '13700000008', '北京市通州区某小区', '2026-03-30 12:05:00', '2026-03-30 13:05:00'),
(25, 'ORD20260401001', 9,  5, 1, 78.00,  6.00, 84.00,  4, '2026-04-01 18:15:00', '2026-04-01 18:40:00', '2026-04-01 19:10:00', NULL, NULL, NULL, '王明', '13700000001', '北京市朝阳区建国路100号院3号楼1501', '2026-04-01 18:10:00', '2026-04-01 19:10:00');

-- ============================================================
-- 十六、插入测试数据 - 订单明细
-- ============================================================

INSERT INTO order_item (id, order_id, dish_id, dish_name, dish_image, price, quantity, subtotal, create_time) VALUES
-- 订单1: 美味轩 - 红烧狮子头×1 + 宫保鸡丁×1 + 扬州炒饭×1 = 82 + 配送费不计入item
(1,  1, 1,  '红烧狮子头',   '/images/dish/1_1.jpg',  38.00, 1, 38.00, '2026-02-20 12:00:00'),
(2,  1, 3,  '宫保鸡丁',     '/images/dish/1_3.jpg',  28.00, 1, 28.00, '2026-02-20 12:00:00'),
(3,  1, 6,  '扬州炒饭',     '/images/dish/1_6.jpg',  16.00, 1, 16.00, '2026-02-20 12:00:00'),
-- 订单2: 香辣坊 - 麻婆豆腐×1 + 水煮鱼片×1 = 70
(4,  2, 11, '麻婆豆腐',     '/images/dish/2_1.jpg',  22.00, 1, 22.00, '2026-02-25 18:05:00'),
(5,  2, 12, '水煮鱼片',     '/images/dish/2_2.jpg',  48.00, 1, 48.00, '2026-02-25 18:05:00'),
-- 订单3: 美味轩 - 糖醋里脊×1 + 凉拌黄瓜×1 + 酸梅汤×1 = 52 (四舍五入54)
(6,  3, 2,  '糖醋里脊',     '/images/dish/1_2.jpg',  32.00, 1, 32.00, '2026-03-01 12:10:00'),
(7,  3, 4,  '凉拌黄瓜',     '/images/dish/1_4.jpg',  12.00, 1, 12.00, '2026-03-01 12:10:00'),
(8,  3, 8,  '番茄蛋花汤',   '/images/dish/1_8.jpg',  10.00, 1, 10.00, '2026-03-01 12:10:00'),
-- 订单4: 江南小厨 - 东坡肉×1 + 小笼包×1 + 西湖牛肉羹×1 = 76 (近似86)
(9,  4, 21, '东坡肉',       '/images/dish/3_1.jpg',  42.00, 1, 42.00, '2026-03-05 11:30:00'),
(10, 4, 24, '小笼包',       '/images/dish/3_4.jpg',  18.00, 1, 18.00, '2026-03-05 11:30:00'),
(11, 4, 25, '蟹黄烧卖',     '/images/dish/3_5.jpg',  28.00, 1, 28.00, '2026-03-05 11:30:00'),
-- 订单5: 香辣坊 - 回锅肉×1 + 蛋炒饭×1 = 48
(12, 5, 13, '回锅肉',       '/images/dish/2_3.jpg',  34.00, 1, 34.00, '2026-03-10 19:00:00'),
(13, 5, 18, '蛋炒饭',       '/images/dish/2_8.jpg',  14.00, 1, 14.00, '2026-03-10 19:00:00'),
-- 订单6: 老北京涮肉 - 手切鲜羊肉×1 + 肥牛卷×1 + 金针菇×1 + 麻酱×1 = 128 (近似132)
(14, 6, 31, '手切鲜羊肉',   '/images/dish/4_1.jpg',  58.00, 1, 58.00, '2026-03-12 12:05:00'),
(15, 6, 32, '肥牛卷',       '/images/dish/4_2.jpg',  48.00, 1, 48.00, '2026-03-12 12:05:00'),
(16, 6, 35, '金针菇拼盘',   '/images/dish/4_5.jpg',  14.00, 1, 14.00, '2026-03-12 12:05:00'),
(17, 6, 37, '麻酱小料',     '/images/dish/4_7.jpg',   8.00, 1,  8.00, '2026-03-12 12:05:00'),
-- 订单7: 鲜味阁 - 蒜蓉粉丝蒸扇贝×1 + 花胶鸡煲汤×1 = 106
(18, 7, 42, '蒜蓉粉丝蒸扇贝', '/images/dish/5_2.jpg', 38.00, 1, 38.00, '2026-03-15 12:15:00'),
(19, 7, 45, '花胶鸡煲汤',   '/images/dish/5_5.jpg',  68.00, 1, 68.00, '2026-03-15 12:15:00'),
-- 订单8: 美味轩 - 鱼香肉丝×1 + 葱油拌面×1 + 扬州炒饭×1 = 60
(20, 8, 10, '鱼香肉丝',     '/images/dish/1_10.jpg', 30.00, 1, 30.00, '2026-03-20 11:30:00'),
(21, 8, 7,  '葱油拌面',     '/images/dish/1_7.jpg',  14.00, 1, 14.00, '2026-03-20 11:30:00'),
(22, 8, 6,  '扬州炒饭',     '/images/dish/1_6.jpg',  16.00, 1, 16.00, '2026-03-20 11:30:00'),
-- 订单9: 江南小厨 - 龙井虾仁×1 + 桂花糯米藕×1 = 70 (近似74)
(23, 9, 23, '龙井虾仁',     '/images/dish/3_3.jpg',  48.00, 1, 48.00, '2026-03-25 12:05:00'),
(24, 9, 26, '桂花糯米藕',   '/images/dish/3_6.jpg',  22.00, 1, 22.00, '2026-03-25 12:05:00'),
-- 订单10: 鲜味阁 - 虾饺皇×2 + 肠粉×1 + 柠檬红茶×1 = 86 (近似90)
(25, 10, 47, '虾饺皇',     '/images/dish/5_7.jpg',  28.00, 2, 56.00, '2026-03-28 18:15:00'),
(26, 10, 49, '肠粉',       '/images/dish/5_9.jpg',  18.00, 1, 18.00, '2026-03-28 18:15:00'),
(27, 10, 50, '柠檬红茶',   '/images/dish/5_10.jpg', 12.00, 1, 12.00, '2026-03-28 18:15:00'),
-- 订单11: 江南小厨 - 小笼包×2 + 西湖牛肉羹×1 + 杨枝甘露×1 = 68 (近似66)
(28, 11, 24, '小笼包',       '/images/dish/3_4.jpg',  18.00, 2, 36.00, '2026-04-10 12:00:00'),
(29, 11, 27, '西湖牛肉羹',   '/images/dish/3_7.jpg',  16.00, 1, 16.00, '2026-04-10 12:00:00'),
(30, 11, 29, '杨枝甘露',     '/images/dish/3_9.jpg',  16.00, 1, 16.00, '2026-04-10 12:00:00'),
-- 订单12: 老北京涮肉 - 手切鲜羊肉×1 + 百叶毛肚拼盘×1 + 烧饼×3 + 麻酱×2 = 125 (近似119)
(31, 12, 31, '手切鲜羊肉',   '/images/dish/4_1.jpg',  58.00, 1, 58.00, '2026-04-11 18:10:00'),
(32, 12, 33, '百叶毛肚拼盘', '/images/dish/4_3.jpg',  42.00, 1, 42.00, '2026-04-11 18:10:00'),
(33, 12, 38, '烧饼',         '/images/dish/4_8.jpg',   3.00, 3,  9.00, '2026-04-11 18:10:00'),
(34, 12, 37, '麻酱小料',     '/images/dish/4_7.jpg',   8.00, 2, 16.00, '2026-04-11 18:10:00'),
-- 订单13: 美味轩 - 红烧狮子头×1 + 糖醋里脊×1 + 番茄蛋花汤×1 = 80 (近似76)
(35, 13, 1,  '红烧狮子头',   '/images/dish/1_1.jpg',  38.00, 1, 38.00, '2026-04-12 12:00:00'),
(36, 13, 2,  '糖醋里脊',     '/images/dish/1_2.jpg',  32.00, 1, 32.00, '2026-04-12 12:00:00'),
(37, 13, 8,  '番茄蛋花汤',   '/images/dish/1_8.jpg',  10.00, 1, 10.00, '2026-04-12 12:00:00'),
-- 订单14: 香辣坊 - 辣子鸡×1 + 毛血旺×1 = 82
(38, 14, 14, '辣子鸡',       '/images/dish/2_4.jpg',  36.00, 1, 36.00, '2026-04-12 19:05:00'),
(39, 14, 20, '毛血旺',       '/images/dish/2_10.jpg', 46.00, 1, 46.00, '2026-04-12 19:05:00'),
-- 订单15: 鲜味阁 - 清蒸石斑鱼×1 + 花胶鸡煲汤×1 = 156
(40, 15, 41, '清蒸石斑鱼',   '/images/dish/5_1.jpg',  88.00, 1, 88.00, '2026-04-13 12:05:00'),
(41, 15, 45, '花胶鸡煲汤',   '/images/dish/5_5.jpg',  68.00, 1, 68.00, '2026-04-13 12:05:00'),
-- 订单16: 老北京涮肉 - 手切鲜羊肉×2 + 麻酱×1 = 124
(42, 16, 31, '手切鲜羊肉',   '/images/dish/4_1.jpg',  58.00, 2, 116.00, '2026-04-14 12:05:00'),
(43, 16, 37, '麻酱小料',     '/images/dish/4_7.jpg',   8.00, 1,   8.00, '2026-04-14 12:05:00'),
-- 订单17: 美味轩 - 宫保鸡丁×1 + 扬州炒饭×1 = 44
(44, 17, 3,  '宫保鸡丁',     '/images/dish/1_3.jpg',  28.00, 1, 28.00, '2026-04-15 11:00:00'),
(45, 17, 6,  '扬州炒饭',     '/images/dish/1_6.jpg',  16.00, 1, 16.00, '2026-04-15 11:00:00'),
-- 订单18: 香辣坊 - 回锅肉×1 + 农家小炒肉×1 = 62
(46, 18, 13, '回锅肉',       '/images/dish/2_3.jpg',  34.00, 1, 34.00, '2026-04-15 12:30:00'),
(47, 18, 17, '农家小炒肉',   '/images/dish/2_7.jpg',  28.00, 1, 28.00, '2026-04-15 12:30:00'),
-- 订单19: 美味轩(已取消) - 红烧狮子头×1 = 38
(48, 19, 1,  '红烧狮子头',   '/images/dish/1_1.jpg',  38.00, 1, 38.00, '2026-02-28 12:20:00'),
-- 订单20: 江南小厨(已取消) - 西湖醋鱼×1 = 56
(49, 20, 22, '西湖醋鱼',     '/images/dish/3_2.jpg',  56.00, 1, 56.00, '2026-03-08 11:10:00'),
-- 订单21: 美味轩(已取消) - 鱼香肉丝×1 = 30
(50, 21, 10, '鱼香肉丝',     '/images/dish/1_10.jpg', 30.00, 1, 30.00, '2026-04-02 13:00:00'),
-- 订单22: 香辣坊(已退款) - 回锅肉×1 + 蛋炒饭×1 = 48
(51, 22, 13, '回锅肉',       '/images/dish/2_3.jpg',  34.00, 1, 34.00, '2026-03-18 12:05:00'),
(52, 22, 18, '蛋炒饭',       '/images/dish/2_8.jpg',  14.00, 1, 14.00, '2026-03-18 12:05:00'),
-- 订单23: 鲜味阁(已退款) - 花胶鸡煲汤×1 = 68
(53, 23, 45, '花胶鸡煲汤',   '/images/dish/5_5.jpg',  68.00, 1, 68.00, '2026-04-05 18:10:00'),
-- 订单24: 美味轩 - 宫保鸡丁×1 + 鱼香肉丝×1 = 58 (近似62)
(54, 24, 3,  '宫保鸡丁',     '/images/dish/1_3.jpg',  28.00, 1, 28.00, '2026-03-30 12:05:00'),
(55, 24, 10, '鱼香肉丝',     '/images/dish/1_10.jpg', 30.00, 1, 30.00, '2026-03-30 12:05:00'),
-- 订单25: 鲜味阁 - 白灼基围虾×1 + 虾饺皇×1 = 80 (近似78)
(56, 25, 43, '白灼基围虾',   '/images/dish/5_3.jpg',  52.00, 1, 52.00, '2026-04-01 18:10:00'),
(57, 25, 47, '虾饺皇',       '/images/dish/5_7.jpg',  28.00, 1, 28.00, '2026-04-01 18:10:00');

-- ============================================================
-- 十七、插入测试数据 - 评价（12条评价，覆盖不同评分）
-- ============================================================

INSERT INTO review (id, order_id, user_id, merchant_id, rating, content, images, reply, reply_time, status, create_time, update_time) VALUES
(1,  1,  9,  1, 5, '菜品非常好吃，红烧狮子头入口即化，下次还会再点！', '/images/review/r1.jpg', '感谢您的好评，欢迎下次光临！', '2026-02-21 10:00:00', 1, '2026-02-20 14:00:00', '2026-02-21 10:00:00'),
(2,  2,  9,  2, 4, '水煮鱼片很新鲜，就是有点太辣了', NULL, '感谢评价，下次可以备注少辣哦', '2026-02-26 09:00:00', 1, '2026-02-25 20:00:00', '2026-02-26 09:00:00'),
(3,  3,  10, 1, 5, '糖醋里脊做得很正宗，酸甜适口，配送也很快', '/images/review/r3.jpg', '谢谢支持！', '2026-03-02 09:00:00', 1, '2026-03-01 14:00:00', '2026-03-02 09:00:00'),
(4,  4,  10, 3, 5, '东坡肉炖得很烂，入口即化，小笼包也很不错', NULL, '感谢您的认可，我们会继续努力！', '2026-03-06 10:00:00', 1, '2026-03-05 13:30:00', '2026-03-06 10:00:00'),
(5,  5,  11, 2, 3, '回锅肉味道一般般，蛋炒饭还行', NULL, NULL, NULL, 1, '2026-03-10 21:00:00', '2026-03-10 21:00:00'),
(6,  6,  11, 4, 5, '涮肉很新鲜，切得薄薄的，一涮就熟，麻酱也很正宗', '/images/review/r6_1.jpg,/images/review/r6_2.jpg', '谢谢夸奖，我们的羊肉都是当天现切的！', '2026-03-13 09:00:00', 1, '2026-03-12 14:00:00', '2026-03-13 09:00:00'),
(7,  7,  12, 5, 4, '海鲜很新鲜，扇贝和花胶鸡汤都很好喝，就是价格稍贵', NULL, '我们坚持使用最新鲜的食材，感谢理解', '2026-03-16 10:00:00', 1, '2026-03-15 14:30:00', '2026-03-16 10:00:00'),
(8,  8,  13, 1, 4, '分量足，味道不错，送到宿舍也没有凉，好评！', NULL, NULL, NULL, 1, '2026-03-20 13:30:00', '2026-03-20 13:30:00'),
(9,  9,  14, 3, 5, '龙井虾仁很有特色，桂花糯米藕也好吃', '/images/review/r9.jpg', NULL, NULL, 1, '2026-03-25 14:00:00', '2026-03-25 14:00:00'),
(10, 10, 15, 5, 5, '虾饺皮薄馅大，肠粉也很正宗，推荐！', NULL, '感谢支持，欢迎常来！', '2026-03-29 09:00:00', 1, '2026-03-28 20:00:00', '2026-03-29 09:00:00'),
(11, 24, 16, 1, 3, '这次的宫保鸡丁花生不够酥脆，希望能改进', NULL, '感谢反馈，我们会改进的！', '2026-03-31 09:00:00', 1, '2026-03-30 14:00:00', '2026-03-31 09:00:00'),
(12, 25, 9,  5, 5, '基围虾很新鲜，虾饺也好吃，五星好评！', '/images/review/r12.jpg', NULL, NULL, 1, '2026-04-01 20:00:00', '2026-04-01 20:00:00');

-- ============================================================
-- 十八、插入测试数据 - 投诉（7条投诉，覆盖不同类型和状态）
-- ============================================================

INSERT INTO complaint (id, user_id, merchant_id, order_id, type, content, images, status, reply, reply_time, create_time, update_time) VALUES
(1, 10, 2, 22, 1, '菜里面发现了一根头发，非常影响食欲', '/images/complaint/c1.jpg', 2, '非常抱歉给您带来不好的体验，已安排全额退款并加强厨房卫生管理', '2026-03-19 10:00:00', '2026-03-18 14:00:00', '2026-03-19 10:00:00'),
(2, 16, 5, 23, 1, '花胶鸡煲汤和图片差距太大，汤很淡没什么料', '/images/complaint/c2.jpg', 2, '抱歉给您带来不好的体验，已退款并反馈给厨房改进', '2026-04-06 09:00:00', '2026-04-05 20:00:00', '2026-04-06 09:00:00'),
(3, 11, 1, 13, 2, '等了一个多小时还没送到，配送太慢了', NULL, 1, '正在加急处理中，非常抱歉', '2026-04-12 13:30:00', '2026-04-12 13:00:00', '2026-04-12 13:30:00'),
(4, 9,  2, 2,  3, '配送员态度非常差，直接把餐放在地上就走了', NULL, 0, NULL, NULL, '2026-02-25 20:30:00', '2026-02-25 20:30:00'),
(5, 12, 3, 20, 2, '订单显示已接单但一直没有配送，联系商家也不接电话', NULL, 2, '非常抱歉，当时店内订单过多导致延迟，已安排退款', '2026-03-09 10:00:00', '2026-03-08 12:00:00', '2026-03-09 10:00:00'),
(6, 14, 2, NULL, 3, '多次下单都出现漏送的情况，服务质量太差了', NULL, 0, NULL, NULL, '2026-04-10 15:00:00', '2026-04-10 15:00:00'),
(7, 13, 1, 8,  1, '扬州炒饭里有个小石子，差点崩到牙', '/images/complaint/c7.jpg', 1, NULL, NULL, '2026-03-20 14:00:00', '2026-03-20 14:00:00');

-- ============================================================
-- 十九、插入测试数据 - 公告（7条公告）
-- ============================================================

INSERT INTO announcement (id, title, content, image, type, status, create_time, update_time) VALUES
(1, '网上订餐系统正式上线通知',         '尊敬的用户，我们的网上订餐系统已正式上线运营！欢迎大家注册使用，首次注册可获得新人优惠券一张。', NULL, 1, 1, '2026-01-15 09:00:00', '2026-01-15 09:00:00'),
(2, '春节期间配送时间调整公告',         '春节期间（2月14日-2月20日），部分商家将暂停营业或调整营业时间，配送时间可能有所延长，请提前下单。', NULL, 1, 1, '2026-02-10 10:00:00', '2026-02-10 10:00:00'),
(3, '三八女神节满减活动',               '三八女神节特惠！3月7日-3月9日期间，全场满50减10，满100减25，满200减60！赶快下单吧！', NULL, 2, 1, '2026-03-05 08:00:00', '2026-03-05 08:00:00'),
(4, '系统升级维护通知',                 '为提升用户体验，系统将于3月20日凌晨2:00-5:00进行升级维护，届时将暂停服务，请提前做好订餐安排。', NULL, 1, 1, '2026-03-18 14:00:00', '2026-03-18 14:00:00'),
(5, '新商家入驻公告',                   '热烈欢迎"鲜味阁"等优质商家入驻本平台！新入驻商家将享受首周免配送费优惠，欢迎大家前去品尝。', NULL, 1, 1, '2026-02-15 09:00:00', '2026-02-15 09:00:00'),
(6, '清明节主题美食推荐活动',           '清明时节，品味传统美食！4月3日-4月6日，参与活动商家推出青团、艾草糕等时令美食特惠套餐。', NULL, 2, 1, '2026-04-01 10:00:00', '2026-04-01 10:00:00'),
(7, '关于加强食品安全管理的通知（草稿）', '为进一步保障用户食品安全，平台将加强对商家的资质审核和日常巡查，建立完善的食品安全追溯机制...', NULL, 1, 0, '2026-04-15 09:00:00', '2026-04-15 09:00:00');

-- ============================================================
-- 二十、插入测试数据 - 收藏
-- ============================================================

INSERT INTO favorite (id, user_id, merchant_id, create_time) VALUES
(1,  9,  1, '2026-02-20 14:30:00'),
(2,  9,  2, '2026-02-25 19:30:00'),
(3,  9,  5, '2026-04-01 19:30:00'),
(4,  10, 1, '2026-03-01 14:30:00'),
(5,  10, 3, '2026-03-05 13:00:00'),
(6,  11, 2, '2026-03-10 20:30:00'),
(7,  11, 4, '2026-03-12 14:00:00'),
(8,  12, 5, '2026-03-15 14:00:00'),
(9,  13, 1, '2026-03-20 13:00:00'),
(10, 14, 3, '2026-03-25 14:30:00'),
(11, 15, 5, '2026-03-28 20:30:00'),
(12, 16, 1, '2026-03-30 14:30:00');
