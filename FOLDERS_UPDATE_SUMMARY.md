# Cập nhật chức năng Folders và Tasks theo yêu cầu

## ✅ **Đã hoàn thành:**

### 🏠 **Trang chủ (DashboardFragment):**
- ✅ **Chỉ hiển thị danh sách folders đơn giản** (như phần tags)
- ❌ **Xóa hiển thị tasks bên trong folders** ở trang chủ  
- ✅ **Sử dụng SimpleFolderAdapter** thay vì FolderAdapter phức tạp
- ✅ **Click folder** → navigate đến phần công việc với filter folder đó

### 💼 **Phần công việc (TasksFragment):**
- ✅ **Filter "ALL"** → hiển thị folders với tasks đơn giản (icon + tên folder, tasks bình thường bên dưới)
- ✅ **Các filter khác** → hiển thị danh sách tasks thông thường  
- ✅ **Không có khung bao quanh** - chỉ đơn giản icon + tên + tasks
- ✅ **Tasks sử dụng style cũ** - không có style thời khóa biểu phức tạp

## 📱 **Giao diện mới:**

### **Trang chủ:**
```
📁 Folders
┌─────────────────────────────┐
│ 📚 Học tập          5 tasks ›│
│ 💼 Công việc        3 tasks ›│  
│ 🎯 Cá nhân         2 tasks ›│
└─────────────────────────────┘

🏷️ Tags
[Quan trọng] [Khẩn cấp] [Học tập]
```

### **Phần công việc - Filter "ALL":**
```
📁 Folders & Tasks

📚 Học tập
┌─────────────────────────────┐
│ Task 1: Toán học            │
│ [Quan trọng] [Khẩn cấp]     │
└─────────────────────────────┘
┌─────────────────────────────┐  
│ Task 2: Vật lý              │
│ [Học tập]                   │
└─────────────────────────────┘

💼 Công việc  
┌─────────────────────────────┐
│ Task 3: Meeting             │
│ [Quan trọng]                │
└─────────────────────────────┘
```

### **Phần công việc - Filter "ACTIVE":**
```
Tasks List (danh sách thông thường)
┌─────────────────────────────┐
│ Task 1                      │
│ Task 2                      │
│ Task 3                      │
└─────────────────────────────┘
```

## 🔧 **Files đã tạo/sửa:**

### **Files mới:**
- ✅ `SimpleFolderAdapter.java` - Adapter đơn giản cho trang chủ
- ✅ `item_simple_folder.xml` - Layout đơn giản cho folder item (trang chủ)
- ✅ `FolderWithTasksAdapter.java` - Adapter đơn giản cho phần công việc  
- ✅ `item_folder_with_simple_tasks.xml` - Layout đơn giản folder + tasks

### **Files đã sửa:**
- ✅ `DashboardFragment.java` - Chuyển sang dùng SimpleFolderAdapter  
- ✅ `TasksFragment.java` - Thêm logic switching giữa folders và tasks view
- ✅ `fragment_tasks.xml` - Thêm section cho folders với tasks

### **Logic mới:**
- ✅ **Filter "ALL"** → `showFoldersView()` → hiển thị folders với tasks
- ✅ **Filter khác** → `showTasksView()` → hiển thị danh sách tasks
- ✅ **"FOLDER_X"** → hiển thị tasks của folder X cụ thể

## 🎯 **Kết quả:**

### **Trang chủ:**
- 📁 Folders hiển thị đơn giản như tags
- Click folder → đi đến phần công việc

### **Phần công việc:**  
- 🔄 **Dynamic switching** giữa folders view và tasks view
- 📋 **Folders với tasks đơn giản** - không có khung phức tạp
- 🎯 **Tasks sử dụng UI cũ** - quen thuộc và dễ dùng

**Hoàn thành đúng yêu cầu!** 🎉
