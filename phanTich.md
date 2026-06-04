# Phân tích InsecureTokenService

## 1. Lỗ hổng HARDCODED_SECRET_KEY

Trong đoạn code ban đầu, Secret Key được khai báo trực tiếp trong mã nguồn:

```java
private static final String HARDCODED_SECRET_KEY =
        "ThisIsAVerySecretKeyButItsHardcodedAndTooShort";
```

Đây là một lỗ hổng bảo mật nghiêm trọng vì bất kỳ ai có quyền truy cập vào source code hoặc thực hiện reverse-engineering ứng dụng đều có thể lấy được khóa bí mật.

Khi Secret Key bị lộ, kẻ tấn công có thể tự tạo JWT hợp lệ với bất kỳ thông tin nào, ví dụ giả mạo tài khoản admin để truy cập trái phép vào hệ thống.

## 2. Lỗ hổng ACCESS_TOKEN_EXPIRATION_DAYS

Trong code ban đầu:

```java
private static final long ACCESS_TOKEN_EXPIRATION_DAYS = 30;
```

Access Token có thời gian sống lên tới 30 ngày.

Nếu token bị đánh cắp thông qua malware, XSS, rò rỉ log hoặc các hình thức tấn công khác thì kẻ tấn công có thể sử dụng token đó trong suốt 30 ngày mà không cần đăng nhập lại.

Đối với hệ thống giao dịch chứng khoán, khoảng thời gian này là quá dài và tiềm ẩn rủi ro rất lớn.

## 3. Hậu quả khi bị khai thác

* Giả mạo tài khoản người dùng hoặc quản trị viên.
* Truy cập trái phép vào dữ liệu giao dịch.
* Thực hiện các lệnh mua bán chứng khoán trái phép.
* Đánh cắp hoặc thay đổi thông tin người dùng.
* Gây thiệt hại tài chính và ảnh hưởng đến uy tín của hệ thống.

## 4. Giải pháp khắc phục

### Bảo vệ Secret Key

Không lưu Secret Key trong mã nguồn.

Thay vào đó sử dụng biến môi trường:

```java
String secret = System.getenv("JWT_SECRET_KEY");
```

Ngoài ra khóa bí mật phải có độ dài tối thiểu 32 byte khi sử dụng thuật toán HS256 để chống tấn công Brute-force.

### Rút ngắn thời gian sống của Access Token

Thay đổi:

```java
ACCESS_TOKEN_EXPIRATION_DAYS = 30
```

thành:

```java
ACCESS_TOKEN_EXPIRATION_MINUTES = 15
```

Việc giảm thời gian tồn tại của token giúp hạn chế đáng kể khả năng khai thác nếu token bị đánh cắp.

### Ghi log khi xác thực thất bại

Khi phát hiện token giả mạo hoặc token hết hạn, hệ thống cần ghi log để hỗ trợ giám sát và điều tra các hành vi bất thường.

## 5. Kết luận

Hai lỗ hổng chính của hệ thống là việc hardcode Secret Key và cấu hình thời gian sống Access Token quá dài. Các lỗ hổng này có thể dẫn đến việc giả mạo người dùng, chiếm quyền truy cập và thực hiện các giao dịch trái phép. Giải pháp là lưu Secret Key trong biến môi trường, sử dụng khóa đủ mạnh, giảm thời gian sống của Access Token xuống 15 phút và ghi log khi phát hiện token không hợp lệ.
