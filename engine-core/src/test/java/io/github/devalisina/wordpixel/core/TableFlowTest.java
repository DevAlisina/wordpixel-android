package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;
public class TableFlowTest{
 @Test public void safeBoundaries(){TableModel t=TableModel.create(4,3).merge(1,0,2,0);assertArrayEquals(new int[]{1,3},t.safeRowBreaks());}
 @Test public void cellEditKeepsMerge(){TableModel t=TableModel.create(2,2).merge(0,0,1,0).withCellText(1,0,"text");assertEquals("text",t.at(0,0).text());assertEquals(2,t.at(0,0).rowSpan());}
}
