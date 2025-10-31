# Search by Folder Feature

## ✨ What's New

Chức năng tìm kiếm giờ hỗ trợ **tìm kiếm theo tên thư mục (folder)**. Khi bạn gõ tên thư mục, tất cả tasks trong những thư mục đó sẽ được hiển thị.

---

## 📝 Usage Examples

### 1. **Search Folder by Name**
```
Input: "work"
Result: Tìm tất cả folders có tên chứa "work"
         Hiển thị tất cả tasks trong những folders đó
Examples:
  - Nếu có folder "Work Project" → Hiển thị all tasks trong folder này
  - Nếu có folder "Rework" → Hiển thị all tasks trong folder này
  - Tasks từ tất cả matching folders được gộp lại

Input: "project"
Result: Tìm folders có "project"
         Hiển thị all tasks trong folders match
Examples:
  - "Personal Project" folder → all tasks
  - "Work Project" folder → all tasks
  - Kết hợp tasks từ cả 2 folders
```

### 2. **Smart Detection**
```
Hệ thống tự động detect:
1. First: Tìm matching folders theo tên
   - Nếu tìm được → Hiển thị tasks trong folders
   - Nếu không → Tiếp tục tìm kiếm theo criteria khác

2. Sau đó: Tìm theo task properties
   - Ngày (date)
   - Mức độ ưu tiên (priority)
   - Task title/description
   - Tags
```

---

## 🔧 Technical Implementation

### TasksFragment.java

#### Updated Method: `searchTasks()`
```java
private void searchTasks(String query) {
    // 1. First: Search folders by name
    List<Folder> matchingFolders = database.folderDao().searchFoldersByName(userId, "%query%");
    
    if (matchingFolders found && !empty) {
        // Show tasks in these folders
        showTasksInFolders(matchingFolders);
        return;
    }
    
    // 2. If no folders found: Search by other criteria
    searchTasksByQuery(query);
}
```

#### New Method: `searchTasksByQuery()`
```java
// Handle all other search types (date, priority, text, etc.)
private void searchTasksByQuery(String query, String searchQuery) {
    if (isPartialDate(query)) {
        searchTasksByPartialDate(query);
    } else if (isPriority(query)) {
        searchTasksByPriority(query);
    } else {
        searchTasksAdvanced(query);
    }
}
```

#### New Method: `showTasksInFolders()`
```java
private void showTasksInFolders(List<Folder> folders) {
    // Get all tasks in matching folders
    for (Folder folder : folders) {
        List<Task> tasks = database.taskDao().getTasksByFolderSync(userId, folder.getId());
        allTasks.addAll(tasks);
    }
    
    // Display in TasksView
    taskAdapter.setTasks(allTasks);
}
```

### FolderDao.java

#### New Query: `searchFoldersByName()`
```java
@Query("SELECT * FROM folders WHERE userId = :userId AND name LIKE :query ORDER BY name ASC")
List<Folder> searchFoldersByName(int userId, String query);
```

**Explanation:**
- `name LIKE :query` - Pattern match (e.g., "%work%" matches "work", "rework", "network")
- `ORDER BY name ASC` - Sort alphabetically

---

## 🎯 Search Priority

```
Search order:
1. ✅ Folder name match → Show tasks in these folders
2. ✅ If no folders: Check if partial date → searchTasksByPartialDate()
3. ✅ If no date: Check if priority → searchTasksByPriority()
4. ✅ If no priority: Advanced search → searchTasksAdvanced()
```

---

## 🧪 Test Cases

| Input | Behavior | Result |
|-------|----------|--------|
| "work" | Search folders | Show all tasks in "work" folders |
| "project" | Search folders | Show all tasks in "project" folders |
| "personal" | Search folders | Show all tasks in "personal" folders |
| "Work Project" | Full folder name | Show exact matching folder tasks |
| "wo" | Partial folder match | Show tasks in folders starting with "wo" |
| "15" | No folder found → Date search | Tasks on 15th of month |
| "cao" | No folder found → Priority search | HIGH priority tasks |
| "meeting" | No folder found → Text search | Tasks with "meeting" keyword |

---

## 📊 Search Flow Diagram

```
User types in SearchView
    ↓
searchTasks(query) called
    ↓
Search folders by name
    ├─ Found matching folders
    │  └─ Get all tasks in these folders
    │     └─ Display in TasksView
    │
    └─ No folders found
       ↓
       searchTasksByQuery(query)
           ├─ Is partial date? → searchTasksByPartialDate()
           ├─ Is priority? → searchTasksByPriority()
           └─ Default → searchTasksAdvanced()
```

---

## ✨ Examples in Real Use

```
Scenario: You have these folders:
  - "Work" folder (5 tasks)
  - "Personal" folder (3 tasks)
  - "Work Project" folder (8 tasks)
  - "Weekend" folder (2 tasks)

Search "work" → Shows:
  ✓ All 5 tasks from "Work" folder
  ✓ All 8 tasks from "Work Project" folder
  ✓ Total: 13 tasks from matching folders

Search "personal" → Shows:
  ✓ All 3 tasks from "Personal" folder
  ✓ Total: 3 tasks

Search "weekend" → Shows:
  ✓ All 2 tasks from "Weekend" folder
  ✓ Total: 2 tasks

Search "15" (no folder named "15") → Falls back to date search:
  ✓ Shows all tasks due on 15th of month

Search "cao" (no folder named "cao") → Falls back to priority search:
  ✓ Shows all HIGH priority tasks
```

---

## 🎨 UI Behavior

- ✅ Switch from FolderView to TasksView when folder found
- ✅ Display combined tasks from all matching folders
- ✅ Show empty state if no tasks in folders
- ✅ Results filtered by current filter (ALL, ACTIVE, COMPLETED, FAVORITES)
- ✅ Sorted by due date in ascending order
- ✅ Live search as user types each character

---

## 📝 Notes

- Folder search is case-insensitive (LIKE)
- Partial folder names supported (e.g., "wo" matches "Work")
- Multiple matching folders supported (combines all tasks)
- Fallback to other search types if no folders found
- Folder search priority: Checked first before date/priority/text
- Results include tasks from ALL matching folders

---

## 🐛 Edge Cases

| Edge Case | Handling |
|-----------|----------|
| No folders exist | Fallback to text search |
| Folder name empty | Fallback to text search |
| Multiple folders match | Combine all tasks from all |
| Folder has no tasks | Show empty state |
| Query matches both folder and task | Folder match takes priority |
| Case mismatch (WORK vs work) | Still matches (case-insensitive) |
| Special characters | Search as-is (if in folder name) |

---

## 🚀 Implementation Details

### Search Process
1. Parse query string
2. Search folders by name (using LIKE pattern)
3. If found: Load all tasks from these folders
4. If not found: Try other search criteria
5. Display results in TasksView with filter applied

### Performance
- Folder search is synchronous (list returned immediately)
- Task loading for folders done on background thread
- No blocking of UI thread
- Results update instantly

---

## 💡 Benefits

✅ Intuitive folder-based search  
✅ Find all tasks in specific project/category  
✅ Smart fallback to other search types  
✅ Combines results from multiple matching folders  
✅ Seamless integration with existing search  

Chức năng tìm kiếm theo folder giờ sẵn sàng! 🎉

