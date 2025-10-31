# Pomodoro Timer Feature

## ✨ What's New

Tính năng **Pomodoro Timer** giúp bạn quản lý thời gian công việc với chu kỳ:
- **Work Time**: 25 phút
- **Break Time**: 5 phút

Có thể thu nhỏ thành widget để tiếp tục thao tác bình thường với app!

---

## 📝 Usage

### 1. **Mở Pomodoro Dialog**
```
- Tìm nút Pomodoro trong dashboard hoặc navigation
- Click để mở Pomodoro timer full screen
```

### 2. **Điều khiển Timer**
```
- "Start" → Bắt đầu đếm ngược
- "Pause" → Tạm dừng timer
- "Resume" → Tiếp tục timer
- "Reset" → Reset lại thành 25:00
```

### 3. **Thu Nhỏ Thành Widget**
```
- Click nút "X" (Minimize)
- Timer sẽ hiển thị dưới dạng widget nhỏ (120x120 dp)
- Vẫn có thể tiếp tục sử dụng app bình thường
- Widget sẽ tiếp tục đếm ngược ở background
```

### 4. **Điều khiển Widget**
```
- Play/Pause button (▶/⏸) → Kiểm soát timer
- Edit button (✏) → Mở lại full Pomodoro dialog
- Timer tiếp tục chạy khi widget ở background
```

---

## 🎯 Features

✅ **Full Pomodoro Dialog**
- Hiển thị thời gian còn lại (HH:MM)
- Progress bar theo thời gian
- Status: "Work Time" (đỏ) / "Break Time" (xanh)
- Nút Start/Pause, Reset, Minimize

✅ **Minimized Widget**
- Compact view (120x120 dp)
- Hiển thị thời gian
- Play/Pause control
- Expand button
- Progress bar

✅ **Background Execution**
- Timer tiếp tục chạy khi minimize
- Không cần giữ dialog mở
- Widget cập nhật real-time

✅ **Smart Transitions**
- Tự động chuyển Work ↔ Break
- Tự động cập nhật màu sắc
- Smooth animation

---

## 🔧 Technical Implementation

### PomodoroFragment.java
```java
// Full Pomodoro Dialog
- WORK_TIME = 25 minutes
- BREAK_TIME = 5 minutes
- Timer with Handler
- Auto-transition between work/break
- Color-coded status (red/green)
```

### PomodoroMinimizedWidget.java
```java
// Minimized widget fragment
- Compact timer display
- Play/Pause control
- Expand functionality
- Independent timer continuation
```

### Layouts
```
- fragment_pomodoro.xml → Full dialog layout
- widget_pomodoro_minimized.xml → Compact widget layout
```

---

## 📊 Timer Cycle

```
Start
  ↓
Work Time (25 min)
  ├─ Can play/pause anytime
  ├─ Can minimize to widget
  └─ Can reset to 25:00
  ↓
Timer Complete (Sound/Notification)
  ↓
Break Time (5 min)
  ├─ Can play/pause anytime
  ├─ Can minimize to widget
  └─ Can reset to 5:00
  ↓
Timer Complete
  ↓
Back to Work Time (25 min)
```

---

## 🎨 UI Features

### Full Dialog
- Large time display (64sp text)
- Progress bar with color coding
- Status label (Work/Break)
- 2 action buttons (Start/Pause, Reset)
- Minimize button

### Widget
- Compact card design (120x120)
- Smaller time display (24sp text)
- Mini progress bar
- 2 control buttons (Play/Pause, Expand)
- Elevation & border for prominence

---

## 💡 Use Cases

### Scenario 1: Start Timer and Keep Working
```
1. Open Pomodoro dialog
2. Click "Start"
3. Timer counts down 25 min
4. Continue working in app normally
5. Keep dialog visible on screen
```

### Scenario 2: Minimize and Switch Apps
```
1. Open Pomodoro dialog
2. Click "Start"
3. Click "Minimize" button
4. Widget appears on screen
5. Switch to other tasks/app windows
6. Widget continues running
7. Click widget to expand full dialog
```

### Scenario 3: Pause and Resume
```
1. Start timer
2. Click "Pause" to stop
3. Do something else
4. Click "Resume" to continue
5. Timer picks up from pause point
```

### Scenario 4: Take Break
```
1. Work timer completes (25 min)
2. Break timer starts automatically (5 min)
3. Take a break
4. Break timer completes
5. Back to work timer (25 min)
```

---

## 🧪 Test Scenarios

| Action | Expected | Status |
|--------|----------|--------|
| Click Start | Timer counts down | ✅ |
| Click Pause | Timer stops | ✅ |
| Click Resume | Timer continues | ✅ |
| Click Reset | Reset to 25:00 | ✅ |
| Click Minimize | Widget appears | ✅ |
| Widget Play | Continues counting | ✅ |
| Widget Expand | Full dialog opens | ✅ |
| Work → Break | Auto-transition | ✅ |
| Break → Work | Auto-transition | ✅ |

---

## 📱 Integration

### Add to MainActivity
```java
// Add Pomodoro button to navigation/toolbar
button.setOnClickListener(v -> {
    PomodoroFragment pomodoro = PomodoroFragment.newInstance();
    pomodoro.setOnPomodoroMinimizeListener((time, running, workTime) -> {
        // Show minimized widget
        showMinimizedPomodoroWidget(time, running, workTime);
    });
    pomodoro.show(getSupportFragmentManager(), "pomodoro");
});
```

### Show Minimized Widget
```java
private void showMinimizedPomodoroWidget(int time, boolean running, boolean workTime) {
    PomodoroMinimizedWidget widget = PomodoroMinimizedWidget.newInstance(time, running, workTime);
    
    // Add to container (bottom-right corner or floating)
    getSupportFragmentManager().beginTransaction()
        .add(R.id.containerWidget, widget)
        .commit();
}
```

---

## 🎯 Next Steps

- [ ] Add notification when timer completes
- [ ] Add sound for timer alerts
- [ ] Persist timer state (save progress)
- [ ] Add custom work/break durations
- [ ] Add statistics (total sessions completed)
- [ ] Add widget dragging capability
- [ ] Add widget pinning option

---

## 📝 Notes

- Timer runs on Handler (not Service) for simplicity
- Widget continues running while app is active
- Auto-resets after each complete cycle
- Colors: Red for work, Green for break
- All time in seconds internally
- Display formatted as MM:SS

Chức năng Pomodoro Timer sẵn sàng! 🎉

