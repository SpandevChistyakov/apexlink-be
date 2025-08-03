/*--------------------------------------------------------------------------------------------------------------------*/
/*  role_authority */

INSERT INTO v1.users (
phone,
login,
name,
email,
gender,
avatar,
pass,
last_active,
is_active,
birth_date,
created_at
)
VALUES (
'9034729432',
'spandev',
'Андрей',
'referatguru@yandex.ru',
'm',
'default_ava_f.png',
'$2a$10$g27Dc8PZn47Ycvg7zhS2..kmQCefbILBcvfV2/uLbhZXZuay4QcZG',
NOW(),
TRUE,
'1978-01-22',
NOW()
);

INSERT INTO v1.roles (role) VALUES ('ROLE_OWNER');
INSERT INTO v1.roles (role) VALUES ('ROLE_USER');
INSERT INTO v1.roles (role) VALUES ('ROLE_MODER');

INSERT INTO v1.user_role (user_id, role_id) VALUES (1, 1);
INSERT INTO v1.user_role (user_id, role_id) VALUES (1, 2);
INSERT INTO v1.user_role (user_id, role_id) VALUES (1, 3);

/*--------------------------------------------------------------------------------------------------------------------*/
