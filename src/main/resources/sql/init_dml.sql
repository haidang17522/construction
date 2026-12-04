INSERT INTO ROLES (ID, CODE, NAME, DESCRIPTION, STATUS, CREATED_BY, UPDATED_BY) VALUES (1, 'ADMIN', 'Quản trị', null, 'ACTV', null, null);
INSERT INTO ROLES (ID, CODE, NAME, DESCRIPTION, STATUS, CREATED_BY, UPDATED_BY) VALUES (2, 'MAKER', 'Người tạo yêu câu', null, 'ACTV', null, null);
INSERT INTO ROLES (ID, CODE, NAME, DESCRIPTION, STATUS, CREATED_BY, UPDATED_BY) VALUES (3, 'CHECKER', 'Người duyệt yêu cầu', null, 'ACTV', null, null);

INSERT INTO users (id, username, password, status, is_system_user,
                      created_at, updated_at, created_by, updated_by,
                      login_failure, full_name, is_ldap, phone_number, email, token_version)
VALUES (nextval('users_seq'),
        'superadmin',
        '{bcrypt}$2a$10$6gjfNWBmtbxUA/SydPi89Otl1eRdMkZXozhCuHfSI82agB7bNaVSe',
        'ACTV',
        0,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        NULL,
        1,
        0,
        'superadmin',
        '0',
        NULL,
        NULL,
        0);

INSERT INTO user_roles (user_id, role_id, created_at, created_by, status, updated_by, updated_at)
VALUES (currval('users_seq'), 1, CURRENT_TIMESTAMP, NULL, 'ACTV', NULL, CURRENT_TIMESTAMP);

INSERT INTO MODULES (ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_AT, UPDATED_AT, CREATED_BY, UPDATED_BY, NAME_EN)
VALUES(1, NULL, 'global', 'Quản lý các api global', NULL, 0, 'ACTV', 0, now(), now(), NULL, NULL, 'Manage global APIs');

INSERT INTO MODULES(ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_AT, UPDATED_AT, CREATED_BY, UPDATED_BY, NAME_EN)
VALUES(2, NULL, 'accessManagement', 'Quản lý truy cập', NULL, 1, 'ACTV', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, -1, NULL, 'Access Management');

INSERT INTO MODULES(ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_AT, UPDATED_AT, CREATED_BY, UPDATED_BY, NAME_EN)
VALUES(3, 2, 'roles', 'Cấu hình vai trò người dùng', NULL, 2, 'ACTV', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, -1, NULL, 'Role configuration');

INSERT INTO MODULES(ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_AT, UPDATED_AT, CREATED_BY, UPDATED_BY, NAME_EN)
VALUES(4, 2, 'permissions', 'Phân quyền vai trò người dùng', NULL, 3, 'ACTV', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, NULL, 'User role assignment');

INSERT INTO MODULES(ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_AT, UPDATED_AT, CREATED_BY, UPDATED_BY, NAME_EN)
VALUES(5, 2, 'users', 'Quản lý người dùng', NULL, 1, 'ACTV', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, -1, NULL, 'User management');

INSERT INTO MODULES (ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_BY, NAME_EN) VALUES
(6, NULL, 'staffManagement', 'Quản lý nhân sự', 'users', 2, 'ACTV', 1, 1, 'Staff Management');

INSERT INTO MODULES (ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_BY, NAME_EN) VALUES
(7, NULL, 'constructionManagement', 'Quản lý công trình', 'building-2', 3, 'ACTV', 1, 1, 'Construction Management');

INSERT INTO MODULES (ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_BY, NAME_EN) VALUES
(8, 7, 'workManagement',     'Danh sách công trình', 'building',       1, 'ACTV', 1, 1, 'Work Management'),
(9, 7, 'progressManagement', 'Quản lý tiến độ',      'calendar-clock', 2, 'ACTV', 1, 1, 'Progress Management');

INSERT INTO MODULES (ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_BY, NAME_EN) VALUES
(10, 7, 'resourceManagement', 'Quản lý nguồn lực',    'boxes',          3, 'ACTV', 1, 1, 'Resource Management');

INSERT INTO MODULES (ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_BY, NAME_EN) VALUES
(11, 10, 'materialManagement',  'Quản lý vật tư',      'package',        1, 'ACTV', 1, 1, 'Material Management'),
(12, 10, 'equipmentManagement', 'Quản lý thiết bị',    'hard-hat',       2, 'ACTV', 1, 1, 'Equipment Management');

INSERT INTO MODULES (ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_BY, NAME_EN) VALUES
(13, 7, 'costManagement',      'Quản lý chi phí',     'wallet',         4, 'ACTV', 1, 1, 'Cost Management');

INSERT INTO MODULES (ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_BY, NAME_EN)
VALUES (14, NULL, 'reportManagement', 'Báo cáo thống kê','chart-no-axes-combined', 4, 'ACTV', 1, 1, 'Report Management');

INSERT INTO MODULES (ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED, CREATED_BY, NAME_EN) VALUES
(15, 14, 'reportProgress',    'Báo cáo tiến độ',            'chart-gantt',   1, 'ACTV', 1, 1, 'Progress Report'),
(16, 14, 'reportCost',        'Báo cáo chi phí',            'chart-pie',     2, 'ACTV', 1, 1, 'Cost Report'),
(17, 14, 'reportEquipment',   'Báo cáo thiết bị',           'chart-bar',     3, 'ACTV', 1, 1, 'Equipment Report'),
(18, 14, 'reportLabor',       'Báo cáo nhân công, chấm công','chart-spline', 4, 'ACTV', 1, 1, 'Labor Report'),
(19, 14, 'reportQuality',     'Báo cáo chất lượng',         'badge-check',   5, 'ACTV', 1, 1, 'Quality Report');

-- ============================================================
-- ACTIONS
-- ============================================================
INSERT INTO ACTIONS (CODE, NAME, CREATED_AT) VALUES
('ALL', 'Tất cả',  CURRENT_TIMESTAMP),
('VIEW', 'Xem', CURRENT_TIMESTAMP),
('CREATE', 'Tạo mới',  CURRENT_TIMESTAMP),
('UPDATE', 'Cập nhật',  CURRENT_TIMESTAMP),
('DELETE', 'Xoá',  CURRENT_TIMESTAMP);

-- ============================================================
-- API_DEFINITIONS
-- ============================================================
-- Module 1: global (auth non-whitelisted)
INSERT INTO API_DEFINITIONS (ID, CODE, NAME, PATH, METHOD, CREATED_AT) VALUES
(1,  'AUTH_MODULE_LIST',   'Lay danh sach module cua user', '/v1/auth/module',          'GET',    CURRENT_TIMESTAMP),
(2,  'AUTH_LOGOUT',        'Dang xuat',                      '/v1/auth/logout',          'POST',   CURRENT_TIMESTAMP),
(3,  'AUTH_DEBUG_IP',      'Debug IP',                       '/v1/auth/debug-ip',        'GET',    CURRENT_TIMESTAMP),
-- Module 3: roles
(4,  'ROLE_LIST',          'Tim kiem vai tro',               '/v1/roles',                'GET',    CURRENT_TIMESTAMP),
(5,  'ROLE_DETAIL',        'Chi tiet vai tro',               '/v1/roles/{id}',           'GET',    CURRENT_TIMESTAMP),
(6,  'ROLE_CREATE',        'Tao vai tro',                    '/v1/roles',                'POST',   CURRENT_TIMESTAMP),
(7,  'ROLE_UPDATE',        'Cap nhat vai tro',               '/v1/roles/{id}',           'PUT',    CURRENT_TIMESTAMP),
(8,  'ROLE_FREEZE',        'Dong bang vai tro',              '/v1/roles/{id}/freeze',    'PUT',    CURRENT_TIMESTAMP),
(9,  'ROLE_RESTORE',       'Khoi phuc vai tro',              '/v1/roles/{id}/restore',   'PUT',    CURRENT_TIMESTAMP),
-- Module 4: permissions
(10, 'PERMISSION_DETAIL',  'Chi tiet phan quyen',            '/v1/permissions/{roleId}',        'GET',  CURRENT_TIMESTAMP),
(11, 'PERMISSION_MY_ACTIONS','Cac action cua module',        '/v1/permissions/{moduleCode}/my-actions', 'GET', CURRENT_TIMESTAMP),
(12, 'PERMISSION_UPDATE',  'Cap nhat phan quyen',            '/v1/permissions/{roleId}',        'PUT',  CURRENT_TIMESTAMP),
-- Module 5: users
(13, 'USER_LIST',          'Tim kiem nguoi dung',            '/v1/users',                'GET',    CURRENT_TIMESTAMP),
(14, 'USER_DETAIL',        'Chi tiet nguoi dung',            '/v1/users/{id}',           'GET',    CURRENT_TIMESTAMP),
(15, 'USER_CREATE',        'Tao nguoi dung',                 '/v1/users',                'POST',   CURRENT_TIMESTAMP),
(16, 'USER_UPDATE',        'Cap nhat nguoi dung',            '/v1/users/{id}',           'PUT',    CURRENT_TIMESTAMP),
(17, 'USER_RESET_PASSWORD','Dat lai mat khau',               '/v1/users/{id}/reset-password', 'PUT', CURRENT_TIMESTAMP),
(18, 'USER_FREEZE',        'Dong bang nguoi dung',           '/v1/users/{id}/freeze',    'PUT',    CURRENT_TIMESTAMP),
(19, 'USER_RESTORE',       'Khoi phuc nguoi dung',           '/v1/users/{id}/restore',   'PUT',    CURRENT_TIMESTAMP),
(20, 'USER_DELETE',        'Xoa nguoi dung',                 '/v1/users/{id}',           'DELETE', CURRENT_TIMESTAMP),
-- Module 6: staff
(21, 'STAFF_LIST',         'Tim kiem nhan su',               '/v1/staffs',               'GET',    CURRENT_TIMESTAMP),
(22, 'STAFF_DETAIL',       'Chi tiet nhan su',               '/v1/staffs/{id}',          'GET',    CURRENT_TIMESTAMP),
(23, 'STAFF_CREATE',       'Tao nhan su',                    '/v1/staffs',               'POST',   CURRENT_TIMESTAMP),
(24, 'STAFF_UPDATE',       'Cap nhat nhan su',               '/v1/staffs/{id}',          'PUT',    CURRENT_TIMESTAMP),
(25, 'STAFF_FREEZE',       'Dong bang nhan su',              '/v1/staffs/{id}/freeze',   'PUT',    CURRENT_TIMESTAMP),
(26, 'STAFF_RESTORE',      'Khoi phuc nhan su',              '/v1/staffs/{id}/restore',  'PUT',    CURRENT_TIMESTAMP),
(27, 'STAFF_ATTENDANCE_LIST','Cham cong cua nhan su',        '/v1/staffs/{id}/attendance','GET',   CURRENT_TIMESTAMP),
(28, 'STAFF_ATTENDANCE_CREATE','Tao cham cong',              '/v1/staffs/{id}/attendance','POST',  CURRENT_TIMESTAMP),
(29, 'ATTENDANCE_UPDATE',  'Cap nhat cham cong',             '/v1/attendance/{id}',      'PUT',    CURRENT_TIMESTAMP),
(30, 'ATTENDANCE_LIST',    'Tim kiem cham cong',             '/v1/attendance',           'GET',    CURRENT_TIMESTAMP),
(31, 'ATTENDANCE_DETAIL',  'Chi tiet cham cong',             '/v1/attendance/{id}',      'GET',    CURRENT_TIMESTAMP),
-- Module 8: constructions
(32, 'CONSTRUCTION_LIST',  'Tim kiem cong trinh',            '/v1/constructions',        'GET',    CURRENT_TIMESTAMP),
(33, 'CONSTRUCTION_DETAIL','Chi tiet cong trinh',            '/v1/constructions/{id}',   'GET',    CURRENT_TIMESTAMP),
(34, 'CONSTRUCTION_CREATE','Tao cong trinh',                 '/v1/constructions',        'POST',   CURRENT_TIMESTAMP),
(35, 'CONSTRUCTION_UPDATE','Cap nhat cong trinh',            '/v1/constructions/{id}',   'PUT',    CURRENT_TIMESTAMP),
(36, 'CONSTRUCTION_FREEZE','Dong bang cong trinh',           '/v1/constructions/{id}/freeze',  'PUT', CURRENT_TIMESTAMP),
(37, 'CONSTRUCTION_RESTORE','Khoi phuc cong trinh',          '/v1/constructions/{id}/restore', 'PUT', CURRENT_TIMESTAMP),
-- Module 9: progress
(38, 'PROGRESS_LIST',      'Tim kiem tien do',               '/v1/progresses',           'GET',    CURRENT_TIMESTAMP),
(39, 'PROGRESS_DETAIL',    'Chi tiet tien do',               '/v1/progresses/{id}',      'GET',    CURRENT_TIMESTAMP),
(40, 'PROGRESS_CREATE',    'Tao tien do',                    '/v1/progresses',           'POST',   CURRENT_TIMESTAMP),
(41, 'PROGRESS_UPDATE',    'Cap nhat tien do',               '/v1/progresses/{id}',      'PUT',    CURRENT_TIMESTAMP),
-- Module 11: materials
(42, 'MATERIAL_LIST',      'Tim kiem vat tu',                '/v1/materials',            'GET',    CURRENT_TIMESTAMP),
(43, 'MATERIAL_DETAIL',    'Chi tiet vat tu',                '/v1/materials/{id}',       'GET',    CURRENT_TIMESTAMP),
(44, 'MATERIAL_CREATE',    'Tao vat tu',                     '/v1/materials',            'POST',   CURRENT_TIMESTAMP),
(45, 'MATERIAL_UPDATE',    'Cap nhat vat tu',                '/v1/materials/{id}',       'PUT',    CURRENT_TIMESTAMP),
(46, 'MATERIAL_FREEZE',    'Dong bang vat tu',               '/v1/materials/{id}/freeze','PUT',    CURRENT_TIMESTAMP),
(47, 'MATERIAL_RESTORE',   'Khoi phuc vat tu',               '/v1/materials/{id}/restore','PUT',   CURRENT_TIMESTAMP),
-- Module 12: equipments
(48, 'EQUIPMENT_LIST',     'Tim kiem thiet bi',              '/v1/equipments',           'GET',    CURRENT_TIMESTAMP),
(49, 'EQUIPMENT_DETAIL',   'Chi tiet thiet bi',              '/v1/equipments/{id}',      'GET',    CURRENT_TIMESTAMP),
(50, 'EQUIPMENT_CREATE',   'Tao thiet bi',                   '/v1/equipments',           'POST',   CURRENT_TIMESTAMP),
(51, 'EQUIPMENT_UPDATE',   'Cap nhat thiet bi',              '/v1/equipments/{id}',      'PUT',    CURRENT_TIMESTAMP),
(52, 'EQUIPMENT_FREEZE',   'Dong bang thiet bi',             '/v1/equipments/{id}/freeze','PUT',   CURRENT_TIMESTAMP),
(53, 'EQUIPMENT_RESTORE',  'Khoi phuc thiet bi',             '/v1/equipments/{id}/restore','PUT',  CURRENT_TIMESTAMP),
-- Module 13: costs
(54, 'COST_LIST',          'Tim kiem chi phi',               '/v1/costs',                'GET',    CURRENT_TIMESTAMP),
(55, 'COST_DETAIL',        'Chi tiet chi phi',               '/v1/costs/{id}',           'GET',    CURRENT_TIMESTAMP),
(56, 'COST_CREATE',        'Tao chi phi',                    '/v1/costs',                'POST',   CURRENT_TIMESTAMP),
(57, 'COST_UPDATE',        'Cap nhat chi phi',               '/v1/costs/{id}',           'PUT',    CURRENT_TIMESTAMP),
-- Module 7: quality inspections (parent constructionManagement)
(58, 'QUALITY_LIST',       'Tim kiem kiem tra chat luong',   '/v1/quality-inspections',  'GET',    CURRENT_TIMESTAMP),
(59, 'QUALITY_DETAIL',     'Chi tiet kiem tra',              '/v1/quality-inspections/{id}','GET',  CURRENT_TIMESTAMP),
(60, 'QUALITY_CREATE',     'Tao kiem tra',                   '/v1/quality-inspections',  'POST',   CURRENT_TIMESTAMP),
(61, 'QUALITY_UPDATE',     'Cap nhat kiem tra',              '/v1/quality-inspections/{id}','PUT',  CURRENT_TIMESTAMP),
-- Modules 15-19: reports
(62, 'REPORT_PROGRESS',    'Bao cao tien do',                '/v1/reports/progress',     'GET',    CURRENT_TIMESTAMP),
(63, 'REPORT_COST',        'Bao cao chi phi',                '/v1/reports/cost',         'GET',    CURRENT_TIMESTAMP),
(64, 'REPORT_EQUIPMENT',   'Bao cao thiet bi',               '/v1/reports/equipment',    'GET',    CURRENT_TIMESTAMP),
(65, 'REPORT_LABOR',       'Bao cao nhan cong',              '/v1/reports/labor',        'GET',    CURRENT_TIMESTAMP),
(66, 'REPORT_QUALITY',     'Bao cao chat luong',             '/v1/reports/quality',      'GET',    CURRENT_TIMESTAMP),
-- Module 1: images (global media)
(67, 'IMAGE_LIST',         'Tim kiem hinh anh',              '/v1/images',               'GET',    CURRENT_TIMESTAMP),
(68, 'IMAGE_DETAIL',       'Chi tiet hinh anh',              '/v1/images/{id}',          'GET',    CURRENT_TIMESTAMP),
(69, 'IMAGE_UPLOAD',       'Upload hinh anh',                '/v1/images',               'POST',   CURRENT_TIMESTAMP),
(70, 'IMAGE_DELETE',       'Xoa hinh anh',                   '/v1/images/{id}',          'DELETE', CURRENT_TIMESTAMP),
(71, 'IMAGE_GROUP_LIST',   'Tim kiem nhom hinh anh',         '/v1/image-groups',         'GET',    CURRENT_TIMESTAMP),
(72, 'IMAGE_GROUP_DETAIL', 'Chi tiet nhom hinh anh',         '/v1/image-groups/{id}',    'GET',    CURRENT_TIMESTAMP),
(73, 'IMAGE_GROUP_CREATE', 'Tao nhom hinh anh',              '/v1/image-groups',         'POST',   CURRENT_TIMESTAMP),
(74, 'IMAGE_GROUP_UPDATE', 'Cap nhat nhom hinh anh',         '/v1/image-groups/{id}',    'PUT',    CURRENT_TIMESTAMP),
(75, 'IMAGE_GROUP_DELETE', 'Xoa nhom hinh anh',              '/v1/image-groups/{id}',    'DELETE', CURRENT_TIMESTAMP),
-- DELETE parent records
(76, 'STAFF_DELETE',       'Xoa nhan su',                    '/v1/staffs/{id}',          'DELETE', CURRENT_TIMESTAMP),
(77, 'CONSTRUCTION_DELETE','Xoa cong trinh',                 '/v1/constructions/{id}',   'DELETE', CURRENT_TIMESTAMP),
(78, 'MATERIAL_DELETE',    'Xoa vat tu',                     '/v1/materials/{id}',       'DELETE', CURRENT_TIMESTAMP),
(79, 'EQUIPMENT_DELETE',   'Xoa thiet bi',                   '/v1/equipments/{id}',      'DELETE', CURRENT_TIMESTAMP);

-- ============================================================
-- API_MODULE_MAPPING
-- ============================================================
INSERT INTO API_MODULE_MAPPING (API_ID, MODULE_ID, CREATED_AT) VALUES
(1, 1,  CURRENT_TIMESTAMP),
(2, 1,  CURRENT_TIMESTAMP),
(3, 1,  CURRENT_TIMESTAMP),
(4, 3,  CURRENT_TIMESTAMP),
(5, 3,  CURRENT_TIMESTAMP),
(6, 3,  CURRENT_TIMESTAMP),
(7, 3,  CURRENT_TIMESTAMP),
(8, 3,  CURRENT_TIMESTAMP),
(9, 3,  CURRENT_TIMESTAMP),
(10, 4, CURRENT_TIMESTAMP),
(11, 4, CURRENT_TIMESTAMP),
(12, 4, CURRENT_TIMESTAMP),
(13, 5, CURRENT_TIMESTAMP),
(14, 5, CURRENT_TIMESTAMP),
(15, 5, CURRENT_TIMESTAMP),
(16, 5, CURRENT_TIMESTAMP),
(17, 5, CURRENT_TIMESTAMP),
(18, 5, CURRENT_TIMESTAMP),
(19, 5, CURRENT_TIMESTAMP),
(20, 5, CURRENT_TIMESTAMP),
(21, 6, CURRENT_TIMESTAMP),
(22, 6, CURRENT_TIMESTAMP),
(23, 6, CURRENT_TIMESTAMP),
(24, 6, CURRENT_TIMESTAMP),
(25, 6, CURRENT_TIMESTAMP),
(26, 6, CURRENT_TIMESTAMP),
(27, 6, CURRENT_TIMESTAMP),
(28, 6, CURRENT_TIMESTAMP),
(29, 6, CURRENT_TIMESTAMP),
(30, 6, CURRENT_TIMESTAMP),
(31, 6, CURRENT_TIMESTAMP),
(32, 8, CURRENT_TIMESTAMP),
(33, 8, CURRENT_TIMESTAMP),
(34, 8, CURRENT_TIMESTAMP),
(35, 8, CURRENT_TIMESTAMP),
(36, 8, CURRENT_TIMESTAMP),
(37, 8, CURRENT_TIMESTAMP),
(38, 9, CURRENT_TIMESTAMP),
(39, 9, CURRENT_TIMESTAMP),
(40, 9, CURRENT_TIMESTAMP),
(41, 9, CURRENT_TIMESTAMP),
(42, 11, CURRENT_TIMESTAMP),
(43, 11, CURRENT_TIMESTAMP),
(44, 11, CURRENT_TIMESTAMP),
(45, 11, CURRENT_TIMESTAMP),
(46, 11, CURRENT_TIMESTAMP),
(47, 11, CURRENT_TIMESTAMP),
(48, 12, CURRENT_TIMESTAMP),
(49, 12, CURRENT_TIMESTAMP),
(50, 12, CURRENT_TIMESTAMP),
(51, 12, CURRENT_TIMESTAMP),
(52, 12, CURRENT_TIMESTAMP),
(53, 12, CURRENT_TIMESTAMP),
(54, 13, CURRENT_TIMESTAMP),
(55, 13, CURRENT_TIMESTAMP),
(56, 13, CURRENT_TIMESTAMP),
(57, 13, CURRENT_TIMESTAMP),
(58, 7,  CURRENT_TIMESTAMP),
(59, 7,  CURRENT_TIMESTAMP),
(60, 7,  CURRENT_TIMESTAMP),
(61, 7,  CURRENT_TIMESTAMP),
(62, 15, CURRENT_TIMESTAMP),
(63, 16, CURRENT_TIMESTAMP),
(64, 17, CURRENT_TIMESTAMP),
(65, 18, CURRENT_TIMESTAMP),
(66, 19, CURRENT_TIMESTAMP),
-- images (module 1 global)
(67, 1, CURRENT_TIMESTAMP),
(68, 1, CURRENT_TIMESTAMP),
(69, 1, CURRENT_TIMESTAMP),
(70, 1, CURRENT_TIMESTAMP),
(71, 1, CURRENT_TIMESTAMP),
(72, 1, CURRENT_TIMESTAMP),
(73, 1, CURRENT_TIMESTAMP),
(74, 1, CURRENT_TIMESTAMP),
(75, 1, CURRENT_TIMESTAMP),
-- delete parent
(76, 6,  CURRENT_TIMESTAMP),
(77, 8,  CURRENT_TIMESTAMP),
(78, 11, CURRENT_TIMESTAMP),
(79, 12, CURRENT_TIMESTAMP);

-- ============================================================
-- PERMISSIONS (action-based; RBAC match GET->VIEW, POST->CREATE,
-- PUT->UPDATE, DELETE->DELETE)
-- ============================================================
INSERT INTO PERMISSIONS (ID, MODULE_ID, ACTION_CODE, CREATED_AT) VALUES
-- Module 1: global (auth + images)
(nextval('PERMISSIONS_SEQ'),  1,  'ALL',   CURRENT_TIMESTAMP),
-- Module 3: roles
(nextval('PERMISSIONS_SEQ'),  3,  'ALL',   CURRENT_TIMESTAMP),
-- Module 4: permissions
(nextval('PERMISSIONS_SEQ'),  4,  'ALL',   CURRENT_TIMESTAMP),
-- Module 5: users
(nextval('PERMISSIONS_SEQ'),  5,  'ALL',   CURRENT_TIMESTAMP),
-- Module 6: staff
(nextval('PERMISSIONS_SEQ'),  6,  'ALL',   CURRENT_TIMESTAMP),
-- Module 7: quality inspections
(nextval('PERMISSIONS_SEQ'),  7,  'ALL',   CURRENT_TIMESTAMP),
-- Module 8: constructions
(nextval('PERMISSIONS_SEQ'),  8,  'ALL',   CURRENT_TIMESTAMP),
-- Module 9: progress
(nextval('PERMISSIONS_SEQ'),  9,  'ALL',   CURRENT_TIMESTAMP),
-- Module 11: materials
(nextval('PERMISSIONS_SEQ'), 11,  'ALL',   CURRENT_TIMESTAMP),
-- Module 12: equipments
(nextval('PERMISSIONS_SEQ'), 12,  'ALL',   CURRENT_TIMESTAMP),
-- Module 13: costs
(nextval('PERMISSIONS_SEQ'), 13,  'ALL',   CURRENT_TIMESTAMP),
-- Modules 15-19: reports (GET only)
(nextval('PERMISSIONS_SEQ'), 15,  'ALL',   CURRENT_TIMESTAMP);


INSERT INTO SYSTEM_PARAM(KEY, DESCRIPTION, CREATED_AT, CREATED_BY, UPDATED_BY, UPDATED_AT, STATUS, TYPE_, NAME, NAME_EN, NAME_LA, UNIT, TYPE_VALIDATE, MAX_LENGTH, VALUE)
VALUES('enable_system', NULL, now(), NULL, 55, now(), 'ACTV', 'SYSTEM', 'Bật/Tắt hệ thống', 'Enable System', NULL, NULL, NULL, NULL, 'ON');


insert into ERROR_DEFINITION(ERROR_CODE) values ('ATH_LOGIN_SUCCESS');
insert into ERROR_DEFINITION_MESSAGE(ERROR_CODE, LANGUAGE, ERROR_MESSAGE) values ('ATH_LOGIN_SUCCESS', 'vi_VN', 'Đăng nhập thành công');
insert into ERROR_DEFINITION_MESSAGE(ERROR_CODE, LANGUAGE, ERROR_MESSAGE) values ('ATH_LOGIN_SUCCESS', 'en_US', 'Login success');
