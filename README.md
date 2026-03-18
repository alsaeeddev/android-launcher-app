# 🚀 Android Launcher App

A modern Android launcher built with Jetpack Compose, focused on performance, smooth paging, and scalable architecture.

---

## 🎬 Demo

![Launcher Demo](demo.gif)

---

## ⚡ Performance

- Single `LauncherUiState` snapshot to reduce recomposition
- Use `key {}` in grid items
- Run heavy work on `Dispatchers.IO`
- Cache icons with `LruCache`
- Use `remember {}` for bitmap conversions

---

## 🔋 Battery

- Keep `NotificationListenerService` lightweight
- Use `StateFlow` for updates
- Save layout only on user actions (no background jobs)

---

## 🧠 Memory Safety

- No `Activity`/`Context` in singletons
- Use `@ApplicationContext` with Hilt
- Let Compose manage bitmap lifecycle

---

## 🏠 Launcher Behavior

- Sync installed apps on first launch
- Use `launchMode="singleTask"`
- Override back press to avoid launcher switch issues

---

## 🔔 Notifications

- Requires manual permission
- Badge counts only
- Grouped notifications may show lower counts

---

## ⚠️ Legal Notice

This launcher features a Windows Phone–style tile interface.  
All design elements, icons, and components are built using Material 3.  
Do **NOT** copy proprietary assets from other platforms.

---

## 🤖 About This Project

This application was developed with the assistance of AI tools to accelerate development and improve productivity.  
The codebase is fully customizable and intended to serve as a flexible foundation — feel free to modify, extend, and adapt it to suit your specific needs or use cases.

Contributions, improvements, and ideas are always welcome.