# Print viewport

The print view uses a viewport-sized canvas rather than nested horizontal and vertical scroll views. Pinch scales the physical document around the changing gesture centroid without reflowing its pages. One-finger drag pans both axes at once, with bounded inertial fling. A finger remaining after a pinch can continue panning until release. Toolbar zoom uses the viewport center. Limits are 60–400% of fit-to-width. Logical hit testing, cell popups, selection and graphic handles share the same canvas transform. The mobile reflow editor retains its existing behavior.

Only visible pages are drawn; viewport gestures do not rebuild the document or alter PDF geometry. PageViewport is Android-independent and unit-tested.
