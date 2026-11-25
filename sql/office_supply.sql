-- =====================================================
-- 企业办公用品申领管理系统 数据库脚本
-- 数据库: office_supply_db
-- 字符集: utf8mb4
-- =====================================================

-- 创建数据库
DROP DATABASE IF EXISTS office_supply_db;
CREATE DATABASE office_supply_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE office_supply_db;

-- =====================================================
-- 1. 部门表
-- =====================================================
CREATE TABLE department (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '部门ID',
    dept_name VARCHAR(100) NOT NULL COMMENT '部门名称',
    leader VARCHAR(50) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态(1正常 0停用)',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- =====================================================
-- 2. 用户表
-- =====================================================
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像路径',
    dept_id BIGINT COMMENT '部门ID',
    status TINYINT DEFAULT 1 COMMENT '状态(1正常 0停用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (dept_id) REFERENCES department(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =====================================================
-- 3. 角色表
-- =====================================================
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态(1正常 0停用)',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- =====================================================
-- 4. 菜单表
-- =====================================================
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    menu_type TINYINT DEFAULT 1 COMMENT '菜单类型(1目录 2菜单 3按钮)',
    path VARCHAR(200) COMMENT '路由路径',
    icon VARCHAR(100) COMMENT '图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态(1正常 0停用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- =====================================================
-- 5. 用户角色关联表
-- =====================================================
CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- =====================================================
-- 6. 角色菜单关联表
-- =====================================================
CREATE TABLE sys_role_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
    FOREIGN KEY (menu_id) REFERENCES sys_menu(id) ON DELETE CASCADE,
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- =====================================================
-- 7. 办公用品分类表
-- =====================================================
CREATE TABLE supply_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    category_image VARCHAR(255) COMMENT '分类图片',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态(1正常 0停用)',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='办公用品分类表';

-- =====================================================
-- 8. 办公用品表
-- =====================================================
CREATE TABLE supply (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用品ID',
    supply_name VARCHAR(100) NOT NULL COMMENT '用品名称',
    category_id BIGINT COMMENT '分类ID',
    supply_image VARCHAR(255) COMMENT '用品图片',
    spec VARCHAR(100) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    price DECIMAL(10,2) DEFAULT 0 COMMENT '单价',
    stock INT DEFAULT 0 COMMENT '库存数量',
    stock_warning INT DEFAULT 10 COMMENT '库存预警值',
    status TINYINT DEFAULT 1 COMMENT '状态(1正常 0停用)',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (category_id) REFERENCES supply_category(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='办公用品表';

-- =====================================================
-- 9. 申领申请表
-- =====================================================
CREATE TABLE supply_apply (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申领ID',
    apply_no VARCHAR(50) NOT NULL UNIQUE COMMENT '申领编号',
    user_id BIGINT NOT NULL COMMENT '申领人ID',
    supply_id BIGINT NOT NULL COMMENT '用品ID',
    apply_count INT NOT NULL COMMENT '申领数量',
    apply_reason VARCHAR(500) COMMENT '申领原因',
    status TINYINT DEFAULT 0 COMMENT '状态(0待审批 1已通过 2已驳回 3已发放 4已撤销)',
    approve_user_id BIGINT COMMENT '审批人ID',
    approve_remark VARCHAR(500) COMMENT '审批意见',
    approve_time DATETIME COMMENT '审批时间',
    deliver_user_id BIGINT COMMENT '发放人ID',
    deliver_time DATETIME COMMENT '发放时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (supply_id) REFERENCES supply(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='申领申请表';

-- =====================================================
-- 10. 采购表
-- =====================================================
CREATE TABLE supply_purchase (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '采购ID',
    purchase_no VARCHAR(50) NOT NULL UNIQUE COMMENT '采购编号',
    supply_id BIGINT NOT NULL COMMENT '用品ID',
    purchase_count INT NOT NULL COMMENT '采购数量',
    purchase_price DECIMAL(10,2) COMMENT '采购单价',
    total_amount DECIMAL(10,2) COMMENT '总金额',
    supplier VARCHAR(200) COMMENT '供应商',
    user_id BIGINT COMMENT '申请人ID',
    status TINYINT DEFAULT 0 COMMENT '状态(0待审批 1已通过 2已驳回 3已入库)',
    approve_user_id BIGINT COMMENT '审批人ID',
    approve_remark VARCHAR(500) COMMENT '审批意见',
    approve_time DATETIME COMMENT '审批时间',
    storage_time DATETIME COMMENT '入库时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (supply_id) REFERENCES supply(id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购表';

-- =====================================================
-- 11. 归还记录表
-- =====================================================
CREATE TABLE supply_return (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '归还ID',
    return_no VARCHAR(50) NOT NULL UNIQUE COMMENT '归还编号',
    user_id BIGINT NOT NULL COMMENT '归还人ID',
    supply_id BIGINT NOT NULL COMMENT '用品ID',
    apply_id BIGINT COMMENT '原申领ID',
    return_count INT NOT NULL COMMENT '归还数量',
    return_reason VARCHAR(500) COMMENT '归还原因',
    status TINYINT DEFAULT 0 COMMENT '状态(0待确认 1已确认)',
    confirm_user_id BIGINT COMMENT '确认人ID',
    confirm_time DATETIME COMMENT '确认时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (supply_id) REFERENCES supply(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归还记录表';

-- =====================================================
-- 12. 公告表
-- =====================================================
CREATE TABLE announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    status TINYINT DEFAULT 1 COMMENT '状态(1已发布 0草稿)',
    create_user_id BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (create_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';


-- =====================================================
-- 插入测试数据
-- =====================================================

-- 部门测试数据
INSERT INTO department (id, dept_name, leader, phone, sort_order, status, remark) VALUES
(1, '总经理办公室', '张总', '13800000001', 1, 1, '公司最高管理层'),
(2, '行政部', '李行', '13800000002', 2, 1, '负责公司行政事务'),
(3, '财务部', '王财', '13800000003', 3, 1, '负责公司财务管理'),
(4, '技术部', '赵技', '13800000004', 4, 1, '负责软件研发'),
(5, '市场部', '孙市', '13800000005', 5, 1, '负责市场推广'),
(6, '人力资源部', '周人', '13800000006', 6, 1, '负责人事管理'),
(7, '销售部', '吴销', '13800000007', 7, 1, '负责产品销售'),
(8, '采购部', '郑采', '13800000008', 8, 1, '负责物资采购');

-- 用户测试数据(密码都是123456，MD5加密后为e10adc3949ba59abbe56e057f20f883e)
INSERT INTO sys_user (id, username, password, real_name, phone, email, dept_id, status) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13900000001', 'admin@company.com', 1, 1),
(2, 'manager_xz', 'e10adc3949ba59abbe56e057f20f883e', '李行政', '13900000002', 'lixz@company.com', 2, 1),
(3, 'manager_cw', 'e10adc3949ba59abbe56e057f20f883e', '王财务', '13900000003', 'wangcw@company.com', 3, 1),
(4, 'manager_js', 'e10adc3949ba59abbe56e057f20f883e', '赵技术', '13900000004', 'zhaojs@company.com', 4, 1),
(5, 'warehouse', 'e10adc3949ba59abbe56e057f20f883e', '仓库张管', '13900000005', 'warehouse@company.com', 2, 1),
(6, 'emp_zhang', 'e10adc3949ba59abbe56e057f20f883e', '张三', '13900000006', 'zhangsan@company.com', 4, 1),
(7, 'emp_li', 'e10adc3949ba59abbe56e057f20f883e', '李四', '13900000007', 'lisi@company.com', 4, 1),
(8, 'emp_wang', 'e10adc3949ba59abbe56e057f20f883e', '王五', '13900000008', 'wangwu@company.com', 5, 1),
(9, 'emp_zhao', 'e10adc3949ba59abbe56e057f20f883e', '赵六', '13900000009', 'zhaoliu@company.com', 3, 1),
(10, 'emp_sun', 'e10adc3949ba59abbe56e057f20f883e', '孙七', '13900000010', 'sunqi@company.com', 6, 1),
(11, 'emp_zhou', 'e10adc3949ba59abbe56e057f20f883e', '周八', '13900000011', 'zhouba@company.com', 7, 1),
(12, 'emp_wu', 'e10adc3949ba59abbe56e057f20f883e', '吴九', '13900000012', 'wujiu@company.com', 5, 1),
(13, 'manager_sc', 'e10adc3949ba59abbe56e057f20f883e', '孙市场', '13900000013', 'sunsc@company.com', 5, 1),
(14, 'manager_rl', 'e10adc3949ba59abbe56e057f20f883e', '周人力', '13900000014', 'zhourl@company.com', 6, 1),
(15, 'emp_qian', 'e10adc3949ba59abbe56e057f20f883e', '钱十', '13900000015', 'qianshi@company.com', 7, 1);

-- 角色测试数据
INSERT INTO sys_role (id, role_name, role_key, sort_order, status, remark) VALUES
(1, '超级管理员', 'admin', 1, 1, '拥有系统全部权限'),
(2, '部门经理', 'manager', 2, 1, '审批本部门员工的申领申请'),
(3, '仓库管理员', 'warehouse', 3, 1, '管理办公用品库存'),
(4, '普通员工', 'employee', 4, 1, '提交办公用品申领申请');

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 2),
(4, 2),
(5, 3),
(6, 4),
(7, 4),
(8, 4),
(9, 4),
(10, 4),
(11, 4),
(12, 4),
(13, 2),
(14, 2),
(15, 4);

-- 菜单测试数据
INSERT INTO sys_menu (id, menu_name, parent_id, menu_type, path, icon, sort_order, status) VALUES
-- 顶级菜单
(1, '首页', 0, 2, '/dashboard', 'HomeFilled', 1, 1),
(2, '系统管理', 0, 1, '/system', 'Setting', 2, 1),
(3, '部门管理', 0, 2, '/department', 'OfficeBuilding', 3, 1),
(4, '用品分类', 0, 2, '/category', 'Grid', 4, 1),
(5, '办公用品', 0, 2, '/supply', 'Box', 5, 1),
(6, '申领管理', 0, 1, '/apply', 'Document', 6, 1),
(7, '采购管理', 0, 1, '/purchase', 'ShoppingCart', 7, 1),
(8, '归还管理', 0, 2, '/return', 'RefreshLeft', 8, 1),
(9, '公告管理', 0, 2, '/announcement', 'Bell', 9, 1),
-- 系统管理子菜单
(10, '用户管理', 2, 2, '/system/user', 'User', 1, 1),
(11, '角色管理', 2, 2, '/system/role', 'UserFilled', 2, 1),
(12, '菜单管理', 2, 2, '/system/menu', 'Menu', 3, 1),
-- 申领管理子菜单
(13, '我的申领', 6, 2, '/apply/mine', 'EditPen', 1, 1),
(14, '申领审批', 6, 2, '/apply/approve', 'Stamp', 2, 1),
(15, '申领记录', 6, 2, '/apply/record', 'Notebook', 3, 1),
-- 采购管理子菜单
(16, '采购申请', 7, 2, '/purchase/apply', 'DocumentAdd', 1, 1),
(17, '采购审批', 7, 2, '/purchase/approve', 'DocumentChecked', 2, 1);

-- 角色菜单关联（超级管理员拥有所有菜单）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),
-- 部门经理
(2,1),(2,3),(2,5),(2,6),(2,9),(2,13),(2,14),(2,15),
-- 仓库管理员
(3,1),(3,4),(3,5),(3,6),(3,7),(3,8),(3,9),(3,13),(3,15),(3,16),(3,17),
-- 普通员工
(4,1),(4,5),(4,6),(4,8),(4,9),(4,13);

-- 办公用品分类测试数据
INSERT INTO supply_category (id, category_name, sort_order, status, remark) VALUES
(1, '书写工具', 1, 1, '各种笔类、墨水等书写用具'),
(2, '纸张本册', 2, 1, '各类纸张、笔记本、便签等'),
(3, '文件管理', 3, 1, '文件夹、档案袋、文件架等'),
(4, '桌面用品', 4, 1, '订书机、胶带、剪刀等'),
(5, '电子设备', 5, 1, 'U盘、鼠标、键盘等'),
(6, '清洁用品', 6, 1, '纸巾、垃圾袋等清洁物品'),
(7, '会议用品', 7, 1, '白板笔、投影配件等'),
(8, '打印耗材', 8, 1, '墨盒、硒鼓、打印纸等');

-- 办公用品测试数据
INSERT INTO supply (id, supply_name, category_id, spec, unit, price, stock, stock_warning, status, remark) VALUES
(1, '中性笔（黑色）', 1, '0.5mm', '支', 2.50, 500, 50, 1, '日常办公用笔'),
(2, '中性笔（红色）', 1, '0.5mm', '支', 2.50, 300, 30, 1, '批阅用笔'),
(3, '中性笔（蓝色）', 1, '0.5mm', '支', 2.50, 200, 30, 1, '签字用笔'),
(4, '铅笔', 1, '2B', '支', 1.00, 400, 40, 1, '绘图用铅笔'),
(5, '荧光笔套装', 1, '6色', '套', 12.00, 100, 15, 1, '标记重点使用'),
(6, 'A4打印纸', 2, '70g 500张/包', '包', 25.00, 200, 20, 1, '日常打印用纸'),
(7, 'A3打印纸', 2, '70g 500张/包', '包', 45.00, 50, 10, 1, '大幅打印用纸'),
(8, '软面抄笔记本', 2, 'A5 80页', '本', 5.00, 300, 30, 1, '会议记录本'),
(9, '硬面抄笔记本', 2, 'A5 100页', '本', 8.00, 150, 20, 1, '工作笔记本'),
(10, '便利贴', 2, '76×76mm 100张', '本', 3.00, 500, 50, 1, '桌面提醒便签'),
(11, '文件夹', 3, 'A4 双夹', '个', 6.00, 200, 20, 1, '资料整理文件夹'),
(12, '档案袋', 3, 'A4 牛皮纸', '个', 1.50, 500, 50, 1, '文件归档用'),
(13, '文件架', 3, '三层', '个', 25.00, 30, 5, 1, '桌面文件收纳'),
(14, '资料册', 3, 'A4 60页', '本', 15.00, 80, 10, 1, '资料展示册'),
(15, '订书机', 4, '中号', '台', 15.00, 50, 8, 1, '桌面订书机'),
(16, '订书钉', 4, '24/6 1000枚', '盒', 3.00, 300, 30, 1, '配套订书钉'),
(17, '透明胶带', 4, '宽18mm', '卷', 2.00, 200, 30, 1, '日常粘贴用'),
(18, '剪刀', 4, '不锈钢 170mm', '把', 8.00, 60, 10, 1, '办公剪刀'),
(19, '计算器', 4, '12位 太阳能', '台', 35.00, 40, 5, 1, '财务计算器'),
(20, 'U盘', 5, '32GB USB3.0', '个', 45.00, 30, 5, 1, '数据存储'),
(21, '无线鼠标', 5, '2.4GHz', '个', 59.00, 25, 5, 1, '办公无线鼠标'),
(22, '鼠标垫', 5, '加大号', '个', 15.00, 80, 10, 1, '桌面鼠标垫'),
(23, '抽纸', 6, '200抽/盒', '盒', 4.00, 500, 50, 1, '桌面抽纸'),
(24, '垃圾袋', 6, '45×50cm 30只', '卷', 5.00, 200, 30, 1, '日常清洁用'),
(25, '白板笔', 7, '黑色 可擦', '支', 5.00, 100, 15, 1, '会议白板书写'),
(26, '白板擦', 7, '磁性', '个', 8.00, 30, 5, 1, '白板清洁'),
(27, '墨盒（黑色）', 8, 'HP 680', '个', 85.00, 20, 5, 1, 'HP打印机黑色墨盒'),
(28, '墨盒（彩色）', 8, 'HP 680', '个', 95.00, 15, 5, 1, 'HP打印机彩色墨盒'),
(29, '硒鼓', 8, 'HP CF228A', '个', 280.00, 8, 3, 1, 'HP激光打印机硒鼓'),
(30, '回形针', 4, '29mm 100枚/盒', '盒', 2.00, 250, 30, 1, '文件整理回形针');

-- 申领申请测试数据
INSERT INTO supply_apply (id, apply_no, user_id, supply_id, apply_count, apply_reason, status, approve_user_id, approve_remark, approve_time, deliver_user_id, deliver_time, create_time) VALUES
(1, 'SL202601001', 6, 1, 10, '日常办公书写需要', 3, 4, '同意', '2026-01-05 10:30:00', 5, '2026-01-05 14:00:00', '2026-01-05 09:00:00'),
(2, 'SL202601002', 7, 6, 5, '打印项目文档', 3, 4, '同意', '2026-01-06 11:00:00', 5, '2026-01-06 15:00:00', '2026-01-06 09:30:00'),
(3, 'SL202601003', 8, 8, 3, '记录会议内容', 1, 13, '同意，批准领用', '2026-01-07 14:00:00', NULL, NULL, '2026-01-07 10:00:00'),
(4, 'SL202601004', 9, 19, 1, '财务核算使用', 3, 3, '同意', '2026-01-08 09:30:00', 5, '2026-01-08 11:00:00', '2026-01-08 08:30:00'),
(5, 'SL202601005', 6, 20, 1, '存储项目资料', 2, 4, '库存不足，暂缓', '2026-01-09 16:00:00', NULL, NULL, '2026-01-09 14:00:00'),
(6, 'SL202601006', 10, 10, 5, '日常办公提醒使用', 3, 14, '同意', '2026-01-10 10:00:00', 5, '2026-01-10 14:30:00', '2026-01-10 09:00:00'),
(7, 'SL202601007', 11, 1, 5, '客户签单用笔', 3, 13, '同意', '2026-01-12 11:00:00', 5, '2026-01-12 15:00:00', '2026-01-12 09:30:00'),
(8, 'SL202601008', 12, 11, 2, '整理市场调研资料', 0, NULL, NULL, NULL, NULL, NULL, '2026-01-15 10:00:00'),
(9, 'SL202602001', 6, 5, 2, '代码审查标记', 3, 4, '同意', '2026-02-03 09:00:00', 5, '2026-02-03 10:00:00', '2026-02-02 16:00:00'),
(10, 'SL202602002', 7, 22, 1, '鼠标垫破损需更换', 3, 4, '同意', '2026-02-05 10:00:00', 5, '2026-02-05 14:00:00', '2026-02-05 09:00:00'),
(11, 'SL202602003', 9, 6, 3, '打印财务报表', 3, 3, '同意', '2026-02-06 11:00:00', 5, '2026-02-06 15:00:00', '2026-02-06 09:30:00'),
(12, 'SL202602004', 10, 23, 10, '部门用纸巾', 1, 14, '同意', '2026-02-07 14:00:00', NULL, NULL, '2026-02-07 10:00:00'),
(13, 'SL202602005', 15, 1, 5, '销售合同签字', 3, 13, '同意', '2026-02-10 09:00:00', 5, '2026-02-10 11:00:00', '2026-02-09 16:00:00'),
(14, 'SL202602006', 8, 6, 2, '打印营销方案', 0, NULL, NULL, NULL, NULL, NULL, '2026-02-15 09:00:00'),
(15, 'SL202602007', 11, 17, 3, '包装快递使用', 3, 13, '同意', '2026-02-18 10:00:00', 5, '2026-02-18 14:00:00', '2026-02-18 09:00:00'),
(16, 'SL202603001', 6, 21, 1, '无线鼠标', 0, NULL, NULL, NULL, NULL, NULL, '2026-03-01 09:00:00'),
(17, 'SL202603002', 7, 8, 2, '新项目记录', 0, NULL, NULL, NULL, NULL, NULL, '2026-03-01 10:00:00'),
(18, 'SL202512001', 6, 1, 8, '年终总结用笔', 3, 4, '同意', '2025-12-05 10:00:00', 5, '2025-12-05 14:00:00', '2025-12-05 09:00:00'),
(19, 'SL202512002', 8, 6, 3, '年度报告打印', 3, 13, '同意', '2025-12-10 09:00:00', 5, '2025-12-10 11:00:00', '2025-12-10 08:30:00'),
(20, 'SL202511001', 7, 10, 10, '便签提示', 3, 4, '同意', '2025-11-10 10:00:00', 5, '2025-11-10 15:00:00', '2025-11-10 09:00:00'),
(21, 'SL202510001', 9, 15, 1, '订书机使用', 3, 3, '同意', '2025-10-15 10:00:00', 5, '2025-10-15 14:00:00', '2025-10-15 09:00:00'),
(22, 'SL202509001', 10, 8, 2, '培训笔记', 3, 14, '同意', '2025-09-08 11:00:00', 5, '2025-09-08 15:00:00', '2025-09-08 09:00:00'),
(23, 'SL202508001', 11, 6, 2, '客户资料打印', 3, 13, '同意', '2025-08-20 10:00:00', 5, '2025-08-20 14:00:00', '2025-08-20 09:30:00'),
(24, 'SL202507001', 6, 16, 3, '装订文件', 3, 4, '同意', '2025-07-15 10:00:00', 5, '2025-07-15 14:00:00', '2025-07-15 09:00:00'),
(25, 'SL202506001', 12, 1, 5, '日常用笔', 3, 13, '同意', '2025-06-10 09:00:00', 5, '2025-06-10 11:00:00', '2025-06-10 08:30:00');

-- 采购测试数据
INSERT INTO supply_purchase (id, purchase_no, supply_id, purchase_count, purchase_price, total_amount, supplier, user_id, status, approve_user_id, approve_remark, approve_time, storage_time, remark, create_time) VALUES
(1, 'CG202601001', 1, 1000, 2.00, 2000.00, '晨光文具旗舰店', 5, 3, 1, '同意采购', '2026-01-03 10:00:00', '2026-01-04 09:00:00', '季度常规采购', '2026-01-02 14:00:00'),
(2, 'CG202601002', 6, 500, 22.00, 11000.00, '金光纸业', 5, 3, 1, '同意', '2026-01-03 11:00:00', '2026-01-05 09:00:00', '补充A4纸库存', '2026-01-02 15:00:00'),
(3, 'CG202601003', 27, 50, 78.00, 3900.00, 'HP官方授权店', 5, 3, 1, '同意', '2026-01-10 10:00:00', '2026-01-12 09:00:00', '打印机墨盒采购', '2026-01-09 16:00:00'),
(4, 'CG202602001', 8, 500, 4.50, 2250.00, '齐心办公', 5, 3, 1, '同意采购', '2026-02-05 10:00:00', '2026-02-06 09:00:00', '笔记本采购', '2026-02-04 14:00:00'),
(5, 'CG202602002', 23, 1000, 3.50, 3500.00, '维达纸业', 5, 3, 1, '同意', '2026-02-10 10:00:00', '2026-02-11 09:00:00', '清洁用品补充', '2026-02-09 16:00:00'),
(6, 'CG202602003', 21, 30, 52.00, 1560.00, '罗技官方店', 5, 1, 1, '同意', '2026-02-20 10:00:00', NULL, '无线鼠标采购', '2026-02-19 14:00:00'),
(7, 'CG202603001', 29, 10, 260.00, 2600.00, 'HP官方授权店', 5, 0, NULL, NULL, NULL, NULL, '硒鼓采购', '2026-03-01 09:00:00'),
(8, 'CG202512001', 1, 800, 2.00, 1600.00, '晨光文具店', 5, 3, 1, '同意', '2025-12-03 10:00:00', '2025-12-04 09:00:00', '年末补充', '2025-12-02 14:00:00'),
(9, 'CG202511001', 6, 300, 23.00, 6900.00, '金光纸业', 5, 3, 1, '同意', '2025-11-08 10:00:00', '2025-11-09 09:00:00', 'A4纸采购', '2025-11-07 14:00:00'),
(10, 'CG202510001', 20, 50, 42.00, 2100.00, '金士顿旗舰店', 5, 3, 1, '同意', '2025-10-12 10:00:00', '2025-10-13 09:00:00', 'U盘采购', '2025-10-11 14:00:00'),
(11, 'CG202509001', 25, 200, 4.50, 900.00, '白雪文具', 5, 3, 1, '同意', '2025-09-05 10:00:00', '2025-09-06 09:00:00', '白板笔补充', '2025-09-04 14:00:00'),
(12, 'CG202508001', 11, 300, 5.50, 1650.00, '齐心办公', 5, 3, 1, '同意', '2025-08-15 10:00:00', '2025-08-16 09:00:00', '文件夹采购', '2025-08-14 14:00:00'),
(13, 'CG202507001', 10, 500, 2.50, 1250.00, '得力办公', 5, 3, 1, '同意', '2025-07-10 10:00:00', '2025-07-11 09:00:00', '便利贴采购', '2025-07-09 14:00:00'),
(14, 'CG202506001', 15, 100, 13.00, 1300.00, '得力办公', 5, 3, 1, '同意', '2025-06-05 10:00:00', '2025-06-06 09:00:00', '订书机采购', '2025-06-04 14:00:00');

-- 归还记录测试数据
INSERT INTO supply_return (id, return_no, user_id, supply_id, apply_id, return_count, return_reason, status, confirm_user_id, confirm_time, create_time) VALUES
(1, 'GH202601001', 6, 19, 4, 1, '计算器使用完毕归还', 1, 5, '2026-01-20 14:00:00', '2026-01-20 10:00:00'),
(2, 'GH202602001', 10, 10, 6, 2, '便签剩余归还', 1, 5, '2026-02-15 14:00:00', '2026-02-15 10:00:00'),
(3, 'GH202602002', 11, 1, 7, 2, '签单笔剩余归还', 0, NULL, NULL, '2026-02-20 09:00:00'),
(4, 'GH202601002', 9, 15, 21, 1, '订书机使用完毕归还', 1, 5, '2026-01-25 14:00:00', '2026-01-25 10:00:00'),
(5, 'GH202512001', 6, 16, 24, 1, '订书钉用剩归还', 1, 5, '2025-12-20 14:00:00', '2025-12-20 10:00:00');

-- 公告测试数据
INSERT INTO announcement (id, title, content, status, create_user_id, create_time) VALUES
(1, '关于规范办公用品申领流程的通知', '各部门同事：\n\n为进一步规范办公用品的管理和使用，经公司研究决定，自即日起，所有办公用品的申领须通过本系统提交申请，经部门经理审批后方可领取。请各部门员工按需申领，杜绝浪费。\n\n特此通知。\n\n行政部\n2026年1月2日', 1, 1, '2026-01-02 09:00:00'),
(2, '2026年第一季度办公用品采购计划', '各部门：\n\n请各部门于2026年1月15日前提交第一季度办公用品需求计划，以便行政部统一采购。请在系统中填写具体的用品名称、规格和数量。\n\n行政部\n2026年1月5日', 1, 1, '2026-01-05 10:00:00'),
(3, '关于办公用品节约使用的倡议', '全体同事：\n\n为践行节约理念，建设节约型企业，现倡议全体员工在日常办公中注意节约使用办公用品，做到物尽其用，减少浪费。特别是纸张使用方面，提倡双面打印、无纸化办公。\n\n行政部\n2026年1月10日', 1, 1, '2026-01-10 09:00:00'),
(4, '春节放假通知', '全体员工：\n\n根据国家法定假日安排，我公司2026年春节假期为1月26日至2月1日，共7天。请各部门提前做好工作安排，确保假期前后工作衔接顺畅。如需在假期前申领办公用品，请在1月23日前完成申请。\n\n祝大家春节快乐！\n\n行政部\n2026年1月15日', 1, 1, '2026-01-15 09:00:00'),
(5, '办公用品库房搬迁通知', '各部门：\n\n因公司办公区域调整，办公用品库房将于2026年3月1日搬迁至B栋一楼。搬迁期间（3月1日-3月3日）暂停办公用品发放，请各部门提前做好储备。\n\n行政部\n2026年2月25日', 1, 1, '2026-02-25 09:00:00'),
(6, '新增办公用品类目通知', '各部门：\n\n为满足各部门日常办公需求，本月新增以下办公用品类目：电子设备配件、会议用品。如有需要请通过系统进行申领。\n\n行政部\n2026年2月10日', 1, 1, '2026-02-10 09:00:00');

-- 图片回填（本地 uploads，按用品名称 / 分类名称匹配）
UPDATE supply SET supply_image='/uploads/supply/s01.jpg' WHERE id=1;
UPDATE supply SET supply_image='/uploads/supply/s01.jpg' WHERE id=2;
UPDATE supply SET supply_image='/uploads/supply/s01.jpg' WHERE id=3;
UPDATE supply SET supply_image='/uploads/supply/s02.jpg' WHERE id=4;
UPDATE supply SET supply_image='/uploads/supply/s03.jpg' WHERE id=5;
UPDATE supply SET supply_image='/uploads/supply/s04.jpg' WHERE id=6;
UPDATE supply SET supply_image='/uploads/supply/s04.jpg' WHERE id=7;
UPDATE supply SET supply_image='/uploads/supply/s05.jpg' WHERE id=8;
UPDATE supply SET supply_image='/uploads/supply/s05.jpg' WHERE id=9;
UPDATE supply SET supply_image='/uploads/supply/s06.jpg' WHERE id=10;
UPDATE supply SET supply_image='/uploads/supply/s07.jpg' WHERE id=11;
UPDATE supply SET supply_image='/uploads/supply/s07.jpg' WHERE id=12;
UPDATE supply SET supply_image='/uploads/supply/s08.jpg' WHERE id=13;
UPDATE supply SET supply_image='/uploads/supply/s07.jpg' WHERE id=14;
UPDATE supply SET supply_image='/uploads/supply/s09.jpg' WHERE id=15;
UPDATE supply SET supply_image='/uploads/supply/s09.jpg' WHERE id=16;
UPDATE supply SET supply_image='/uploads/supply/s09.jpg' WHERE id=17;
UPDATE supply SET supply_image='/uploads/supply/s09.jpg' WHERE id=18;
UPDATE supply SET supply_image='/uploads/supply/s10.jpg' WHERE id=19;
UPDATE supply SET supply_image='/uploads/supply/s11.jpg' WHERE id=20;
UPDATE supply SET supply_image='/uploads/supply/s11.jpg' WHERE id=21;
UPDATE supply SET supply_image='/uploads/supply/s11.jpg' WHERE id=22;
UPDATE supply SET supply_image='/uploads/supply/s12.jpg' WHERE id=23;
UPDATE supply SET supply_image='/uploads/supply/s12.jpg' WHERE id=24;
UPDATE supply SET supply_image='/uploads/supply/s13.jpg' WHERE id=25;
UPDATE supply SET supply_image='/uploads/supply/s13.jpg' WHERE id=26;
UPDATE supply SET supply_image='/uploads/supply/s14.jpg' WHERE id=27;
UPDATE supply SET supply_image='/uploads/supply/s14.jpg' WHERE id=28;
UPDATE supply SET supply_image='/uploads/supply/s14.jpg' WHERE id=29;
UPDATE supply SET supply_image='/uploads/supply/s09.jpg' WHERE id=30;
UPDATE supply_category SET category_image='/uploads/supply/s01.jpg' WHERE id=1;
UPDATE supply_category SET category_image='/uploads/supply/s04.jpg' WHERE id=2;
UPDATE supply_category SET category_image='/uploads/supply/s07.jpg' WHERE id=3;
UPDATE supply_category SET category_image='/uploads/supply/s09.jpg' WHERE id=4;
UPDATE supply_category SET category_image='/uploads/supply/s11.jpg' WHERE id=5;
UPDATE supply_category SET category_image='/uploads/supply/s12.jpg' WHERE id=6;
UPDATE supply_category SET category_image='/uploads/supply/s13.jpg' WHERE id=7;
UPDATE supply_category SET category_image='/uploads/supply/s14.jpg' WHERE id=8;
UPDATE sys_user SET avatar='/uploads/avatar/e1.jpg' WHERE id=1;
UPDATE sys_user SET avatar='/uploads/avatar/e2.jpg' WHERE id=2;
UPDATE sys_user SET avatar='/uploads/avatar/e3.jpg' WHERE id=3;
UPDATE sys_user SET avatar='/uploads/avatar/e1.jpg' WHERE id=4;
UPDATE sys_user SET avatar='/uploads/avatar/e2.jpg' WHERE id=5;
UPDATE sys_user SET avatar='/uploads/avatar/e3.jpg' WHERE id=6;
UPDATE sys_user SET avatar='/uploads/avatar/e1.jpg' WHERE id=7;
UPDATE sys_user SET avatar='/uploads/avatar/e2.jpg' WHERE id=8;
UPDATE sys_user SET avatar='/uploads/avatar/e3.jpg' WHERE id=9;
UPDATE sys_user SET avatar='/uploads/avatar/e1.jpg' WHERE id=10;
UPDATE sys_user SET avatar='/uploads/avatar/e2.jpg' WHERE id=11;
UPDATE sys_user SET avatar='/uploads/avatar/e3.jpg' WHERE id=12;
UPDATE sys_user SET avatar='/uploads/avatar/e1.jpg' WHERE id=13;
UPDATE sys_user SET avatar='/uploads/avatar/e2.jpg' WHERE id=14;
UPDATE sys_user SET avatar='/uploads/avatar/e3.jpg' WHERE id=15;

-- 建档/注册时间（分散到 2025 年上半年，且早于最早的申领）
UPDATE supply SET create_time='2025-03-05 09:00:00', update_time='2025-03-05 09:00:00' WHERE id=1;
UPDATE supply SET create_time='2025-03-07 10:17:11', update_time='2025-03-07 10:17:11' WHERE id=2;
UPDATE supply SET create_time='2025-03-10 11:34:22', update_time='2025-03-10 11:34:22' WHERE id=3;
UPDATE supply SET create_time='2025-03-12 12:51:33', update_time='2025-03-12 12:51:33' WHERE id=4;
UPDATE supply SET create_time='2025-03-15 13:08:44', update_time='2025-03-15 13:08:44' WHERE id=5;
UPDATE supply SET create_time='2025-03-18 14:25:55', update_time='2025-03-18 14:25:55' WHERE id=6;
UPDATE supply SET create_time='2025-03-20 15:42:06', update_time='2025-03-20 15:42:06' WHERE id=7;
UPDATE supply SET create_time='2025-03-23 16:59:17', update_time='2025-03-23 16:59:17' WHERE id=8;
UPDATE supply SET create_time='2025-03-25 09:16:28', update_time='2025-03-25 09:16:28' WHERE id=9;
UPDATE supply SET create_time='2025-03-28 10:33:39', update_time='2025-03-28 10:33:39' WHERE id=10;
UPDATE supply SET create_time='2025-03-31 11:50:50', update_time='2025-03-31 11:50:50' WHERE id=11;
UPDATE supply SET create_time='2025-04-02 12:07:01', update_time='2025-04-02 12:07:01' WHERE id=12;
UPDATE supply SET create_time='2025-04-05 13:24:12', update_time='2025-04-05 13:24:12' WHERE id=13;
UPDATE supply SET create_time='2025-04-08 14:41:23', update_time='2025-04-08 14:41:23' WHERE id=14;
UPDATE supply SET create_time='2025-04-10 15:58:34', update_time='2025-04-10 15:58:34' WHERE id=15;
UPDATE supply SET create_time='2025-04-13 16:15:45', update_time='2025-04-13 16:15:45' WHERE id=16;
UPDATE supply SET create_time='2025-04-15 09:32:56', update_time='2025-04-15 09:32:56' WHERE id=17;
UPDATE supply SET create_time='2025-04-18 10:49:07', update_time='2025-04-18 10:49:07' WHERE id=18;
UPDATE supply SET create_time='2025-04-21 11:06:18', update_time='2025-04-21 11:06:18' WHERE id=19;
UPDATE supply SET create_time='2025-04-23 12:23:29', update_time='2025-04-23 12:23:29' WHERE id=20;
UPDATE supply SET create_time='2025-04-26 13:40:40', update_time='2025-04-26 13:40:40' WHERE id=21;
UPDATE supply SET create_time='2025-04-29 14:57:51', update_time='2025-04-29 14:57:51' WHERE id=22;
UPDATE supply SET create_time='2025-05-01 15:14:02', update_time='2025-05-01 15:14:02' WHERE id=23;
UPDATE supply SET create_time='2025-05-04 16:31:13', update_time='2025-05-04 16:31:13' WHERE id=24;
UPDATE supply SET create_time='2025-05-06 09:48:24', update_time='2025-05-06 09:48:24' WHERE id=25;
UPDATE supply SET create_time='2025-05-09 10:05:35', update_time='2025-05-09 10:05:35' WHERE id=26;
UPDATE supply SET create_time='2025-05-12 11:22:46', update_time='2025-05-12 11:22:46' WHERE id=27;
UPDATE supply SET create_time='2025-05-14 12:39:57', update_time='2025-05-14 12:39:57' WHERE id=28;
UPDATE supply SET create_time='2025-05-17 13:56:08', update_time='2025-05-17 13:56:08' WHERE id=29;
UPDATE supply SET create_time='2025-05-20 14:13:19', update_time='2025-05-20 14:13:19' WHERE id=30;
UPDATE sys_user SET create_time='2025-02-10 09:00:00', update_time='2025-02-10 09:00:00' WHERE id=1;
UPDATE sys_user SET create_time='2025-02-16 10:17:11', update_time='2025-02-16 10:17:11' WHERE id=2;
UPDATE sys_user SET create_time='2025-02-23 11:34:22', update_time='2025-02-23 11:34:22' WHERE id=3;
UPDATE sys_user SET create_time='2025-03-02 12:51:33', update_time='2025-03-02 12:51:33' WHERE id=4;
UPDATE sys_user SET create_time='2025-03-08 13:08:44', update_time='2025-03-08 13:08:44' WHERE id=5;
UPDATE sys_user SET create_time='2025-03-15 14:25:55', update_time='2025-03-15 14:25:55' WHERE id=6;
UPDATE sys_user SET create_time='2025-03-22 15:42:06', update_time='2025-03-22 15:42:06' WHERE id=7;
UPDATE sys_user SET create_time='2025-03-29 16:59:17', update_time='2025-03-29 16:59:17' WHERE id=8;
UPDATE sys_user SET create_time='2025-04-04 09:16:28', update_time='2025-04-04 09:16:28' WHERE id=9;
UPDATE sys_user SET create_time='2025-04-11 10:33:39', update_time='2025-04-11 10:33:39' WHERE id=10;
UPDATE sys_user SET create_time='2025-04-18 11:50:50', update_time='2025-04-18 11:50:50' WHERE id=11;
UPDATE sys_user SET create_time='2025-04-24 12:07:01', update_time='2025-04-24 12:07:01' WHERE id=12;
UPDATE sys_user SET create_time='2025-05-01 13:24:12', update_time='2025-05-01 13:24:12' WHERE id=13;
UPDATE sys_user SET create_time='2025-05-08 14:41:23', update_time='2025-05-08 14:41:23' WHERE id=14;
UPDATE sys_user SET create_time='2025-05-15 15:58:34', update_time='2025-05-15 15:58:34' WHERE id=15;

-- 基础数据建档时间（角色/菜单/部门/分类，均早于业务数据）
UPDATE sys_role SET create_time='2025-01-03 09:00:00', update_time='2025-01-03 09:00:00' WHERE id=1;
UPDATE sys_role SET create_time='2025-01-04 10:13:07', update_time='2025-01-04 10:13:07' WHERE id=2;
UPDATE sys_role SET create_time='2025-01-05 11:26:14', update_time='2025-01-05 11:26:14' WHERE id=3;
UPDATE sys_role SET create_time='2025-01-06 12:39:21', update_time='2025-01-06 12:39:21' WHERE id=4;
UPDATE sys_menu SET create_time='2025-01-03 09:00:00', update_time='2025-01-03 09:00:00' WHERE id=1;
UPDATE sys_menu SET create_time='2025-01-03 10:13:07', update_time='2025-01-03 10:13:07' WHERE id=2;
UPDATE sys_menu SET create_time='2025-01-03 11:26:14', update_time='2025-01-03 11:26:14' WHERE id=3;
UPDATE sys_menu SET create_time='2025-01-04 12:39:21', update_time='2025-01-04 12:39:21' WHERE id=4;
UPDATE sys_menu SET create_time='2025-01-04 13:52:28', update_time='2025-01-04 13:52:28' WHERE id=5;
UPDATE sys_menu SET create_time='2025-01-05 14:05:35', update_time='2025-01-05 14:05:35' WHERE id=6;
UPDATE sys_menu SET create_time='2025-01-05 15:18:42', update_time='2025-01-05 15:18:42' WHERE id=7;
UPDATE sys_menu SET create_time='2025-01-06 09:31:49', update_time='2025-01-06 09:31:49' WHERE id=8;
UPDATE sys_menu SET create_time='2025-01-06 10:44:56', update_time='2025-01-06 10:44:56' WHERE id=9;
UPDATE sys_menu SET create_time='2025-01-06 11:57:03', update_time='2025-01-06 11:57:03' WHERE id=10;
UPDATE sys_menu SET create_time='2025-01-07 12:10:10', update_time='2025-01-07 12:10:10' WHERE id=11;
UPDATE sys_menu SET create_time='2025-01-07 13:23:17', update_time='2025-01-07 13:23:17' WHERE id=12;
UPDATE sys_menu SET create_time='2025-01-08 14:36:24', update_time='2025-01-08 14:36:24' WHERE id=13;
UPDATE sys_menu SET create_time='2025-01-08 15:49:31', update_time='2025-01-08 15:49:31' WHERE id=14;
UPDATE sys_menu SET create_time='2025-01-09 09:02:38', update_time='2025-01-09 09:02:38' WHERE id=15;
UPDATE sys_menu SET create_time='2025-01-09 10:15:45', update_time='2025-01-09 10:15:45' WHERE id=16;
UPDATE sys_menu SET create_time='2025-01-10 11:28:52', update_time='2025-01-10 11:28:52' WHERE id=17;
UPDATE department SET create_time='2025-01-08 09:00:00', update_time='2025-01-08 09:00:00' WHERE id=1;
UPDATE department SET create_time='2025-01-09 10:13:07', update_time='2025-01-09 10:13:07' WHERE id=2;
UPDATE department SET create_time='2025-01-11 11:26:14', update_time='2025-01-11 11:26:14' WHERE id=3;
UPDATE department SET create_time='2025-01-13 12:39:21', update_time='2025-01-13 12:39:21' WHERE id=4;
UPDATE department SET create_time='2025-01-14 13:52:28', update_time='2025-01-14 13:52:28' WHERE id=5;
UPDATE department SET create_time='2025-01-16 14:05:35', update_time='2025-01-16 14:05:35' WHERE id=6;
UPDATE department SET create_time='2025-01-18 15:18:42', update_time='2025-01-18 15:18:42' WHERE id=7;
UPDATE department SET create_time='2025-01-20 09:31:49', update_time='2025-01-20 09:31:49' WHERE id=8;
UPDATE supply_category SET create_time='2025-02-10 09:00:00', update_time='2025-02-10 09:00:00' WHERE id=1;
UPDATE supply_category SET create_time='2025-02-12 10:13:07', update_time='2025-02-12 10:13:07' WHERE id=2;
UPDATE supply_category SET create_time='2025-02-14 11:26:14', update_time='2025-02-14 11:26:14' WHERE id=3;
UPDATE supply_category SET create_time='2025-02-16 12:39:21', update_time='2025-02-16 12:39:21' WHERE id=4;
UPDATE supply_category SET create_time='2025-02-18 13:52:28', update_time='2025-02-18 13:52:28' WHERE id=5;
UPDATE supply_category SET create_time='2025-02-20 14:05:35', update_time='2025-02-20 14:05:35' WHERE id=6;
UPDATE supply_category SET create_time='2025-02-22 15:18:42', update_time='2025-02-22 15:18:42' WHERE id=7;
UPDATE supply_category SET create_time='2025-02-25 09:31:49', update_time='2025-02-25 09:31:49' WHERE id=8;
