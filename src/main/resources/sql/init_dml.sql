INSERT INTO CM_ROLES (ID, CODE, NAME, DESCRIPTION, STATUS, CREATED_BY, UPDATED_BY) VALUES (1, 'ADMIN', 'Quản trị', null, 'ACTV', null, null);
INSERT INTO CM_ROLES (ID, CODE, NAME, DESCRIPTION, STATUS, CREATED_BY, UPDATED_BY) VALUES (2, 'MAKER', 'Người tạo yêu câu', null, 'ACTV', null, null);
INSERT INTO CM_ROLES (ID, CODE, NAME, DESCRIPTION, STATUS, CREATED_BY, UPDATED_BY) VALUES (3, 'CHECKER', 'Người duyệt yêu cầu', null, 'ACTV', null, null);

INSERT INTO cm_users (id, username, password, status, is_system_user,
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

INSERT INTO cm_user_roles (user_id, role_id, created_at, created_by, status, updated_by, updated_at)
VALUES (currval('users_seq'), 1, CURRENT_TIMESTAMP, NULL, 'ACTV', NULL, CURRENT_TIMESTAMP);


INSERT INTO CM_MODULES (ID, PARENT_ID, CODE, NAME, ICON, SORT_ORDER, STATUS, IS_SHOWED,CREATED_BY, NAME_EN)
VALUES (1, null, 'partnerAndApplication', 'Đối tác và ứng dụng', null, null, 'ACTV', 1, 1, 'Partner & Application');
