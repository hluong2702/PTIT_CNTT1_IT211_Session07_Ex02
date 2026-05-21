# Phân Tích: Tại Sao Chỉ In Log Trong @Before Advice Không Thể Ngăn Chặn Phương Thức Gốc?

## 1. Cơ Chế Hoạt Động Của @Before Advice

Trong Spring AOP, `@Before` là một loại **Advice** chạy **trước** khi phương thức gốc (target method) được thực thi.

Luồng hoạt động mặc định:

```
[Caller] --> [@Before Advice chạy] --> [Phương thức gốc chạy] --> [Kết quả trả về]
```

Điểm mấu chốt: Sau khi `@Before` Advice hoàn thành, **Spring AOP sẽ tự động tiếp tục** gọi phương thức gốc — **bất kể bên trong Advice có làm gì đi nữa** (trừ khi có ngoại lệ được ném ra).

---

## 2. Tại Sao `System.out.println` Không Thể Ngăn Chặn?

`System.out.println(...)` chỉ là một lệnh **in chuỗi ký tự ra console**. Nó:

- **Không làm thay đổi luồng điều khiển (control flow)** của chương trình.
- **Không ném ra ngoại lệ**, không trả về giá trị đặc biệt.
- **Không có cơ chế nào** để "báo" cho Spring AOP biết rằng cần phải dừng lại.

Sau khi dòng `System.out.println(...)` chạy xong, method `verifyUser()` kết thúc bình thường (không có exception). Spring AOP nhận thấy Advice đã hoàn thành → tiến hành gọi `addProduct(...)` như thường lệ.

### Minh Họa Luồng Lỗi (Hiện Trạng):

```
[Gọi addProduct()] 
    --> [verifyUser() chạy]
        --> In ra: "!! TRUY CẬP BỊ TỪ CHỐI !!"  ← chỉ là text, không có hiệu lực
        --> verifyUser() kết thúc bình thường (return void)
    --> Spring AOP tiếp tục...
    --> [addProduct() vẫn chạy bình thường] ← BUG! Sản phẩm vẫn được thêm vào!
```

---

## 3. Cơ Chế Đúng: Ném Ngoại Lệ Để Ngắt Luồng

Cách duy nhất để `@Before` Advice **thực sự ngăn chặn** phương thức gốc là **ném ra một Exception**.

Khi một Exception được ném ra bên trong Advice:
- Spring AOP **lập tức dừng** việc gọi phương thức gốc.
- Exception được **lan truyền (propagate)** ngược lên cho phía gọi (caller) xử lý.
- Phương thức gốc **không bao giờ được thực thi**.

### Minh Họa Luồng Đúng (Sau Khi Sửa):

```
[Gọi addProduct()]
    --> [verifyUser() chạy]
        --> currentUserRole != "ADMIN" → ném AccessDeniedException ← CHẶN NGAY TẠI ĐÂY
    --> Spring AOP nhận exception, KHÔNG gọi addProduct()
    --> Exception truyền về caller
    --> [addProduct() KHÔNG BAO GIỜ chạy] ← ĐÚNG! Truy cập bị từ chối thực sự.
```

---

## 4. Kết Luận

| Cách Xử Lý             | Ngăn Được Phương Thức Gốc? | Lý Do                                      |
|------------------------|-------------------------|--------------------------------------------|
| `System.out.println()` |  KHÔNG                 | Không ảnh hưởng đến control flow           |
| `return;` (void)       |  KHÔNG                 | Advice kết thúc bình thường, AOP vẫn tiếp tục |
| `throw new Exception()`|  CÓ                    | Ngắt luồng ngay lập tức, AOP dừng lại     |

**Nguyên tắc vàng:** Trong `@Before` Advice, nếu muốn **chặn tuyệt đối** việc thực thi phương thức gốc, bắt buộc phải **ném ra một RuntimeException** (hoặc Exception phù hợp).