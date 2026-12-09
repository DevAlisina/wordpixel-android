# Document model

`Document` owns sections. A section specifies page geometry and an ordered sequence of blocks. Paragraphs contain styled text runs and independent direction/alignment settings. Runs cannot contain paragraph delimiters. The core uses UTF-16 positions; editing must additionally honor grapheme boundaries. Styles have stable logical references in paragraphs; full inheritance and numbering definitions are future work.

The Android draft schema is version 1: text, global direction, and typed formatting spans with UTF-16 start/end offsets. It is not the final interchange format and is not DOCX. Font files remain private application resources. A later migration will map draft spans into runs and paragraphs. Page slices are derived and never persisted.
