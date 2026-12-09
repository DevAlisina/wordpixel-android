package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;
public class CoreTest {
 @Test public void textRoundTrip(){String s="سلام Java\n\nآخر\n";assertEquals(s,Document.plain(s).text());}
 @Test public void pagePacking(){assertEquals(3,Pagination.pack(new int[]{3,3,12,4},7).size());}
 @Test public void history(){History<String> h=new History<>("a",2);h.commit("b");assertEquals("a",h.undo());assertEquals("b",h.redo());h.undo();h.commit("c");assertEquals("c",h.redo());}
}
