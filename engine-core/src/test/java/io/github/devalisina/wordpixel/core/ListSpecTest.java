package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;
public class ListSpecTest{
 @Test public void countsAndNests(){ListSpec.Counter c=new ListSpec.Counter();ListSpec a=new ListSpec(1,"outline","",1),b=new ListSpec(2,"outline","",1);assertEquals("1.",c.next(a));assertEquals("1.1.",c.next(b));assertEquals("1.2.",c.next(b));assertEquals("2.",c.next(a));assertEquals("2.1.",c.next(b));}
 @Test public void roundTrip(){ListSpec s=new ListSpec(3,"bullet","◆",1);assertEquals(s,ListSpec.decode(s.encode()));}
 @Test public void alphaAndRoman(){ListSpec.Counter c=new ListSpec.Counter();assertEquals("AA.",c.next(new ListSpec(1,"upperAlpha","",27)));c.reset();assertEquals("IV.",c.next(new ListSpec(1,"upperRoman","",4)));}
}
