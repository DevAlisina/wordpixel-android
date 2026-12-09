package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;import java.util.*;
public class StyleFollowingTest{
 @Test public void builtInHeadingReturnsToNormal(){assertEquals("Normal",StyleCatalog.following("Heading 1",Map.of()));}
 @Test public void customFollowing(){Map<String,StyleCatalog.Style> styles=Map.of("Caption",new StyleCatalog.Style("Caption","Normal",Map.of("nextStyle","Quote")));StyleCatalog.validate(styles);assertEquals("Quote",StyleCatalog.following("Caption",styles));}
 @Test(expected=IllegalArgumentException.class) public void missingNextStyle(){StyleCatalog.validate(Map.of("Caption",new StyleCatalog.Style("Caption","Normal",Map.of("nextStyle","Missing"))));}
}
