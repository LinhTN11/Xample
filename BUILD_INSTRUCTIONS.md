# Build Instructions for Xample Project

## Issues Fixed:

### 1. TaskDao.java Syntax Error
- Fixed malformed query and missing method declaration
- Corrected `getTasksByFolderSync` method

### 2. Android Resource Linking Error  
- Fixed incorrect style name in `activity_demo.xml`
- Changed `@style/Widget.Material3.Button.Outlined` to `@style/Widget.Material3.Button.OutlinedButton`

### 3. Dependencies
- Added FlexboxLayout dependency: `com.google.android.flexbox:flexbox:3.0.0`
- All Material3 components properly configured

## How to Build:

### Option 1: Clean via Android Studio
1. Open Android Studio
2. Go to Build → Clean Project
3. Then Build → Rebuild Project

### Option 2: Command Line
1. Run `clean_project.bat` to clean build directories
2. Open Android Studio and sync project
3. Build → Rebuild Project

### Option 3: Manual Gradle
```bash
cd "C:\Users\trann\AndroidStudioProjects\Xample"
.\gradlew clean
.\gradlew build
```

## Features Implemented:

### 📁 Folders Management
- Create folders with custom icons and colors
- Display tasks in schedule-like format
- Click folder to view tasks
- Add tasks directly to folders

### 🏷️ Tags Management  
- Create tags with custom colors
- Display as colorful chips
- Tag selection in task creation

### 🎨 UI Components
- Material Design 3 style
- Responsive FlexboxLayout
- Custom drawables and colors
- Demo activity for testing

## Files Modified/Created:

### New Layout Files:
- `item_folder_with_tasks.xml`
- `item_task_schedule.xml` 
- `item_tags_section.xml`
- `item_tag_small.xml`
- `activity_demo.xml`

### New Java Files:
- `FolderAdapter.java`
- `AddFolderDialog.java`
- `AddTagDialog.java` 
- `DemoActivity.java`

### Modified Files:
- `fragment_dashboard.xml` - Added folders and tags sections
- `DashboardFragment.java` - Integrated folder/tag functionality
- `TaskDao.java` - Fixed syntax errors
- `FolderDao.java` - Added getFoldersByUser method
- `TagDao.java` - Added getTagsByUser method
- `AndroidManifest.xml` - Registered DemoActivity

### New Drawable Resources:
- `folder_header_background.xml`
- `task_count_background.xml`
- `task_schedule_item_background.xml`
- `tag_chip_background.xml`
- `color_selector_background.xml`
- `ic_add.xml`

All components are now properly integrated and should build successfully.
