# Engine architecture

The Java-only core defines logical document sections, paragraphs, runs and immutable style values. Coordinates in the persistent document model use twips and font sizes use half-points. The core pagination utility accepts measured line heights and produces page slices without Android dependencies. The Android adapter uses EditText/IME and StaticLayout for shaping and bidirectional text.

The initial vertical slice uses a Spannable editing buffer and a versioned JSON draft. This is transitional: it does not yet serialize the core tree. Replace the adapter with transactions over the logical document before adding multiple documents or DOCX. Keep selection offsets independent of page locations. Add stable node IDs, a style cascade, resource relationships, per-paragraph direction, explicit breaks, numbering, tables, drawing anchors and section properties before OOXML import/export. Unknown OOXML parts need preservation policies; no compatibility is claimed yet.

The print preview is read-only, with fixed A4 coordinates and viewport fit; mobile mode is editable and reflows. Future work: editing across page boundaries, zoom, incremental layout, image/table constraints, PDF from shared layout, font family metadata and embedding permissions. Current snapshots are bounded, but still copy the full document; replace with reversible operations for large files.
