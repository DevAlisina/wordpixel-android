package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;
public class CoalescedHistoryTest{
 @Test public void typingCoalesces(){History<String> h=new History<>("",8);h.commit("a");h.commit("ab",true);h.commit("abc",true);assertEquals("",h.undo());assertEquals("abc",h.redo());}
 @Test public void redoBranchDoesNotCoalesce(){History<String> h=new History<>("",8);h.commit("a");h.commit("ab");h.undo();h.commit("ax",true);assertEquals("a",h.undo());}
}
