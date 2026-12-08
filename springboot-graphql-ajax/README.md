# springboot-graphql-ajax

Spring Boot 4.1.2 + Java 25 — GraphQL API + AJAX (jQuery) + Thymeleaf.

## Chức năng
1. **Trang Home (`/`):**
   - Hiển thị tất cả Product có `price` từ thấp đến cao (`productsOrderByPriceAsc`).
   - Chọn 01 Category để lấy và hiển thị tất cả Product của Category đó (`productsByCategory`).
2. **Quản lý Category (`/categories`):**
   - CRUD + Tìm kiếm + Phân trang qua GraphQL (`categoriesPage`, `createCategory`, `updateCategory`, `deleteCategory`).
3. **Quản lý Product (`/products`):**
   - CRUD + Tìm kiếm + Lọc theo Category + Sắp xếp + Phân trang qua GraphQL (`productsPage`, `createProduct`, `updateProduct`, `deleteProduct`).

## Import vào Spring Tools (STS)
1. **File → Import… → Maven → Existing Maven Projects** → Browse tới thư mục `springboot-graphql-ajax` → **Finish**.
2. Chuột phải project → **Maven → Update Project…** (`Alt + F5`).
3. Tạo database SQL Server: `CREATE DATABASE webst2_graphql;` rồi **Run As → Spring Boot App**.
   - Nếu muốn chạy nhanh không cần SQL Server: **Run Configurations → Spring Boot App → Profile:** `h2`.

## Đường dẫn
- Trang Home: http://localhost:8083/
- Quản lý Product: http://localhost:8083/products
- Quản lý Category: http://localhost:8083/categories
- GraphiQL Playground: http://localhost:8083/graphiql
- GraphQL Endpoint: `POST http://localhost:8083/graphql`
