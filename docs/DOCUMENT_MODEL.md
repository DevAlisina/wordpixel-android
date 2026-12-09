# Document model

The native logical document uses UTF-16 offsets and typed marks over text. Paragraphs, styles and section properties are independently resolved for rendering. U+FFFC represents an embedded object with a typed object mark. Section breaks carry section-specific sheet geometry. Layout-derived display offsets (including print kashida) are mapped back to logical positions rather than saved as extra content.

WPX4 is the current native container; older WPX2/3 are readable. It stores text, marks, page geometry, style definitions and resources. Font and image assets are private local resources, with packaging controlled by save options. Page slices and layout caches are derived, not persisted. Page coordinates are twips.

Tables store cell text, spans and per-cell format (T3, backward-readable T2). Drawings store dimensions, content/resource, rotation, wrap, offsets, layer and group (D3). Lists have level, numbering type and symbol; styles have parent and next-paragraph references. DOCX is an interchange subset; use WPX for native editing fidelity.
