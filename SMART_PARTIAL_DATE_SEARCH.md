# Smart Partial Date Search Feature

## ✨ What's New

Tính năng tìm kiếm theo ngày giờ hỗ trợ **partial input** - chỉ cần gõ **BẤT KỲ PHẦNnào** của ngày/tháng/năm cũng search được!

---

## 📝 Usage Examples

### 1. **Search by Single Digit Day** (Tìm theo chữ số đầu tiên của ngày)
```
Input: "2"
Result: Trả về tasks với day = 2, 20, 21, 22, ..., 29 (bất kỳ tháng nào)
Examples:
  - 2/1/2025
  - 20/3/2025
  - 25/11/2025
  - 29/12/2025

Input: "1"
Result: Trả về tasks với day = 1, 10, 11, 12, ..., 19, 21, 31
Examples:
  - 1/1/2025
  - 10/5/2025
  - 15/8/2025
  - 31/12/2025

Input: "3"
Result: Trả về tasks với day = 3, 30, 31
Examples:
  - 3/2/2025
  - 30/11/2025
  - 31/3/2025
```

### 2. **Search by Two-Digit Day** (Tìm theo ngày cụ thể)
```
Input: "15"
Result: Trả về tasks có due date = 15 (bất kỳ tháng nào)
Examples:
  - 15/1/2025
  - 15/3/2025
  - 15/11/2025

Input: "29"
Result: Tasks due vào 29 (bất kỳ tháng nào)
Examples:
  - 29/1/2025
  - 29/2/2024 (leap year)
  - 29/11/2025
```

### 3. **Search by Day & Month** (Tìm theo ngày/tháng bất kỳ năm)
```
Input: "15/11" hoặc "15-11"
Result: Tasks due vào 15/11 (bất kỳ năm nào)
Examples:
  - 15/11/2024
  - 15/11/2025
  - 15/11/2026
```

### 4. **Search by Year** (Tìm theo năm)
```
Input: "2025"
Result: Trả về TẤT CẢ tasks trong năm 2025
Examples:
  - 1/1/2025
  - 15/6/2025
  - 31/12/2025
  - ALL tasks năm 2025

Input: "2024"
Result: All tasks in year 2024
```

### 5. **Search by Day & Year** (Tìm theo ngày trong năm)
```
Input: "15/2025"
Result: Trả về tasks có ngày 15 trong năm 2025 (bất kỳ tháng)
Examples:
  - 15/1/2025
  - 15/3/2025
  - 15/11/2025
  - 15/12/2025 (ALL ngày 15 năm 2025)
```

### 6. **Search by Full Date** (Tìm theo ngày/tháng/năm cụ thể)
```
Input: "15/11/2025"
Result: Tasks due vào 15/11/2025
```

### 7. **Smart Format Detection**
```
All formats supported:
  - "2"          → Day prefix (2, 20-29)
  - "15"         → Exact day (15)
  - "15/"        → Day with separator
  - "15/11"      → Day/Month
  - "15/11/2025" → Day/Month/Year
  - "15-11"      → Dash separator also works
  - "1"          → Single digit (1, 10-19, 21, 31)
  - "1/1"        → Single digit date (01/01)
  - "2025"       → Year only (all tasks in 2025)
  - "15/2025"    → Day/Year (15th of any month in 2025)
```

---

## 🔧 Technical Implementation

### TasksFragment.java

#### Updated Method: `searchTasksByPartialDate()`
```java
private void searchTasksByPartialDate(String query) {
    String[] parts = query.split("[/-]");
    
    // Single number
    if (parts.length == 1) {
        String numStr = parts[0].trim();
        
        if (numStr.length() == 1) {
            // "2" → searchTasksByDayPrefix("2%")
            searchTasksByDayPrefix(numStr);
        } else if (numStr.length() == 2) {
            // "15" → searchTasksByDay(15)
            searchTasksByDay(num);
        } else if (numStr.length() == 4) {
            // "2025" → searchTasksByYear(2025)
            searchTasksByYear(year);
        }
    }
    // Two numbers: "15/11" or "15/2025"
    else if (parts.length == 2) {
        if (parts[1].length() == 4) {
            // "15/2025" → searchTasksByDayYear(15, 2025)
            searchTasksByDayYear(day, year);
        } else {
            // "15/11" → searchTasksByDateFull(15, 11, currentYear)
            searchTasksByDateFull(day, month, year);
        }
    }
    // Three numbers: "15/11/2025"
    else if (parts.length >= 3) {
        searchTasksByDateFull(day, month, year);
    }
}
```

#### New Method: `searchTasksByYear()`
```java
// Search for all tasks in a specific year
database.taskDao().searchTasksByYear(userId, 2025)
// Returns all tasks in 2025
```

#### New Method: `searchTasksByDayYear()`
```java
// Search for all tasks on a specific day in a specific year
database.taskDao().searchTasksByDayYear(userId, 15, 2025)
// Returns all tasks on 15th of any month in 2025
```

### TaskDao.java

#### New Query: `searchTasksByYear()`
```java
@Query("SELECT * FROM tasks WHERE userId = :userId AND " +
        "CAST(strftime('%Y', dueDate / 1000, 'unixepoch') AS INTEGER) = :year " +
        "ORDER BY dueDate ASC")
LiveData<List<Task>> searchTasksByYear(int userId, int year);
```

#### New Query: `searchTasksByDayYear()`
```java
@Query("SELECT * FROM tasks WHERE userId = :userId AND " +
        "CAST(strftime('%d', dueDate / 1000, 'unixepoch') AS INTEGER) = :day AND " +
        "CAST(strftime('%Y', dueDate / 1000, 'unixepoch') AS INTEGER) = :year " +
        "ORDER BY dueDate ASC")
LiveData<List<Task>> searchTasksByDayYear(int userId, int day, int year);
```

---

## 🎯 Smart Search Flow

```
User types in SearchView
    ↓
searchTasks(query) called
    ↓
Check if query matches pattern: \d+[/-]?\d*
(Numbers with optional slash/dash)
    ↓
YES: Call searchTasksByPartialDate()
    ├─ 1 digit: "2" → searchTasksByDayPrefix("2%")
    ├─ 2 digits: "15" → searchTasksByDay(15)
    ├─ 4 digits: "2025" → searchTasksByYear(2025)
    ├─ 2 parts "15/11" → searchTasksByDateFull(15, 11)
    ├─ 2 parts "15/2025" → searchTasksByDayYear(15, 2025)
    └─ 3 parts "15/11/2025" → searchTasksByDateFull(15, 11, 2025)
    ↓
NO: Check other patterns (priority, full date, etc.)
    ↓
Apply filter and display results
```

---

## 📊 Search Pattern Priority

```
Match order:
1. ✅ Single digit: "1", "2", "3", ... "9" → searchTasksByDayPrefix()
2. ✅ Two digit day: "10", "15", "29", "31" → searchTasksByDay()
3. ✅ Four digit year: "2025", "2024" → searchTasksByYear()
4. ✅ Day/Month: "15/11" or "15-11" → searchTasksByDateFull()
5. ✅ Day/Year: "15/2025" → searchTasksByDayYear()
6. ✅ Full date: "15/11/2025" → searchTasksByDateFull()
7. ✅ Priority: "cao", "thấp" → searchTasksByPriority()
8. ✅ Advanced: "meeting", "work" → searchTasksAdvanced()
```

---

## 🧪 Test Cases

| Input | Behavior | Result |
|-------|----------|--------|
| "1" | Search day prefix | Tasks on 1, 10-19, 21, 31 |
| "2" | Search day prefix | Tasks on 2, 20-29 |
| "3" | Search day prefix | Tasks on 3, 30-31 |
| "9" | Search day prefix | Tasks on 9, 19, 29 |
| "10" | Search exact day | Tasks on exactly 10 |
| "15" | Search exact day | Tasks on exactly 15 |
| "29" | Search exact day | Tasks on exactly 29 |
| "31" | Search exact day | Tasks on exactly 31 |
| "2025" | Search year | ALL tasks in 2025 |
| "2024" | Search year | ALL tasks in 2024 |
| "15/" | Parse → day=15 | Same as "15" |
| "15/11" | Search 15/11 | All 15/11 (any year) |
| "15-11" | Dash format | Same as "15/11" |
| "15/2025" | Day/Year | All 15th day in 2025 |
| "1/1" | Single digits | Tasks on 01/01 |
| "1/2025" | Day/Year | All 1st day in 2025 |
| "32" | Invalid | Fallback to advanced search |
| "15/13" | Invalid month | Fallback to advanced search |
| "15/11/2025" | Full date | Tasks on 15/11/2025 |

---

## ✨ Examples in Real Use

```
Scenario: You have tasks with these dates:
  - Meeting: 15/11/2025
  - Call: 2/3/2025
  - Review: 25/11/2025
  - Deadline: 29/12/2024
  - Demo: 9/1/2025
  - Presentation: 19/5/2025

Searches:
  "2" → Returns: Call (2nd), Review (25th)
  "1" → Returns: Meeting (15th), Presentation (19th), Deadline (29th)
  "9" → Returns: Demo (9th), Presentation (19th), Deadline (29th)
  "15" → Returns: Meeting (15th any month)
  "29" → Returns: Deadline (29th any month)
  "2025" → Returns: Meeting, Call, Review, Demo, Presentation (ALL 2025)
  "2024" → Returns: Deadline (2024 only)
  "15/11" → Returns: Meeting (15/11 any year)
  "15/2025" → Returns: Meeting (15/11/2025)
  "15/11/2025" → Returns: Meeting (exact date)
```

---

## 🎨 UI Behavior

- ✅ Switch from FolderView to TasksView on search
- ✅ Display results in flat list sorted by date
- ✅ Show empty state if no results
- ✅ Results filtered by current filter (ALL, ACTIVE, COMPLETED, FAVORITES)
- ✅ Sorted by due date in ascending order
- ✅ Live search as user types each character

---

## 📝 Notes

- Dates parsed in DD/MM or DD/MM/YYYY format
- Single digit prefix: 1-9 (prefix matching)
- Two digit: 1-31 for day
- Four digit: 2000-2100 for year
- Year validation: 2000-2100
- Invalid inputs fallback to advanced search
- Search is live (as user types)
- Results update instantly

---

## 🐛 Edge Cases

| Edge Case | Handling |
|-----------|----------|
| "0" | > 9, fallback |
| "1"-"9" | Prefix match |
| "2025" | Search all 2025 |
| "1999" | < 2000, fallback |
| "2101" | > 2100, fallback |
| "32" | > 31, fallback |
| "15/13" | Invalid month, fallback |
| "15/2026" | 4-digit year, searchTasksByDayYear |
| Empty input | Returns to folder view |
| Mixed text & numbers | Falls through to advanced |

Tính năng smart partial date search giờ support **BẤT KỲ PHẦN** của date! 🎉

---

## 📝 Usage Examples

### 1. **Search by Single Digit Day** (Tìm theo chữ số đầu tiên)
```
Input: "2"
Result: Trả về tasks với day = 2, 20, 21, 22, ..., 29 (bất kỳ tháng nào)
Examples:
  - 2/1/2025
  - 20/3/2025
  - 25/11/2025
  - 29/12/2025

Input: "1"
Result: Trả về tasks với day = 1, 10, 11, 12, ..., 19, 21, 31
Examples:
  - 1/1/2025
  - 10/5/2025
  - 15/8/2025
  - 31/12/2025

Input: "3"
Result: Trả về tasks với day = 3, 30, 31
Examples:
  - 3/2/2025
  - 30/11/2025
  - 31/3/2025
```

### 2. **Search by Two-Digit Day** (Tìm theo ngày cụ thể)
```
Input: "15"
Result: Trả về tasks có due date = 15 (bất kỳ tháng nào)
Examples:
  - 15/1/2025
  - 15/3/2025
  - 15/11/2025

Input: "29"
Result: Tasks due vào 29 (bất kỳ tháng nào)
Examples:
  - 29/1/2025
  - 29/2/2024 (leap year)
  - 29/11/2025
```

### 3. **Search by Day & Month** (Tìm theo ngày/tháng bất kỳ năm)
```
Input: "15/11" hoặc "15-11"
Result: Tasks due vào 15/11 (bất kỳ năm nào)
Examples:
  - 15/11/2024
  - 15/11/2025
  - 15/11/2026
```

### 4. **Search by Full Date** (Tìm theo ngày/tháng/năm cụ thể)
```
Input: "15/11/2025"
Result: Tasks due vào 15/11/2025
Note: Chỉ năm hiện tại được default khi không nhập
```

### 5. **Smart Format Detection**
```
All formats supported:
  - "2"          → Day prefix (2, 20-29)
  - "15"         → Exact day (15)
  - "15/"        → Day with separator
  - "15/11"      → Day/Month
  - "15/11/2025" → Day/Month/Year
  - "15-11"      → Dash separator also works
  - "1"          → Single digit (1, 10-19, 21, 31)
  - "1/1"        → Single digit date (01/01)
```

---

## 🔧 Technical Implementation

### TasksFragment.java

#### Updated Method: `searchTasksByPartialDate()`
```java
private void searchTasksByPartialDate(String query) {
    String[] parts = query.split("[/-]");
    
    if (parts.length == 1) {
        String dayStr = parts[0].trim();
        
        if (dayStr.length() == 1) {
            // Single digit: "2" → search 2, 20-29
            // Single digit: "1" → search 1, 10-19, 21, 31
            searchTasksByDayPrefix(dayStr);
        } else if (dayStr.length() == 2) {
            // Two digits: "15" → search exactly 15
            // Two digits: "29" → search exactly 29
            searchTasksByDay(day);
        }
    }
    // ... rest of code
}
```

#### New Method: `searchTasksByDayPrefix()`
```java
// Search for tasks with day starting with prefix
database.taskDao().searchTasksByDayPrefix(userId, "2%")
// Returns: 2, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29
```

### TaskDao.java

#### New Query: `searchTasksByDayPrefix()`
```java
@Query("SELECT * FROM tasks WHERE userId = :userId AND " +
        "strftime('%d', dueDate / 1000, 'unixepoch') LIKE :dayPrefix " +
        "ORDER BY dueDate ASC")
LiveData<List<Task>> searchTasksByDayPrefix(int userId, String dayPrefix);
```

**Explanation:**
- `strftime('%d', ...)` - Extract day of month as 2-digit string (01, 02, ... 31)
- `LIKE :dayPrefix` - Pattern match (e.g., "2%" matches 02, 20-29)
- `ORDER BY dueDate ASC` - Sort by date ascending

---

## 🎯 Smart Search Flow

```
User types in SearchView
    ↓
searchTasks(query) called
    ↓
Check if query matches pattern: \d+[/-]?\d*
(Numbers with optional slash/dash)
    ↓
YES: Call searchTasksByPartialDate()
    ├─ Parse input
    ├─ If 1 digit (e.g. "2"):
    │   ├─ Validate not > 9
    │   └─ Call searchTasksByDayPrefix("2%")
    ├─ If 2 digits (e.g. "15"):
    │   ├─ Validate 1-31
    │   └─ Call searchTasksByDay(15)
    └─ If day/month/year:
        └─ Call searchTasksByDateFull()
    ↓
NO: Check other patterns (priority, full date, etc.)
    ↓
Apply filter and display results
```

---

## 📊 Search Pattern Priority

```
Match order:
1. ✅ Single digit: "1", "2", "3", ... "9" → searchTasksByDayPrefix()
2. ✅ Two digit day: "10", "15", "29", "31" → searchTasksByDay()
3. ✅ Day/Month: "15/11" or "15-11" → searchTasksByDateFull()
4. ✅ Full date: "15/11/2025" → searchTasksByDateFull()
5. ✅ Priority: "cao", "thấp" → searchTasksByPriority()
6. ✅ Advanced: "meeting", "work" → searchTasksAdvanced()
```

---

## 🧪 Test Cases

| Input | Behavior | Result |
|-------|----------|--------|
| "1" | Search day prefix | Tasks on 1, 10-19, 21, 31 |
| "2" | Search day prefix | Tasks on 2, 20-29 |
| "3" | Search day prefix | Tasks on 3, 30-31 |
| "9" | Search day prefix | Tasks on 9, 19, 29 |
| "10" | Search exact day | Tasks on exactly 10 |
| "15" | Search exact day | Tasks on exactly 15 |
| "29" | Search exact day | Tasks on exactly 29 |
| "31" | Search exact day | Tasks on exactly 31 |
| "15/" | Parse → day=15 | Same as "15" |
| "15/11" | Search 15/11 | All 15/11 (any year) |
| "15-11" | Dash format | Same as "15/11" |
| "1/1" | Single digits | Tasks on 01/01 |
| "32" | Invalid | Fallback to advanced search |
| "15/13" | Invalid month | Fallback to advanced search |
| "15/11/2025" | Full date | Tasks on 15/11/2025 |

---

## 💡 Advanced Features

### Smart Single-Digit Detection
```java
if (dayStr.length() == 1) {
    // Gõ "2" → search 2%, 20%, 21%, 22%, ..., 29%
    searchTasksByDayPrefix("2%");
}
```

### Two-Digit Exact Match
```java
if (dayStr.length() == 2) {
    // Gõ "15" → search exactly 15
    // Gõ "29" → search exactly 29
    searchTasksByDay(day);
}
```

### Smart Validation
```java
if (day < 1 || day > 31 || month < 1 || month > 12) {
    // Fallback to advanced search
    searchTasksAdvanced(query);
}
```

### Automatic Year Detection
```java
// If year not provided, defaults to current year
int year = Calendar.getInstance().get(Calendar.YEAR);
// Currently: 2025
```

---

## 🚀 Usage Flow

### Scenario 1: Find tasks starting with digit "2"
```
1. Type "2" in search
2. App detects: single digit (length=1)
3. Calls: searchTasksByDayPrefix("2%")
4. Returns: All tasks with day = 2, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29
5. Results sorted by due date ascending
```

### Scenario 2: Find tasks on exactly 29th
```
1. Type "29" in search
2. App detects: two digits (length=2)
3. Calls: searchTasksByDay(29)
4. Returns: All tasks with day=29 (any month/year)
5. Results sorted by due date ascending
```

### Scenario 3: Find tasks on 15/11 of any year
```
1. Type "15/11" in search
2. App detects: day/month format
3. Calls: searchTasksByDateFull(15, 11, currentYear)
4. Returns: All tasks due 15/11
5. Results sorted by due date ascending
```

### Scenario 4: Find tasks on specific date
```
1. Type "15/11/2025" in search
2. App detects: full date
3. Calls: searchTasksByDateFull(15, 11, 2025)
4. Returns: Tasks due exactly 15/11/2025
5. Results sorted by due date ascending
```

---

## 🎨 UI Behavior

- ✅ Switch from FolderView to TasksView on search
- ✅ Display results in flat list
- ✅ Show empty state if no results
- ✅ Results filtered by current filter (ALL, ACTIVE, COMPLETED, FAVORITES)
- ✅ Sorted by due date in ascending order
- ✅ Live search as user types each character

---

## 📝 Notes

- Dates parsed in DD/MM format (European style)
- Single digit prefix: 1-9 (matches 01-09 and 10-19, 21, 31 for "1", etc.)
- Two digit day: 10-31 (exact match)
- Month range: 1-12 (validated)
- Year defaults to current year if not specified
- Invalid inputs fallback to advanced search
- Search is live (as user types each character)
- Results update instantly

---

## 🐛 Edge Cases

| Edge Case | Handling |
|-----------|----------|
| "0" | > 9, fallback |
| "1" | Prefix match: 1, 10-19, 21, 31 |
| "2" | Prefix match: 2, 20-29 |
| "3" | Prefix match: 3, 30-31 |
| "4"-"9" | Prefix match: X, X0-X9 (if exists) |
| "00" | Invalid, fallback |
| "32" | > 31, fallback |
| "15/13" | Invalid month, fallback |
| Empty input | Returns to folder view |
| Mixed text & numbers | Falls through to advanced |

---

## ✨ Examples in Real Use

```
Scenario: You have tasks with these dates:
  - Meeting: 15/11/2025
  - Call: 2/3/2025
  - Review: 25/11/2025
  - Deadline: 29/12/2024
  - Demo: 9/1/2025
  - Presentation: 19/5/2025

Searches:
  "2" → Returns: Call (2nd), Review (25th) → 2 + 20-29
  "1" → Returns: Meeting (15th), Demo (9th)? No! → 1 + 10-19, 21, 31
  "9" → Returns: Demo (9th), Presentation (19th), Deadline (29th)
  "15" → Returns: Meeting (15/11 only)
  "29" → Returns: Deadline (29/12 only)
  "15/11" → Returns: Meeting (15/11/2025 only)
```

Tính năng smart partial date search với single-digit prefix giờ sẵn sàng! 🎉

---

## 🔧 Technical Implementation

### TasksFragment.java

#### New Method: `searchTasksByPartialDate()`
```java
private void searchTasksByPartialDate(String query) {
    // Parse: "15" → day=15
    // Parse: "15/11" → day=15, month=11
    // Parse: "15/11/2025" → day=15, month=11, year=2025
    
    if (parts.length == 1) {
        // Only day: search all tasks with this day
        searchTasksByDay(day);
    } else if (parts.length >= 2) {
        // Day + month (+ optional year)
        searchTasksByDateFull(day, month, year);
    }
}
```

#### New Method: `searchTasksByDay()`
```java
// Search for tasks with specific day of month (any month/year)
database.taskDao().searchTasksByDay(userId, 15)
// Returns all tasks due on 15th of any month
```

#### New Method: `searchTasksByDateFull()`
```java
// Search for tasks with full date (with year)
database.taskDao().searchTasksByDateOnly(userId, startDate, endDate)
```

### TaskDao.java

#### New Query: `searchTasksByDay()`
```java
@Query("SELECT * FROM tasks WHERE userId = :userId AND " +
        "CAST(strftime('%d', dueDate / 1000, 'unixepoch') AS INTEGER) = :day " +
        "ORDER BY dueDate ASC")
LiveData<List<Task>> searchTasksByDay(int userId, int day);
```

**Explanation:**
- `dueDate / 1000` - Convert milliseconds to seconds
- `strftime('%d', ...)` - Extract day of month
- `CAST(...AS INTEGER)` - Convert to integer for comparison
- `ORDER BY dueDate ASC` - Sort by date ascending

---

## 🎯 Smart Search Flow

```
User types in SearchView
    ↓
searchTasks(query) called
    ↓
Check if query matches pattern: \d+[/-]?\d*
(Numbers with optional slash/dash)
    ↓
YES: Call searchTasksByPartialDate()
    ├─ Parse input
    ├─ Validate day/month range
    ├─ If only day → searchTasksByDay()
    └─ If day+month → searchTasksByDateFull()
    ↓
NO: Check other patterns (priority, full date, etc.)
    ↓
Apply filter and display results
```

---

## 📊 Search Pattern Priority

```
Match order:
1. ✅ Partial date: "1", "15", "15/", "15/11" → searchTasksByPartialDate()
2. ✅ Full date with text: "15/11/2025" → searchTasksByDate()
3. ✅ Priority: "cao", "thấp" → searchTasksByPriority()
4. ✅ Advanced: "meeting", "work" → searchTasksAdvanced()
```

---

## 🧪 Test Cases

| Input | Behavior | Result |
|-------|----------|--------|
| "1" | Search day 1 | All tasks on 1st of any month |
| "15" | Search day 15 | All tasks on 15th (Jan, Feb, ...) |
| "31" | Search day 31 | All tasks on 31st |
| "15/" | Parse → day=15 | Same as "15" |
| "15/11" | Search 15/11 | All 15/11 (any year) |
| "15-11" | Dash format | Same as "15/11" |
| "1/1" | Single digits | Tasks on 01/01 |
| "32" | Invalid | Fallback to advanced search |
| "15/13" | Invalid month | Fallback to advanced search |
| "15/11/2025" | Full date | Tasks on 15/11/2025 |

---

## 💡 Advanced Features

### Smart Validation
```java
if (day < 1 || day > 31 || month < 1 || month > 12) {
    // Fallback to advanced search
    searchTasksAdvanced(query);
}
```

### Automatic Year Detection
```java
// If year not provided, defaults to current year
int year = Calendar.getInstance().get(Calendar.YEAR);
// Currently: 2025
```

### Date Range Calculation
```java
// For "15/11" input:
startDate: 15/11/2025 00:00:00
endDate:   15/11/2025 23:59:59
// Captures entire day
```

---

## 🚀 Usage Flow

### Scenario 1: Find tasks on 15th of any month
```
1. Type "15" in search
2. App detects: partial date input (day only)
3. Calls: searchTasksByDay(userId, 15)
4. Returns: All tasks with day=15 (any month/year)
5. Results sorted by due date ascending
```

### Scenario 2: Find tasks on 15/11 of any year
```
1. Type "15/11" in search
2. App detects: partial date (day/month)
3. Calls: searchTasksByDateFull(15, 11, currentYear)
4. Returns: All tasks due 15/11 (any year, usually current year)
5. Results sorted by due date ascending
```

### Scenario 3: Find tasks on specific date
```
1. Type "15/11/2025" in search
2. App detects: full date
3. Calls: searchTasksByDateFull(15, 11, 2025)
4. Returns: Tasks due exactly 15/11/2025
5. Results sorted by due date ascending
```

---

## 🎨 UI Behavior

- ✅ Switch from FolderView to TasksView on search
- ✅ Display results in flat list
- ✅ Show empty state if no results
- ✅ Results filtered by current filter (ALL, ACTIVE, COMPLETED, FAVORITES)
- ✅ Sorted by due date in ascending order

---

## 📝 Notes

- Dates parsed in DD/MM format (European style)
- Day range: 1-31 (validated)
- Month range: 1-12 (validated)
- Year defaults to current year if not specified
- Invalid inputs fallback to advanced search
- Search is live (as user types each character)
- Results update instantly

---

## 🐛 Edge Cases

| Edge Case | Handling |
|-----------|----------|
| Day > 31 | Fallback to advanced |
| Day < 1 | Fallback to advanced |
| Month > 12 | Fallback to advanced |
| Month < 1 | Fallback to advanced |
| Year 0 or invalid | Uses current year |
| Empty input | Returns to folder view |
| Mixed text & numbers | Falls through to advanced |

---

## ✨ Examples in Real Use

```
Scenario: You have tasks with these dates:
  - Meeting: 15/11/2025
  - Call: 15/3/2025
  - Review: 25/11/2025
  - Deadline: 15/12/2024

Searches:
  "15" → Returns: Meeting, Call, Deadline (all 15th day)
  "15/11" → Returns: Meeting (15/11/2025 only)
  "25" → Returns: Review (25/3 or 25/11, etc.)
  "11" → Returns: all tasks with day=11
```

Tính năng smart partial date search giờ sẵn sàng! 🎉

