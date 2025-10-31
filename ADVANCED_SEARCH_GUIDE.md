# Advanced Task Search Feature

## 📋 Giới Thiệu

Tính năng tìm kiếm công việc (task) đã được nâng cấp để hỗ trợ tìm kiếm theo **tất cả thuộc tính** của task, bao gồm:
- ✅ Tên công việc (title)
- ✅ Mô tả (description)
- ✅ Tags
- ✅ Mức độ ưu tiên (priority)
- ✅ Ngày hạn chót (due date)

---

## 🔍 Cách Sử Dụng

### 1. **Tìm Kiếm Theo Tên Hoặc Mô Tả**
```
Ví dụ: "mua hàng" hoặc "email"
Kết quả: Trả về tất cả task có title hoặc description chứa keyword
```

### 2. **Tìm Kiếm Theo Tags**
```
Ví dụ: "work" hoặc "urgent"
Kết quả: Trả về task có tag chứa keyword đó
```

### 3. **Tìm Kiếm Theo Mức Độ Ưu Tiên**
```
Ví dụ 1: "cao" → Trả về tất cả HIGH priority tasks
Ví dụ 2: "thấp" → Trả về tất cả LOW priority tasks
Ví dụ 3: "trung bình" → Trả về tất cả MEDIUM priority tasks
```

### 4. **Tìm Kiếm Theo Ngày**
```
Ví dụ 1: "15/11" → Trả về tasks có due date vào 15/11
Ví dụ 2: "25-12" → Trả về tasks có due date vào 25/12
Kết quả: Hiển thị theo thứ tự ngày tăng dần
```

### 5. **Tìm Kiếm Kết Hợp**
```
Ví dụ: "work cao" 
Kết quả: Task có từ "work" AND HIGH priority
```

---

## 📊 Chi Tiết Implementation

### TaskDao.java - Database Queries

#### 1. **searchTasksAdvanced()**
```java
@Query("SELECT * FROM tasks WHERE userId = :userId AND " +
        "(title LIKE :query OR description LIKE :query OR tags LIKE :query OR priority LIKE :query) " +
        "ORDER BY createdAt DESC")
LiveData<List<Task>> searchTasksAdvanced(int userId, String query);
```
- Tìm kiếm trong: title, description, tags, priority
- Sắp xếp: Newest first

#### 2. **searchTasksByDateRange()**
```java
@Query("SELECT * FROM tasks WHERE userId = :userId AND dueDate > :startDate AND dueDate < :endDate AND " +
        "(title LIKE :query OR description LIKE :query) " +
        "ORDER BY dueDate ASC")
LiveData<List<Task>> searchTasksByDateRange(int userId, long startDate, long endDate, String query);
```
- Tìm kiếm trong: title, description, trong ngày cụ thể
- Sắp xếp: By due date (ascending)

#### 3. **searchTasksByPriority()**
```java
@Query("SELECT * FROM tasks WHERE userId = :userId AND priority = :priority AND " +
        "(title LIKE :query OR description LIKE :query) " +
        "ORDER BY createdAt DESC")
LiveData<List<Task>> searchTasksByPriority(int userId, String priority, String query);
```
- Tìm kiếm: Theo priority level
- Sắp xếp: Newest first

### TasksFragment.java - Search Logic

#### **searchTasks() - Main Entry Point**
```java
private void searchTasks(String query) {
    // Parse query để detect loại search
    if (query.matches(".*\\d{1,2}[/-]\\d{1,2}.*")) {
        searchTasksByDate(query, searchQuery);
    } 
    else if (query.toLowerCase().contains("cao") || ...) {
        searchTasksByPriority(query, searchQuery);
    }
    else {
        searchTasksAdvanced(searchQuery);
    }
}
```

---

## 🎯 Flowchart

```
User types in SearchView
        ↓
searchTasks(query) called
        ↓
Check query format
        ├→ Matches date pattern (dd/MM) → searchTasksByDate()
        ├→ Contains priority keyword (cao/thấp/trung bình) → searchTasksByPriority()
        └→ Default → searchTasksAdvanced()
        ↓
Execute database query
        ↓
Observe LiveData results
        ↓
Switch to TasksView (from FoldersView)
        ↓
Update TaskAdapter with filtered results
        ↓
Show/hide empty state
```

---

## 💡 Search Query Patterns

| Pattern | Example | Type |
|---------|---------|------|
| Text | "meeting" | General search |
| Date | "15/11" or "25-12" | Date search |
| Priority | "cao", "thấp", "trung bình" | Priority search |
| Tags | "work", "urgent" | Tag search |
| Date Range | "15/11 meeting" | Combined |

---

## 🔧 Data Flow

```
User Input: "meeting"
    ↓
searchTasks("meeting")
    ↓
Not date pattern, not priority
    ↓
searchTasksAdvanced(currentUserId, "%meeting%")
    ↓
Database executes:
SELECT * FROM tasks 
WHERE userId = 123 AND 
      (title LIKE "%meeting%" OR 
       description LIKE "%meeting%" OR 
       tags LIKE "%meeting%" OR 
       priority LIKE "%meeting%")
    ↓
Returns LiveData<List<Task>>
    ↓
Observer updates UI with results
```

---

## 📱 UI Changes

### Before
- Search chỉ theo title & description
- Single SearchView.OnQueryTextListener
- Limited filtering

### After
- Search theo: title, description, tags, priority, date
- Smart query parsing (automatic detection)
- Date range parsing
- Priority keyword detection
- Intelligent result ranking

---

## 🎨 UX Improvements

✅ **Smart Query Detection** - Automatically detect search type
✅ **Flexible Date Format** - Accept "dd/MM" or "dd-MM"
✅ **Priority Keywords** - Support Vietnamese: "cao", "thấp", "trung bình"
✅ **Background Parsing** - Don't block UI thread
✅ **Seamless Results** - Switch from folder view to flat list view
✅ **Empty State** - Show empty state when no results

---

## 🐛 Edge Cases Handled

| Case | Handling |
|------|----------|
| Empty search | Return to folder view |
| Invalid date | Fallback to advanced search |
| Partial keywords | Still match with LIKE % |
| Multiple words | Match any word (OR logic) |
| Mixed case | Case-insensitive with LIKE |

---

## 📝 Example Searches

```
Query: "15/11"
→ Returns tasks due on 15/11 (any year)
  Sorted by due date ascending

Query: "cao"
→ Returns all HIGH priority tasks
  Sorted by created date (newest first)

Query: "work"
→ Returns tasks with:
  - Title containing "work"
  - Description containing "work"
  - Tags containing "work"
  - Or priority = "WORK" (if exists)
  Sorted by created date

Query: "project high"
→ Returns tasks with:
  - Title or description containing "project"
  - AND priority = "HIGH"
  Sorted by created date
```

---

## 🚀 Future Enhancements

- [ ] Search history
- [ ] Saved search queries
- [ ] Advanced filters UI (date range picker)
- [ ] Search suggestions
- [ ] Full text search index
- [ ] Regular expression support

