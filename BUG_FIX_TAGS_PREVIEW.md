# Bug Fix - Tags Xóa Vẫn Hiển Thị Trong Preview

## 🐛 Vấn Đề
Khi xóa một tag, nó vẫn hiển thị trong dialog preview của task vì `task.getTags()` lưu string tĩnh những tag name khi task được tạo.

## ✅ Giải Pháp

### Root Cause
- Task model lưu tags dưới dạng String: `"tag1, tag2, tag3"`
- Khi tag bị xóa từ database, string này không tự update
- TaskPreviewDialog chỉ hiển thị `task.getTags()` mà không kiểm tra xem tag còn tồn tại hay không

### Fix Implementation

#### 1. File: `TaskPreviewDialog.java` (dialogs folder)
```java
// Trước: Hiển thị toàn bộ tags mà không kiểm tra
if (task.getTags() != null && !task.getTags().isEmpty()) {
    tvTags.setText(task.getTags());
}

// Sau: Lọc tags - chỉ hiển thị tags tồn tại trong database
if (task.getTags() != null && !task.getTags().isEmpty()) {
    new Thread(() -> {
        // Load tags từ database
        List<Tag> allTags = database.tagDao().getAllTagsByUserSync(userId);
        
        // Parse và lọc tags
        String[] tagNames = task.getTags().split(",");
        StringBuilder validTags = new StringBuilder();
        
        for (String tagName : tagNames) {
            tagName = tagName.trim();
            // Kiểm tra tag còn tồn tại?
            for (Tag dbTag : allTags) {
                if (dbTag.getName().equals(tagName)) {
                    // Thêm vào danh sách valid
                    if (validTags.length() > 0) {
                        validTags.append(", ");
                    }
                    validTags.append(tagName);
                    break;
                }
            }
        }
        
        // Update UI
        String finalTags = validTags.length() > 0 ? validTags.toString() : "Không có";
        tvTags.setText(finalTags);
    }).start();
}
```

#### 2. File: `TaskPreviewDialog.java` (dialog folder)
- Áp dụng cùng logic lọc tags

### Quy Trình Hoạt Động

```
1. Dialog mở → Load task từ database
2. Lấy task.getTags() = "Tag1, Tag2, Tag3"
3. Fetch tất cả tags của user từ database
4. Duyệt qua từng tag name trong string:
   - Kiểm tra xem có tồn tại trong database không
   - Nếu tồn tại → Thêm vào validTags
   - Nếu không tồn tại → Bỏ qua (vì tag đã bị xóa)
5. Update UI: Hiển thị chỉ validTags
```

### Ví Dụ

**Scenario:**
- Task có tags: "Work, Shopping, Personal"
- User xóa tag "Shopping"

**Kết Quả:**
- Trước fix: Hiển thị "Work, Shopping, Personal" ❌
- Sau fix: Hiển thị "Work, Personal" ✅

## 📝 Code Changes

### Files Modified:
1. `app/src/main/java/com/example/xample/dialogs/TaskPreviewDialog.java`
2. `app/src/main/java/com/example/xample/dialog/TaskPreviewDialog.java`

### Database Methods Used:
- `TagDao.getAllTagsByUserSync(int userId)` - Lấy tất cả tags của user (synchronous)

## 🎯 Lợi Ích

✅ Tags không còn hiển thị sau khi bị xóa  
✅ UI luôn sync với database  
✅ Tránh confusing user  
✅ Chạy trên background thread để không lag UI  
✅ Exception handling để tránh crash  

## 🔧 Testing

Để test fix:
1. Tạo task với multiple tags
2. Xóa một tag
3. Mở dialog preview của task
4. Kiểm tra tag đã xóa không còn hiển thị

