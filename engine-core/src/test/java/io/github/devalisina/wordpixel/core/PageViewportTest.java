package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;
public class PageViewportTest {
 private PageViewport viewport(){PageViewport v=new PageViewport();v.configure(400,600,800,2400,12,6);return v;}
 @Test public void fitCentersHorizontally(){PageViewport v=viewport();assertEquals(12,v.originX(),.01f);assertEquals(0,v.maxX(),.01f);assertEquals(6,v.originY(),.01f);}
 @Test public void pinchKeepsFocusAndTracksCentroid(){PageViewport v=viewport();v.panBy(0,100);float x=v.logicalX(200),y=v.logicalY(300);v.zoomAt(2,200,300,220,320);assertEquals(x,v.logicalX(220),.01f);assertEquals(y,v.logicalY(320),.01f);}
 @Test public void panBothAxesAndClamp(){PageViewport v=viewport();v.zoomAt(2,200,300,200,300);v.panBy(30,60);assertTrue(v.panX()>0);assertTrue(v.panY()>0);v.panBy(100000,100000);assertEquals(v.maxX(),v.panX(),.01f);assertEquals(v.maxY(),v.panY(),.01f);v.panBy(-100000,-100000);assertEquals(0,v.panX(),.01f);assertEquals(0,v.panY(),.01f);}
 @Test public void zoomOutRemovesHorizontalOverflow(){PageViewport v=viewport();v.zoomAt(4,200,300,200,300);v.zoomAt(.01f,200,300,200,300);assertEquals(PageViewport.MIN_ZOOM,v.zoom(),.001f);assertEquals(0,v.panX(),.01f);assertEquals(0,v.maxX(),.01f);assertTrue(v.originX()>12);}
 @Test public void shrinkingDocumentClampsPan(){PageViewport v=viewport();v.panBy(100,10000);v.configure(400,600,800,400,12,6);assertEquals(0,v.panY(),.01f);}
}
