package io.github.devalisina.wordpixel.core;
import java.util.*;import org.junit.Test;import static org.junit.Assert.*;
public class KashidaTest{
 @Test public void joiningRules(){assertArrayEquals(new int[]{1,2},Kashida.candidates("بنا",0,3));assertArrayEquals(new int[]{},Kashida.candidates("لا",0,2));assertArrayEquals(new int[]{},Kashida.candidates("ب\u200cت",0,3));assertArrayEquals(new int[]{},Kashida.candidates("دل",0,2));}
 @Test public void reversibleOffsets(){Kashida.Projection p=Kashida.project("بنا",Map.of(1,2));assertEquals("بــنا",p.text);assertEquals(3,p.display(1));assertEquals(1,p.logical(2));assertEquals(3,p.logical(5));}
}
