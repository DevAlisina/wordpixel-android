package io.github.devalisina.wordpixel.core;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class TypographyTest {
 @Test public void tabs(){assertArrayEquals(new int[]{24,48,96},Typography.tabStops("72,18,36,18",1));}
 @Test(expected=IllegalArgumentException.class) public void invalidTab(){Typography.tabStops("-2",1);}
 @Test public void graphemes(){String s="a\u0301\uD83D\uDC69\u200D\uD83D\uDCBB";assertEquals(0,TextBoundaries.floor(s,1));assertEquals(2,TextBoundaries.floor(s,5));assertEquals(s.length(),TextBoundaries.ceil(s,5));}
 @Test public void widowMovesSingleFirstLine(){RichDocument d=new RichDocument("x\naabbcc",List.of(new RichDocument.Mark(2,8,"widow","true")),RichDocument.Sheet.a4(),0,false);int[] starts={0,2,4,6};int[] ends={2,4,6,8};assertEquals(1,Typography.adjustBreak(d,0,2,4,i->starts[i],i->ends[i]));}
}
