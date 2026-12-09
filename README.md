# WordPixel

Native Android word processor prototype. Application ID: `io.github.devalisina.wordpixel`.

## Build
JDK 17, Gradle 8.9, Android SDK 35 required. Run `gradle :engine-core:test :app:assembleDebug`. No Gradle wrapper is bundled in this snapshot. No WebView or NDK.

## Current scope
Single local autosaved draft; native mobile editor; selected-text bold, italic, underline, size and font application; font import; alignment and global text direction; bounded undo/redo; read-only A4 pagination preview. The editing buffer is transitional and not yet wired to the logical document model. Font import supports files, not full family indexing. No DOCX, PDF, tables, shapes, list styling, paged editing, zoom or multi-document UI yet. Android build/device verification required.
