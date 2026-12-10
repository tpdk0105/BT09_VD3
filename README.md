# BT1_VD3 - Spring Boot 4 + Spring Security 7 + MapStruct + OTP Email + Cloudinary

Project thực hiện **Ví dụ 3** theo tài liệu hướng dẫn: hệ thống quản lý User & Product với xác thực đăng ký/quên mật khẩu bằng OTP qua Gmail, phân quyền `ROLE_USER`/`ROLE_ADMIN`, ánh xạ Entity ↔ DTO bằng MapStruct và upload ảnh sản phẩm lên Cloudinary.

## Công nghệ sử dụng

- Java 26
- Spring Boot `4.2.0` + Spring Security 7
- Spring Data JPA & Microsoft SQL Server (`webst3`)
- MapStruct `1.6.3` & Lombok
- Spring Mail (`smtp.gmail.com`)
- Cloudinary (`cloudinary-http5` `2.0.0`)
- Thymeleaf + `thymeleaf-extras-springsecurity6`

## Chức năng đã triển khai

- **Authentication & OTP (`AuthController`, `AuthServiceImpl`, `OtpServiceImpl`, `EmailServiceImpl`)**:
  - Đăng ký tài khoản (`/register`), gửi mã OTP 6 số qua Gmail, xác nhận OTP (`/verify-otp`), gửi lại OTP (`/resend-register-otp`).
  - Đăng nhập (`/login`), quản lý phiên đăng nhập Spring Security Session (tối đa 1 session), Đăng xuất (`/logout`).
  - Quên mật khẩu (`/forgot-password`) gửi OTP qua Gmail, xác nhận OTP và đặt lại mật khẩu (`/reset-password`).
- **Quản lý User (`UserController`, `UserServiceImpl`, `UserMapper`)** - Chỉ `ROLE_ADMIN` (`/users/**`):
  - CRUD User, tìm kiếm theo username/email/họ tên, phân trang, gán role `ROLE_USER`/`ROLE_ADMIN`, đếm tổng User và số Product của từng User.
- **Quản lý Product (`ProductController`, `ProductServiceImpl`, `ProductMapper`, `CloudinaryServiceImpl`)**:
  - CRUD Product, tìm kiếm, phân trang, đếm tổng Product và Product theo User.
  - Upload/cập nhật/xóa ảnh sản phẩm qua Cloudinary.

## Cấu hình `.env`

File [.env](.env) đã được cấu hình sẵn:
- **SQL Server:** database `webst3_vd3` (`sa`)
- **Server port:** `8082`
- **Gmail SMTP:** `coc367325@gmail.com` (App Password)
- **Cloudinary:** thay `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` bằng tài khoản Cloudinary thật của bạn nếu muốn test upload ảnh lên Cloudinary.

## Tài khoản mẫu khởi tạo sẵn

- **Admin:** `admin` / `123456` (`admin@hcmute.edu.vn`, `ROLE_ADMIN`)
- **User:** `user01` / `123456` (`user01@gmail.com`, `ROLE_USER`, `Trần Phong Đăng Khoa`)

## Hướng dẫn chạy

```powershell
.\mvnw.cmd spring-boot:run
```
Hoặc chạy class `Bt1Vd3Application` trong Spring Tool Suite (STS), sau đó truy cập `http://localhost:8082`.

## Chạy test tự động

```powershell
.\mvnw.cmd test
```
