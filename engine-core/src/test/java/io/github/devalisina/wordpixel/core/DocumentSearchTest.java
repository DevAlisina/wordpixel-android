package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;import java.util.*;
public class DocumentSearchTest{
 @Test public void nonoverlapping(){assertEquals(List.of(new DocumentSearch.Match(0,2),new DocumentSearch.Match(2,4)),DocumentSearch.find("aaaa","aa",true));}
 @Test public void caseAndOffsets(){assertEquals(List.of(new DocumentSearch.Match(2,3),new DocumentSearch.Match(4,5)),DocumentSearch.find("😀A a","a",false));}
 @Test public void wrapping(){List<DocumentSearch.Match> m=DocumentSearch.find("a b a","a",true);assertEquals(0,DocumentSearch.next(m,5,false));assertEquals(1,DocumentSearch.next(m,0,true));}
}
