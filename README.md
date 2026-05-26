PHẦN 1: 
1. Thiết kế các API Endpoints cho 3 điều ước
   Để tuân thủ chuẩn RESTful API, mỗi điều ước (hành động) nên được ánh xạ vào một phương thức HTTP (HTTP Method) phù hợp với bản chất của nó.

Điều ước 1 - Tạo ra tài sản mới (Ví dụ: Xin vàng bạc, nhà cửa):

Endpoint: POST /api/v1/wishes/wealth

Method: POST

Lý do: Người dùng yêu cầu Thần đèn tạo ra một thực thể/tài nguyên hoàn toàn mới. Đây là bản chất cốt lõi của phương thức POST.

Điều ước 2 - Cải tạo/Thay đổi trạng thái (Ví dụ: Hồi phục thể lực, biến rác thành vàng):

Endpoint: PUT /api/v1/wishes/transform

Method: PUT

Lý do: Yêu cầu này nhằm mục đích cập nhật hoặc thay thế toàn bộ trạng thái của một thực thể đã tồn tại.

Điều ước 3 - Xin một lời tiên tri/Phước lành ngẫu nhiên:

Endpoint: GET /api/v1/wishes/fortune

Method: GET

Lý do: Yêu cầu này chỉ đơn thuần là truy xuất/lấy thông tin từ hệ thống (Thần đèn) mà không làm thay đổi trạng thái gốc (ngoài việc bị trừ đi một lượt ước).

2. Lựa chọn HTTP Status Codes cho từng kịch bản
   Một "Thần đèn API" thông minh cần phải giao tiếp rõ ràng qua các mã trạng thái:

Khi điều ước thành công:

201 Created: Dùng cho Điều ước 1 (POST) báo hiệu tài sản đã được tạo thành công.

200 OK: Dùng cho Điều ước 2 (PUT) và Điều ước 3 (GET) báo hiệu hành động thay đổi/lấy thông tin đã hoàn tất trót lọt.

Khi đã hết lượt ước (Over Limit):

403 Forbidden: Mặc định Thần đèn chỉ cho 3 điều ước. Khi yêu cầu thứ 4 đến, hệ thống từ chối quyền truy cập tài nguyên này vĩnh viễn. (Bạn cũng có thể cân nhắc 429 Too Many Requests, nhưng trong ngữ cảnh "cấm đoán tuyệt đối" do cạn kiệt thì 403 phản ánh sát nghĩa nghiệp vụ hơn, đồng thời khớp với gợi ý của đề bài).

Khi điều ước bị từ chối do vi phạm quy tắc (Invalid Rule):

400 Bad Request: Dùng khi client gửi thiếu dữ liệu đầu vào (Ví dụ: gửi body thiếu trường itemName).

422 Unprocessable Entity: Dùng khi dữ liệu gửi lên đúng định dạng JSON, nhưng vi phạm logic nghiệp vụ (Ví dụ: Client gửi điều ước "Tôi muốn có thêm 100 điều ước nữa"). Hệ thống hiểu yêu cầu nhưng từ chối xử lý vì luật Thần đèn không cho phép.

3. Phương án lưu trữ và truy xuất lịch sử điều ước
   Lưu trữ (Storage): Theo bối cảnh bài toán không yêu cầu kết nối Database thực, phương án tối ưu và đơn giản nhất là sử dụng một biến tĩnh lưu trữ trên RAM (In-memory storage) của Spring Boot. Cụ thể, ta sẽ dùng một List<WishLog> wishHistory = new ArrayList<>(); (có thể kết hợp với các cấu trúc dữ liệu Thread-safe như CopyOnWriteArrayList nếu có nhiều luồng gọi đồng thời). Trong đó WishLog là đối tượng chứa thông tin: thời gian, nội dung ước, và trạng thái (Thành công/Thất bại).

Truy xuất (Retrieval): Thiết kế thêm một endpoint phụ chuyên dụng: GET /api/v1/wishes/history. Endpoint này chỉ đóng vai trò đọc dữ liệu trong bộ nhớ (danh sách wishHistory) và trả về mảng JSON cho client xem lại các thao tác đã thực hiện.