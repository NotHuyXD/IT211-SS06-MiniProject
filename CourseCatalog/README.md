# CourseCatalog - RESTful API quản lý khóa học

## Công nghệ

- Java 17+
- Spring Boot 3.x
- Spring Web
- Spring Data JPA
- MySQL
- Validation
- Upload file ảnh

## Cấu hình MySQL

Tạo database hoặc để Spring tự tạo database theo cấu hình:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/coursecatalog_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=123456
```

Sửa username/password trong `src/main/resources/application.properties` cho đúng máy của bạn.

## Chạy project

```bash
mvn spring-boot:run
```

Base URL:

```text
http://localhost:8080/api/courses
```

## Endpoint chính

| Method | Endpoint | Mô tả |
|---|---|---|
| GET | `/api/courses?page=0&size=5&sort=price,desc` | Lấy danh sách khóa học có phân trang, sắp xếp |
| GET | `/api/courses/{id}` | Lấy chi tiết khóa học |
| POST | `/api/courses` | Thêm khóa học mới |
| PUT | `/api/courses/{id}` | Cập nhật toàn bộ khóa học, giữ nguyên imageUrl |
| PATCH | `/api/courses/{id}` | Cập nhật một phần khóa học |
| DELETE | `/api/courses/{id}` | Xóa khóa học và xóa file ảnh nếu có |
| POST | `/api/courses/{id}/image` | Upload ảnh đại diện |
| DELETE | `/api/courses/{id}/image` | Xóa ảnh đại diện |

## Body mẫu POST/PUT

```json
{
  "name": "Lập trình Spring Boot nâng cao",
  "description": "Xây dựng REST API, bảo mật, upload file",
  "price": 299.0
}
```

## Body mẫu PATCH

```json
{
  "price": 249.0
}
```

hoặc:

```json
{
  "name": "React JS Mastery"
}
```

## Upload ảnh bằng Postman

- Method: `POST`
- URL: `http://localhost:8080/api/courses/{id}/image`
- Body: `form-data`
- Key: `file`
- Type: `File`
- Value: chọn file `.jpg`, `.jpeg`, `.png`, tối đa 5MB
