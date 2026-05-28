# CourseCatalog

RESTful API quan ly khoa hoc cho mini project Java Web Service.

## Cong nghe

- Java 17
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- Spring Validation
- MySQL

## Cau hinh MySQL

Mac dinh trong `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/coursecatalog?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=
```

Neu MySQL cua ban co mat khau, cap nhat lai `spring.datasource.password`.

## Chay ung dung

```bash
./mvnw spring-boot:run
```

Tren Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

API chay tai:

```text
http://localhost:8080/api/courses
```

## Endpoints

| Method | URL | Mo ta |
| --- | --- | --- |
| GET | `/api/courses?page=0&size=5&sort=price,desc` | Lay danh sach co phan trang, sap xep |
| GET | `/api/courses/{id}` | Lay chi tiet khoa hoc |
| POST | `/api/courses` | Tao khoa hoc |
| PUT | `/api/courses/{id}` | Cap nhat toan bo name, description, price |
| PATCH | `/api/courses/{id}` | Cap nhat mot phan |
| DELETE | `/api/courses/{id}` | Xoa khoa hoc va file anh neu co |
| POST | `/api/courses/{id}/image` | Upload anh dai dien bang form-data key `file` |
| DELETE | `/api/courses/{id}/image` | Xoa anh dai dien |

## Request mau

POST/PUT:

```json
{
  "name": "Lap trinh Spring Boot nang cao",
  "description": "Xay dung REST API, bao mat, upload file",
  "price": 299.0
}
```

PATCH:

```json
{
  "price": 249.0
}
```

Upload anh:

- Postman Body: `form-data`
- Key: `file`
- Type: `File`
- Chap nhan: JPG, PNG, toi da 5MB

## Postman

Import file `CourseCatalog.postman_collection.json` va cap nhat bien:

- `baseUrl`: `http://localhost:8080`
- `courseId`: id khoa hoc can test

## Test

```powershell
.\mvnw.cmd test
```
