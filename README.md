# Kotlin Homework 4

應用軟體實習 — 輕鬆學會 Android Kotlin 實作開發（第三版）Ch.12–14

| 專案 | 章節 | 內容 |
|---|---|---|
| `Lab12` | Ch.12 Service | 背景彈出應用：啟動 Service 後關閉 App，三秒後由 Service 開啟新畫面 |
| `Lab13` | Ch.13 BroadcastReceiver | 廣播電台：選擇頻道，Service 透過廣播傳送訊息到畫面 |
| `Lab14` | Ch.14 Google Maps | 地圖應用：顯示目前位置、台北101／台北車站標記與路線 |

每個資料夾都是獨立的 Android Studio 專案，用 **File → Open** 開啟該資料夾即可。

## 執行 Lab14 前

在 `Lab14/local.properties` 加入一行自己的 Maps SDK 金鑰：

```
MAPS_API_KEY=你的金鑰
```

`local.properties` 已被 `.gitignore` 排除，金鑰不會被上傳到 GitHub。

## 相較課本範例的優化

### Lab12
- 以 `Handler.postDelayed` 取代「開 Thread + `Thread.sleep`」，不佔用額外執行緒，也能取消。
- 開啟畫面後呼叫 `stopSelf()`，Service 不會一直留在背景；`onDestroy` 移除尚未執行的工作。
- 重複按下時會取消前一次排程，只開一次畫面。
- Service 設為 `exported="false"`，其他 App 無法啟動它；文字改放 `strings.xml`。

### Lab13
- 修正閃退：課本在 `onDestroy` 無條件 `unregisterReceiver`，若沒按任何按鈕就離開會丟出 `IllegalArgumentException`。改用旗標判斷。
- 切換頻道時先解除舊註冊，接收器同時只聽一個頻道。
- 改用 `ContextCompat.registerReceiver(..., RECEIVER_NOT_EXPORTED)`，自動處理版本差異；廣播加上 `setPackage`，只有本 App 收得到。
- 切台時取消舊頻道尚未送出的預告，不會在新頻道收到舊訊息。
- 頻道內容集中在 `PROGRAMS` 對照表，按鈕用迴圈設定；常數取代散落的字串。
- `START_STICKY` 改為 `START_NOT_STICKY`（重啟時 Intent 為 null，重啟只會送出「頻道錯誤」）。

### Lab14
- 修正權限：Android 12 以上只請求 `ACCESS_FINE_LOCATION` 會被系統忽略，改為同時請求精確與粗略定位，任一允許即可。
- 使用 Activity Result API 取代已棄用的 `onRequestPermissionsResult`。
- 未授權時不再直接關閉 App，地圖、標記與路線照常顯示，只是不顯示目前位置。
- 每個標記建立自己的 `MarkerOptions`，座標抽成常數，`PolylineOptions` 一次串接設定。
- `<fragment>` 改為 `FragmentContainerView`。
- API 金鑰改由 `local.properties` 帶入，避免金鑰外洩到 GitHub。
