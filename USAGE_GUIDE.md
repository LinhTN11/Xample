# Hướng Dùng Form Thêm Thư Mục & Tags

## 🎨 Thêm Thư Mục (Add Folder)

### Cách Gọi Dialog:
```java
AddFolderDialog dialog = AddFolderDialog.newInstance();
dialog.setOnFolderCreatedListener((name, icon, color) -> {
    // Xử lý: name = "Tên folder", icon = "📁", color = "#E3F2FD"
    onFolderCreated(name, icon, color);
});
dialog.show(getChildFragmentManager(), "AddFolderDialog");
```

### Giao Diện:
```
┌─────────────────────────────────────┐
│     Tạo Folder Mới                  │
├─────────────────────────────────────┤
│ ┌─────────────────────────────────┐ │
│ │ Tên folder                      │ │  ← TextInputLayout với bo góc 12dp
│ └─────────────────────────────────┘ │
│                                     │
│ ┌─────────────────────────────────┐ │
│ │ Biểu tượng         [📁]         │ │  ← Section 1: Icon
│ │                                 │ │
│ │  [📁] [📚] [💼] [🎯]            │ │
│ │  [📊] [⭐] [🔥] [💡]            │ │
│ │  [🏆] [📝] [🎨] [🚀]            │ │
│ └─────────────────────────────────┘ │
│                                     │
│ ┌─────────────────────────────────┐ │
│ │ Màu sắc            [████]       │ │  ← Section 2: Color
│ │                                 │ │
│ │  [■] [■] [■] [■]                │ │
│ │  [■] [■] [■] [■]                │ │
│ │  [■] [■] [■] [■]                │ │
│ └─────────────────────────────────┘ │
│                                     │
│ [Tạo]           [Hủy]               │
└─────────────────────────────────────┘
```

### Features:
- ✅ 12 emoji icons lựa chọn
- ✅ 12 pastel colors lựa chọn
- ✅ Preview icon & color được chọn
- ✅ Animation scale khi click
- ✅ Border highlight khi chọn màu
- ✅ Mượt mà và responsive

---

## 🏷️ Thêm Tag

### Cách Gọi Dialog:
```java
AddTagDialog dialog = AddTagDialog.newInstance();
dialog.setOnTagCreatedListener((name, color) -> {
    Tag tag = new Tag(userId, name, color);
    // Lưu vào database
    database.tagDao().insert(tag);
});
dialog.show(getChildFragmentManager(), "AddTagDialog");
```

### Giao Diện:
```
┌─────────────────────────────────────┐
│     Tạo Tag Mới                     │
├─────────────────────────────────────┤
│ ┌─────────────────────────────────┐ │
│ │ Tên tag                         │ │  ← TextInputLayout với bo góc 12dp
│ └─────────────────────────────────┘ │
│                                     │
│ ┌─────────────────────────────────┐ │
│ │ Màu sắc            [████]       │ │  ← Section: Color
│ │                                 │ │
│ │  [■] [■] [■] [■]                │ │
│ │  [■] [■] [■] [■]                │ │
│ │  [■] [■] [■] [■]                │ │
│ └─────────────────────────────────┘ │
│                                     │
│ [Tạo]           [Hủy]               │
└─────────────────────────────────────┘
```

### Features:
- ✅ 12 vibrant colors
- ✅ Preview color được chọn
- ✅ Animation khi lựa chọn
- ✅ Border highlight trên color

---

## 🎯 Animation & Effects

### Scale Animation (scale_up.xml):
```
Duration: 300ms
From: 1.0x 1.0
To:   1.15x 1.15
```

### Color Selection Effect:
```
1. Reset tất cả colors
2. Play scale_up animation
3. Add GradientDrawable border
4. Border stroke: 3dp, color: #2196F3 (folder) hoặc #1976D2 (tag)
4. Corner radius: 10dp
```

### Icon Selection Effect:
```
1. Reset tất cả icons
2. Play scale_up animation
3. Change background drawable
```

---

## 🎨 Color Palettes

### Folder Colors (Pastel):
```
#E3F2FD (Light Blue)     #F3E5F5 (Light Purple)
#E8F5E8 (Light Green)    #FFF3E0 (Light Orange)
#FCE4EC (Light Pink)     #E0F2F1 (Light Cyan)
#F9FBE7 (Light Yellow)   #FFF8E1 (Pale Yellow)
#E1F5FE (Alice Blue)     #F1F8E9 (Honeydew)
#FDE7F3 (Light Magenta)  #EFEBE9 (Light Brown)
```

### Tag Colors (Vibrant):
```
#2196F3 (Blue)           #4CAF50 (Green)
#FF9800 (Orange)         #F44336 (Red)
#9C27B0 (Purple)         #00BCD4 (Cyan)
#FFEB3B (Yellow)         #795548 (Brown)
#607D8B (Blue Gray)      #E91E63 (Pink)
#3F51B5 (Indigo)         #009688 (Teal)
```

---

## 📱 Responsive Design

- **Mobile**: Adaptive layout với FlexboxLayout
- **Tablet**: Scaled up hiển thị
- **Padding**: 24dp rộng rãi
- **Icons**: 60x60 fixed size
- **Colors**: 56x56 fixed size
- **Corner Radius**: 12dp bo góc nhất quán

---

## 🐛 Troubleshooting

### Nếu animation không chạy:
- Kiểm tra R.anim.scale_up & R.anim.scale_down tồn tại
- Verify context không null

### Nếu border không hiển thị:
- Kiểm tra GradientDrawable stroke width (3dp)
- Verify color hex string hợp lệ

### Nếu layout không bo góc:
- Check rounded_background.xml & rounded_color_selector.xml
- Verify app:boxCornerRadius attributes


