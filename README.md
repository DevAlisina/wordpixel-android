# WordPixel

Native, offline Android word processor (application ID `io.github.devalisina.wordpixel`). Java, minimum SDK 23; no WebView, Compose or NDK.

## Build
JDK 17, Gradle 8.9, Android SDK 35. Run `gradle :engine-core:test :app:lintDebug :app:assembleDebug`. Release builds and five external APK compression benchmarks run in GitHub Actions.

## Features
- Mobile and editable print projections, zoom, PDF output and Android printing.
- Local WPX documents, autosaved recovery draft, recent documents, native open/save and an editor landing screen.
- Imported font metadata and search, character/paragraph formatting, inherited document styles and multilevel lists.
- Tables with merged cells, cell formatting and row pagination; images, shapes, text boxes, floating placement and graphic groups.
- Custom paper, sections, columns, mirrored margins, independent headers/footers and page numbers.
- DOCX import/export for the common supported subset.

See [feature status](docs/FEATURE_STATUS.md) for limitations, [architecture](docs/ENGINE_ARCHITECTURE.md) for implementation details and [document model](docs/DOCUMENT_MODEL.md) for storage. CI verifies compilation, unit tests and lint; it is not a substitute for device and Word interoperability testing.
