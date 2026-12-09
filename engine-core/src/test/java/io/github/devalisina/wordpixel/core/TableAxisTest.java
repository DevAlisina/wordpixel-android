package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;
public class TableAxisTest{
 @Test public void insertInsideMerge(){TableModel t=TableModel.create(3,2).merge(0,0,1,0).withCellText(0,0,"A");TableModel next=t.insertRow(1);assertEquals(4,next.rows);assertEquals(3,next.at(2,0).rowSpan());assertEquals("A",next.at(2,0).text());assertEquals(t.cells.size(),next.deleteRow(1).cells.size());}
 @Test public void deleteMergedAnchorRetainsText(){TableModel t=TableModel.create(2,3).merge(0,0,0,1).withCellText(0,0,"A");TableModel next=t.deleteColumn(0);assertEquals(2,next.columns);assertEquals("A",next.at(0,0).text());assertEquals(1,next.at(0,0).columnSpan());}
}
