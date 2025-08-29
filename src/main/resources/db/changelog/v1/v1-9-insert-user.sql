/*--------------------------------------------------------------------------------------------------------------------*/
/* insert_user */

INSERT INTO v1.users (
phone,
login,
balance,
name,
email,
gender,
avatar_dir,
pass,
last_active,
is_active,
birth_date,
verified,
premium,
created_at
)
VALUES (
'9034729432',
'spandev',
0,
'Андрей',
'referatguru@yandex.ru',
'm',
'default',
'$2a$10$q3ANnw7R6YrcFqY42SC2QOx7SugaM4r6J/qQ5Xdw6iBoiaPzKV5qy',
NOW(),
TRUE,
'1978-01-22',
false,
NOW(),
NOW()
);

INSERT INTO v1.roles (role) VALUES
('ROLE_SUPER'),
('ROLE_ADMIN'),
('ROLE_MODER'),
('ROLE_VIP'),
('ROLE_SIMPLE');

INSERT INTO v1.user_role (user_id, role_id) VALUES (1, 1);

/*--------------------------------------------------------------------------------------------------------------------*/
