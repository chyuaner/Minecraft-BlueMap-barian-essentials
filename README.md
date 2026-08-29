# BlueMap-barian-essentials

[![License: GPL-3.0](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1%20%7C%201.21.1-brightgreen.svg)]()
[![Platform](https://img.shields.io/badge/Platform-Forge%20%7C%20NeoForge-orange.svg)]()

**BlueMap-barian-essentials** 是專為特製模組 **essentialsforge** (by barian) 打造的 **BlueMap** 連動附屬模組。

本模組能自動將伺服器中的公共傳送點（Warp 地標）、維度出生點（DimWarp）以及玩家個人傳送點（Home 家標記）即時呈現在 BlueMap 網頁地圖上。

---

## 🌟 功能特色

- 📍 **公共傳送點 (Warps)**：自動同步伺服器設置的公共地標至地圖，支援自訂標籤格式與視距設定。
- 🌌 **維度出生點 (DimWarps)**：支援標記各維度（主世界、地獄、終界等）的預設傳送點。
- 🏠 **玩家家標記 (Homes)**：支援顯示在線玩家或全服玩家的家標記，並標註所有者名稱。
- 🔄 **即時同步與自動排程**：定時刷新與玩家登入/登出事件自動聯動更新。
- 🎮 **管理員指令支援**：提供 `/bmbe refresh` 與 `/bmbe reload` 等指令。
- ⚡ **跨版本與多平台支援**：
  - **Minecraft 1.21.1 (NeoForge)**
  - **Minecraft 1.20.1 (Forge)**
- 🛡️ **高容錯資料獲取**：支援記憶體直接讀取與磁碟 JSON 自動降級解析雙重保障。

---

## 💻 遊戲內管理員指令 (Commands)

需具備 OP 管理員權限（權限等級 2）：

| 指令 | 別名 | 說明 |
| :--- | :--- | :--- |
| `/bluemap-barian-essentials refresh` | `/bmbe refresh` | **立即手動刷新**：從伺服器讀取最新地標與家資料並更新至 BlueMap 網頁地圖。 |
| `/bluemap-barian-essentials reload` | `/bmbe reload` | **重載設定檔**：重新讀取 `bluemap_barian_essentials.toml` 配置檔並同步刷新地圖標記。 |

---

## 📁 專案架構 (Multi-Module Layout)

- **`bluemap-barianessentials-core`**：共用核心邏輯、標記管理 (`BlueMapMarkerManager`) 與圖示資源。
- **`bluemap-barianessentials-neoforge`**：Minecraft 1.21.1 NeoForge 專用模組。
- **`bluemap-barianessentials-forge`**：Minecraft 1.20.1 Forge 專用模組。

---

## 🔨 建置指南 (Build Instructions)

本專案使用 Gradle 進行構建：

### 建置全部版本
```bash
./gradlew build
```

### 僅建置 1.21.1 NeoForge
```bash
./gradlew :bluemap-barianessentials-neoforge:build
```
產出檔案位於：`bluemap-barianessentials-neoforge/build/libs/BlueMap-barian-essentials-neoforge-1.21.1-1.0.0.jar`

### 僅建置 1.20.1 Forge
```bash
./gradlew :bluemap-barianessentials-forge:build
```
產出檔案位於：`bluemap-barianessentials-forge/build/libs/BlueMap-barian-essentials-forge-1.20.1-1.0.0.jar`

---

## ⚙️ 設定檔說明 (`bluemap_barian_essentials.toml`)

伺服器啟動後將自動於 `config/` 或 `serverconfig/` 目錄產生設定檔：

```toml
[general]
    # 地圖標記更新間隔（秒）
    updateInterval = 300
    # 是否按地圖個別儲存圖示
    storeIconsPerMap = false

[warps]
    # 是否啟用公共傳送點標記
    enabled = true
    # 傳送點標籤格式 (%warp%)
    label = "%warp%"
    # 是否允許在地圖 UI 切換開關
    toggleable = true
    # 預設是否隱藏
    defaultHidden = false
    # 圖層排序順序
    sorting = 0
    # 最小與最大可視距離
    minDistance = 0.0
    maxDistance = 1.7976931348623157E308

[dimwarps]
    # 是否啟用維度出生點標記
    enabled = true
    # 維度傳送點標籤格式 (%dimwarp%)
    label = "[Dim] %dimwarp%"

[homes]
    # 是否啟用玩家家標記
    enabled = true
    # 家標記標籤格式 (%home%, %player%)
    label = "%home% (%player%'s home)"
    # 是否僅顯示目前在線玩家的家
    onlinePlayersOnly = true
    # 是否允許在地圖 UI 切換開關
    toggleable = true
    # 預設是否隱藏
    defaultHidden = false
    # 圖層排序順序
    sorting = 0
    # 最小與最大可視距離
    minDistance = 0.0
    maxDistance = 1.7976931348623157E308
```

---

## 📜 授權協議 (License)

本專案採用 [GPL-3.0](LICENSE) 授權開源。
作者：**Yuan Chiu**
