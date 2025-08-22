# Card api application
## Run
### Build docker image
```
./gradlew bootBuildImage
```
### Fill in .env
Using `.env.template` fill in `.env` file.
### Start app
```
docker compose up -d
```
### Add demo data (if needed)
```SQL
INSERT INTO user_info ("username", password_hash , "uuid") VALUES ('admin', '$2a$12$cUFo1H50ES8umwf4gbpShepjpir6NIbNuYmnOHddGwzP4psOeY5J6', '9297f021-466f-4c26-86e6-7a77fd159f3d');
INSERT INTO user_role ("name", "uuid") VALUES ('ADMIN', '300ee4a7-82be-494d-bda8-ab39185d0b30');
INSERT INTO user_role ("name", "uuid") VALUES ('USER', 'cfb0d3bc-465d-41c6-a10d-7844172e4e60');
INSERT INTO user_user_roles (user_id , user_role_id) VALUES ('9297f021-466f-4c26-86e6-7a77fd159f3d',  '300ee4a7-82be-494d-bda8-ab39185d0b30');
```