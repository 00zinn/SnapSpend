# SnapSpend — Hẹn Giờ Chụp Nhấn Giữ (3s / 5s) & Menu Nhấn Giữ Ảnh Lịch Sử

Bản cập nhật này bổ sung thao tác **nhấn giữ nút chụp để chuyển hẹn giờ `3s → 5s → thường`** kèm hiệu ứng đếm ngược mượt mà kiểu Locket, đồng thời dọn sạch nút xóa góc ảnh ở màn hình Lịch sử và thay bằng **menu nhấn giữ ảnh tối giản** gồm 2 hành động: **Lưu ảnh vuông gốc về máy** và **Xóa**.

## Quyết định đã chốt

> [!IMPORTANT]
> Kế hoạch dưới đây áp dụng đúng 2 lựa chọn bạn vừa xác nhận, giữ nguyên phong cách tối giản tuyệt đối (không emoji, không chữ thừa).

- **Xuất ảnh về máy (Đã chốt)**: Lưu trực tiếp **ảnh vuông gốc sạch (`600x600px`) không in nhãn giá tiền** vào thư viện ảnh thiết bị (`Pictures/SnapSpend`) thông qua Android `MediaStore` (không cần xin quyền bộ nhớ ngoài trên Android 10+).
- **Tối giản thẻ ảnh Lịch sử (Đã chốt)**: **Ẩn nút xóa nhỏ ở góc trên phải thẻ ảnh** để bức ảnh chi tiêu hiển thị trọn vẹn, sạch sẽ tối đa; toàn bộ thao tác **Lưu ảnh về máy** và **Xóa** được mở bằng cách **nhấn giữ trực tiếp vào ảnh** (áp dụng đồng nhất cho cả chế độ Lướt dọc lẫn Lưới 3 cột).

---

## 1. Trải nghiệm người dùng & Tương tác chi tiết

### 1.1. Hẹn giờ chụp bằng nhấn giữ nút chụp (`3s → 5s → Thường`)

- **Chuyển chế độ hẹn giờ (Long-Press)**:
  - Nhấn giữ nút chụp tròn lớn (có phản hồi rung nhẹ `HapticFeedback`):
    1. *Lần nhấn giữ 1*: Chuyển sang hẹn giờ **3 giây** — hiện số **`3`** sắc nét ngay chính giữa lòng nút chụp bằng hiệu ứng thu phóng + trượt nhẹ (`AnimatedContent`).
    2. *Lần nhấn giữ 2*: Chuyển sang hẹn giờ **5 giây** — chuyển số trong nút chụp thành **`5`**.
    3. *Lần nhấn giữ 3*: Trở lại **chụp bình thường** — số biến mất, trả về vòng tròn chụp tinh gọn.
- **Luồng đếm ngược khi bấm chụp**:
  - Khi đang ở chế độ `3` hoặc `5` và người dùng **chạm nút chụp**:
    - Hiện số đếm ngược lớn (`3 → 2 → 1` hoặc `5 → 4 → 3 → 2 → 1`) ở chính giữa khung camera với hiệu ứng bật nhẹ từng giây (`spring`).
    - Vòng viền màu nhấn quanh nút chụp chạy mượt tiến trình đếm ngược theo thời gian thực (`drawArc`), kèm biểu tượng dừng nhỏ trong nút chụp — chạm lại nút chụp bất cứ lúc nào để **hủy đếm ngược** ngay lập tức.
    - Hết giây cuối cùng, máy ảnh tự động chụp và chuyển thẳng sang bước chọn mệnh giá (vẫn giữ nguyên độ sáng Flash cam trước nếu đang bật suốt quá trình đếm ngược).
    - Tự động hủy đếm ngược an toàn nếu người dùng rời màn hình, đổi camera hoặc mở thư viện.

### 1.2. Menu nhấn giữ ảnh trong Lịch sử (`Lưu ảnh về máy` & `Xóa`)

- **Khung ảnh Locket sạch tuyệt đối**: Loại bỏ nút thùng rác ở góc trên phải của thẻ ảnh trong chế độ Lướt dọc — khung ảnh chỉ còn ảnh vuông bo góc `32dp`, bộ đếm vị trí gọn nhẹ, nhãn giá tiền nổi và nhãn đánh giá (nếu có).
- **Thao tác nhấn giữ (Long-Press)**:
  - Nhấn giữ vào bất kỳ bức ảnh nào (ở cả chế độ **Lướt dọc** lẫn **Lưới 3 cột**) kèm phản hồi rung nhẹ và hiệu ứng co nhẹ `0.97f` trên ảnh sẽ mở một **hộp hành động nổi bo góc lớn (`28dp`) tối giản** gồm đúng 2 mục:
    1. **Lưu ảnh về máy** *(Save to device)* — sao chép file ảnh vuông gốc vào album `Pictures/SnapSpend` qua `MediaStore` trên luồng nền `Dispatchers.IO`, hiển thị thông báo nổi ngắn gọn **"Đã lưu ảnh về máy"** / **"Saved to Photos"**.
    2. **Xóa** *(Delete)* — nổi bật bằng sắc đỏ san hô `#EF4444`, mở hộp thoại xác nhận trước khi xóa vĩnh viễn để tránh bấm nhầm.

---

## 2. Kiến trúc & Luồng xử lý *(Tham khảo kỹ thuật)*

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                    CaptureScreen — Shutter Timer Flow                   │
│  combinedClickable(                                                     │
│    onLongClick → cycle ShutterTimerMode (OFF → 3s → 5s → OFF) + Haptic  │
│    onClick     → OFF: capturePhoto()                                    │
│                → 3s/5s: start countdown (tap again to cancel) → capture │
│  )                                                                      │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                 HistoryScreen — Long-Press Action Sheet                 │
│  VerticalPager Card & 3-Col Grid Tile                                   │
│    onLongClick → Haptic → Minimal Action Sheet                          │
│      ├─ [Lưu ảnh về máy] → ViewModel → ImageProcessor.saveToGallery()   │
│      │                     (MediaStore Pictures/SnapSpend, IO Thread)   │
│      └─ [Xóa]            → Delete Confirmation Dialog → Room + File del │
└─────────────────────────────────────────────────────────────────────────┘
```

### Chi tiết kỹ thuật bổ sung

- **`ShutterTimerMode` (`OFF`, `SEC_3`, `SEC_5`)**: Quản lý cục bộ trong `CaptureScreen`, kèm `countdownSecondsRemaining: Int?` và `countdownProgress: Animatable<Float>` cho vòng tiến trình mượt 60fps quanh nút chụp.
- **`ImageProcessor.saveExpensePhotoToGallery(context, imagePath): Boolean`**: Chạy trên `Dispatchers.IO`, chèn ảnh vuông JPEG sạch vào `MediaStore.Images.Media.EXTERNAL_CONTENT_URI` với `DISPLAY_NAME = "SnapSpend_<timestamp>.jpg"`, `MIME_TYPE = "image/jpeg"`, `RELATIVE_PATH = "Pictures/SnapSpend"` (API 29+) và xử lý ngoại lệ an toàn trên thiết bị đời cũ — không cần bổ sung bất kỳ quyền đọc/ghi bộ nhớ nào vào `AndroidManifest.xml`.
- **Song ngữ Việt / Anh (không emoji)**: Bổ sung đầy đủ nhãn cho menu nhấn giữ (`Lưu ảnh về máy` / `Save to device`, `Đã lưu ảnh về máy` / `Saved to Photos`, `Không thể lưu ảnh` / `Unable to save photo`).
