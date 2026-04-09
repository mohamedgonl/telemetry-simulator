# CODING GUIDELINES
## 1. Backend (API & Workers)
- Ngôn ngữ: Ưu tiên Go (cho hiệu năng) hoặc Python (FastAPI).
- Cấu trúc: RESTful API.
- Phải có Swagger/OpenAPI documentation.

## 2. Integration Tasks
- Code module NETCONF: Sử dụng thư viện để lấy thông tin thiết bị tự động.
- Code Config Generator: Biến Database (SQL) thành file cấu hình `.yaml` cho gNMIc.

## 3. Dashboard Integration
- Không tự vẽ biểu đồ phức tạp ở Frontend. 
- Sử dụng Grafana API để nhúng (Embed) hoặc tự động tạo Dashboard theo Router ID.