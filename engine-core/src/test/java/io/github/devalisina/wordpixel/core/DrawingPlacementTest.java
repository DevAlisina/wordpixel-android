package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;
public class DrawingPlacementTest{
 @Test public void placementRoundTrip(){DrawingSpec d=DrawingSpec.defaults("shape","Rectangle").withPlacement("SQUARE",500,600,7,"group-1");assertEquals(d,DrawingSpec.decode("shape",d.encode()));assertEquals("group-1",d.withSize(5000,4000).group());assertEquals("SQUARE",d.withContent("Ellipse").wrap());}
 @Test public void legacy(){assertEquals("INLINE",DrawingSpec.decode("shape","D2;2100;1350;0;0;-1;0;Rectangle").wrap());}
}
