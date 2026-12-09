# Engine architecture

The Java-only engine models UTF-16 logical text, typed marks, paragraph structure, sections, document styles, lists, table cells, drawing placement and resources. DocumentSession records bounded undo/redo history and supports local text editing; Android EditText is the IME and selection bridge, not an HTML editor.

The print projection resolves section properties and style inheritance, shapes paragraphs using Android StaticLayout and caches paragraph results. ParagraphLayout maps logical offsets to visual lines, including reversible kashida projection and virtual table row boundaries. SectionPrintLayout and PrintLayout compose page geometry, columns, headers, footers, footnotes and mixed page sizes. The same print geometry is used for page interaction, PDF and Android printing. FloatingLayout resolves anchored graphics and drawing layers.

WpxStorage handles native storage and resources. DocxPackageCodec maps the supported WordprocessingML subset into the logical model. FontLibrary indexes imported fonts and caches resolved typefaces. DocumentHome and RecentDocuments provide the document landing screen and native file references.

Some complex formatting changes still capture snapshots, and Android rendering/editing orchestration remains in MainActivity. There is no promise of complete Word fidelity; see FEATURE_STATUS.md.
