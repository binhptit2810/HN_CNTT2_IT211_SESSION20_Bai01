# Báo cáo phân tích Access Token và Refresh Token

## 1. Sự khác biệt giữa Access Token và Refresh Token

Trong hệ thống xác thực sử dụng JWT, Access Token và Refresh Token có vai trò khác nhau nhưng phối hợp với nhau để đảm bảo tính bảo mật và trải nghiệm người dùng.

**Access Token** được sử dụng để xác thực các yêu cầu truy cập API. Mỗi khi người dùng gửi request đến các API nghiệp vụ, Access Token sẽ được đính kèm trong header Authorization. Loại token này có thời gian sống ngắn (ví dụ 15 phút) nhằm giảm thiểu thiệt hại nếu token bị đánh cắp.

**Refresh Token** được sử dụng để cấp lại Access Token mới khi Access Token hết hạn. Refresh Token không được dùng để truy cập trực tiếp các API nghiệp vụ mà chỉ phục vụ cho quá trình gia hạn phiên đăng nhập. Do đó Refresh Token thường có thời gian sống dài hơn (ví dụ 7 ngày).

Về phương án lưu trữ phía Client, Access Token nên được lưu trong bộ nhớ tạm (memory) hoặc cookie HttpOnly để hạn chế nguy cơ bị đánh cắp thông qua tấn công XSS. Đối với Refresh Token, nên ưu tiên lưu trong cookie HttpOnly kết hợp Secure và SameSite để tăng cường bảo mật vì đây là loại token có giá trị sử dụng lâu dài.

## 2. Rủi ro khi bị lộ Token và cơ chế phòng vệ

Nếu **Access Token bị lộ**, kẻ tấn công có thể sử dụng token đó để truy cập các API với quyền của người dùng cho đến khi token hết hạn. Tuy nhiên do Access Token có thời gian sống ngắn nên phạm vi ảnh hưởng được giới hạn.

Nếu **Refresh Token bị lộ**, mức độ nguy hiểm cao hơn vì kẻ tấn công có thể liên tục yêu cầu hệ thống cấp mới Access Token, từ đó duy trì quyền truy cập trong thời gian dài. Đây là lý do Refresh Token cần được bảo vệ nghiêm ngặt hơn.

Trong hệ thống này, tất cả token được lưu trong bảng Token của cơ sở dữ liệu cùng với hai cờ trạng thái là **revoked** và **expired**. Khi người dùng đăng xuất hoặc khi phát hiện rủi ro bảo mật, hệ thống không xóa token khỏi cơ sở dữ liệu mà cập nhật các cờ này thành giá trị `true`.

Mỗi lần xác thực Access Token hoặc Refresh Token, hệ thống không chỉ kiểm tra chữ ký và thời hạn của JWT mà còn kiểm tra trạng thái trong cơ sở dữ liệu. Nếu token đã bị đánh dấu `revoked = true` hoặc `expired = true`, token sẽ bị từ chối ngay cả khi JWT vẫn còn thời hạn sử dụng.

Cách thiết kế này giúp hệ thống chủ động vô hiệu hóa token bị lộ, hỗ trợ cơ chế đăng xuất an toàn, tăng khả năng kiểm soát phiên làm việc và phục vụ mục đích audit, theo dõi lịch sử đăng nhập của người dùng.
