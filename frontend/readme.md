# Frontend — Giao diện hiển thị (Shoe Store)

## Tổng quan

Đây là module giao diện người dùng (frontend) của ứng dụng Cửa hàng Giày (Shoe Store) theo kiến trúc microservices. Nhiệm vụ chính của nó là cung cấp giao diện trực quan cho người dùng cuối và tương tác/giao tiếp với các dự án backend thông qua API Gateway.

## Tech Stack (Công nghệ sử dụng)

Hệ thống được phát triển dựa trên hệ sinh thái mạnh mẽ của React và Vite:

| Thành phần       | Công nghệ                                             |
|------------------|-------------------------------------------------------|
| UI Framework     | **React (v18.3.1)**                                   |
| Build Tool       | **Vite (v5.4.10)** (Tích hợp `@vitejs/plugin-react`)  |
| Package Manager  | **npm**                                               |
| Môi trường       | Node.js                                               |

## Bắt đầu nhanh

Cài đặt bằng cách thiết lập trên local (được khuyến nghị vì Dockerfile có thể cần được tu sửa tùy nhu cầu):

```bash
# 1. Đi đến thư mục dự án (từ thư mục gốc của repository)
cd frontend/

# 2. Cài đặt các gói phụ thuộc (dependencies)
npm install

# 3. Chạy giao diện phát triển (development server)
npm run dev
```

Project sẽ khởi động server tại cổng mặc định `http://localhost:3000`.

*Lưu ý cho Docker:*
```bash
# Từ thư mục gốc của dự án, bạn cũng có thể gọi
docker compose up frontend --build
```
*(Hiện tại `Dockerfile` mặc định có thể là trống, nó cần thiết lập build staging React tĩnh để phục vụ được qua NGINX nếu áp dụng cho production).*

## Cấu trúc dự án

```
frontend/
├── index.html           # File entry của Vite
├── package.json         # Khai báo version và thư viện
├── vite.config.js       # File cấu hình Vite để chạy ứng dụng
├── Dockerfile
├── nginx.conf           # Cấu hình NGINX dự phòng cho deploy
├── readme.md
└── src/                 # Toàn bộ mã nguồn Components, React Hook nằm ở đây
```

## Biến môi trường

| Biến           | Mô tả                      | Mặc định                 |
|----------------|----------------------------|--------------------------|
| `API_BASE_URL` | URL trỏ tới API Gateway    | `http://localhost:8080`  |

## Build Production (Triển khai bản thực tế)

Để biên dịch mã nguồn của React trở thành cái file HTML/CSS/JS thuần, sử dụng câu lệnh build của Vite:

```bash
npm run build
```

Sau khi built xong, để chạy preview bản thương mại trên cổng 3000 tại máy:

```bash
npm run preview
```

## Ghi chú Quan trọng

- **Giao tiếp API:** Tất cả các lệnh gọi API từ phía React đều **phải** được định tuyến đi qua **API Gateway** (`gateway` thường trực tại cổng `8080`), tuyệt đối không được gửi request trực tiếp từng service riêng lẻ (như inventory hay order) do rủi ro về bảo mật, CORS và thay đổi port.
- Khi làm việc dưới dạng server local, đôi khi bạn cần cấu hình tính năng `proxy` ở trong file `vite.config.js` để tránh lội ngoại vi CORS từ backend.