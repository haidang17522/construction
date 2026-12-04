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
