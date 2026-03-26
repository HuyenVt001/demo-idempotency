Bước 1: Đảm bảo Redis đang chạy
Trước khi chạy ứng dụng, server Redis của bạn phải đang hoạt động.
Nếu bạn dùng Docker, hãy mở Terminal và chạy lệnh (nếu chưa chạy):
Bash
docker start my-redis

Nếu chưa có container nào, hãy chạy lại lệnh cài đặt: docker run --name my-redis -p 6379:6379 -d redis.
Bước 2: Tạo project và chép code
Mở IDE của bạn (IntelliJ IDEA, Eclipse, hoặc VS Code).
Tạo một project Maven mới (hoặc sử dụng Spring Initializr với các dependency: Spring Web, Spring Data Redis).
Tạo đúng các thư mục như cấu trúc tôi đã gửi ở trên (controller, dto, model).
Copy toàn bộ code của các class và nội dung file pom.xml, application.properties dán vào đúng vị trí tương ứng.
Chờ IDE tải các thư viện Maven về máy (quá trình này mất khoảng 1-2 phút nếu là lần đầu).
Bước 3: Chạy ứng dụng Spring Boot
Mở file AdvancedIdempotencyApplication.java.
Bấm chuột phải chọn Run 'AdvancedIdempotencyApplication.main()' (trên IntelliJ/Eclipse) hoặc bấm nút Play (trên VS Code).
Quan sát tab Console. Nếu bạn thấy dòng chữ Started AdvancedIdempotencyApplication in ... seconds và không có lỗi đỏ nào, ứng dụng của bạn đã chạy thành công ở cổng 8080 và đã kết nối được với Redis.

Bước 4: Test API bằng Postman
Bây giờ là phần thú vị nhất: kiểm chứng logic Lũy đẳng (Idempotency) và Khóa đồng thời (Lock).
Chuẩn bị Request gốc:
Method: POST
URL: http://localhost:8080/api/v2/payments/pay
Headers:
Key: Idempotency-Key | Value: TEST-KEY-001
Body (chọn raw -> JSON):
JSON
{
    "userId": "user_999",
    "amount": 250000
}

Kịch bản 1: Gửi request bình thường
Bấm Send.
Màn hình Postman sẽ "xoay xoay" (Loading) mất đúng 3 giây (vì ta đã dùng Thread.sleep(3000) để giả lập gọi ngân hàng).
Kết quả trả về 200 OK kèm nội dung:
JSON
{
    "transactionId": "một-mã-uuid-ngẫu-nhiên",
    "message": "Thanh toán thành công 250000.0 cho user user_999"
}

Kịch bản 2: Khách hàng F5 hoặc bấm lại lần nữa (Lũy đẳng)
Giữ nguyên mọi thứ (đặc biệt là TEST-KEY-001), bấm Send một lần nữa.
Lần này kết quả trả về ngay lập tức (không mất 3 giây).
Kết quả trả về giống hệt lần 1 (Cùng một transactionId). Hệ thống biết đây là request cũ nên không xử lý lại.
Kịch bản 3: Spam Click / Race Condition (Khách hàng bấm đúp liên tục cực nhanh)
Để test kịch bản này, ta phải đổi mã Key để tạo một giao dịch mới hoàn toàn.
Ở tab Headers, đổi Value của Idempotency-Key thành: TEST-KEY-002.
Bấm Send. Request sẽ bắt đầu quay (Loading trong 3 giây).
Ngay lập tức, trong lúc nó đang quay, bạn bấm nút Cancel Request (hoặc mở sẵn 1 tab Postman y hệt) và bấm Send lần 2.
Lần Send thứ 2 này, bạn sẽ nhận được lỗi 409 Conflict ngay lập tức với thông báo:
JSON
{
    "error": "Giao dịch đang được xử lý. Vui lòng không gửi lại và chờ trong giây lát."
}

