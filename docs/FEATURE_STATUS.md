# Feature status

| Area | Implementation |
|---|---|
| Fonts | Local import, metadata, family search, actual family weight selection, style font selection; variable axes and TTC face support depend on Android API. |
| Styles and lists | Document-scoped inheritance and next-paragraph styles; nine-level bullets, decimal, alphabetic, Roman and outline numbering. |
| Tables | Merge/unmerge, row/column editing, cell-level text/color/border/size/style/alignment, inline cell editing and safe row-based print pagination. |
| Drawings | Images, rectangle/ellipse/line/arrow shapes and text boxes, crop/rotation/size, anchored leading-side square wrap, behind/front, z-order, grouping and print touch handles. |
| Page and print | Custom sizes, one-to-four columns, mirrored independent gutter, odd/even headers/footers, numbering, section breaks, mixed page geometry, zoom, PDF and Android print. |
| Documents/UI | Landing screen, recovery draft, native open/save, recent documents, save/discard guard, search/replace, undo/redo, rich in-process clipboard, English/Persian main controls. |
| Core | Java model, local edit transactions, shared logical offsets, paragraph caching, pagination, reversible contextual Persian elongation in print/PDF. |
| DOCX | Common text formatting, styles, lists, supported tables, raster images, footnotes, section geometry, headers/footers and page numbers. |

## Scope and verification
WPX4 remains the native loss-minimizing format. WPX2/3 are readable. DOCX is a supported subset, not a lossless arbitrary-OOXML round trip: unsupported Word constructs, text boxes and shapes can be reduced to text, advanced fields and drawing effects are not preserved, tables are bounded to the native 12-by-8 grid, and embedded raster images may be downsampled on export. Large unsupported tables import as text. Floating wrap is paragraph-anchored and currently leading-side, not arbitrary contour wrapping. Mobile justification uses inter-word spacing; contextual kashida is conservative and print/PDF-only. Some specialized dialogs remain English. Rich clipboard is process-local. Tables have cell-level rather than full rich-run styling. CI verifies Java tests, lint and builds; touch interactions, print fidelity and interoperability require device/application testing. All five compression methods remain unchanged.
