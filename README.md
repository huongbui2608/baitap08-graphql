# BaiTap08 - Repo 2: GraphQL API + AJAX trên Thymeleaf

Thực hiện **Mục 5** của Bài tập 08 (WEBPR330479 - Lập trình Web):
- Xây dựng **GraphQL API** trên **Spring Boot 3** (`spring-boot-starter-graphql`) kèm **GraphiQL Playground**.
- Render giao diện bằng **AJAX (jQuery)** trên **Thymeleaf + Bootstrap 5** cho các chức năng:
  - Hiển thị tất cả `Product` có `price` từ thấp đến cao trên trang Home (`productsSortedByPriceAsc`).
  - Lấy tất cả `Product` của 01 `Category` hiển thị trên trang Home (`productsByCategory`).
  - CRUD, tìm kiếm có phân trang trên bảng `Category` (`searchCategories`, `createCategory`, `updateCategory`, `deleteCategory`).
  - CRUD, tìm kiếm, sắp xếp có phân trang trên bảng `Product` (`searchProducts`, `createProduct`, `updateProduct`, `deleteProduct`).

## Cách chạy dự án

### Cách 1: Chạy nhanh bằng H2 Database (không cần tạo DB trước)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

### Cách 2: Chạy bằng SQL Server
1. Tạo database `baitap08_graphql` trên SQL Server và cập nhật `username` / `password` trong `src/main/resources/application.properties`.
2. Chạy:
```bash
mvn spring-boot:run
```

## Các đường dẫn chính (Port `8083`)
- Trang chủ Home (Sản phẩm giá thấp → cao & lọc theo Category): http://localhost:8083/
- Quản lý Category (CRUD + Tìm kiếm + Phân trang): http://localhost:8083/admin/categories
- Quản lý Product (CRUD + Tìm kiếm + Phân trang): http://localhost:8083/admin/products
- GraphiQL Playground: http://localhost:8083/graphiql
- GraphQL Endpoint: `POST http://localhost:8083/graphql`
