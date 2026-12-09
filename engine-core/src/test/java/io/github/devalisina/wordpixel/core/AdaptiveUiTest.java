package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;
public class AdaptiveUiTest{
 @Test public void sizes(){int[][] windows={{320,568},{360,640},{412,892},{640,360},{800,1280},{840,900}};for(int[] w:windows)for(float scale:new float[]{1,1.3f,2})for(AdaptiveUi.Density d:AdaptiveUi.Density.values()){AdaptiveUi.Metrics m=AdaptiveUi.metrics(d,scale);assertTrue(m.touch()>=48);assertTrue(m.row()>=m.touch());AdaptiveUi.Policy p=AdaptiveUi.resolve(w[0],w[1],scale,d,AdaptiveUi.Placement.AUTO,false,false);assertTrue(p.primarySlots()>=0);assertTrue(p.paletteColumns()>=1);if(w[0]<360||scale>=1.5f)assertTrue(p.compact());}}
 @Test public void keyboardAndPlacement(){AdaptiveUi.Policy p=AdaptiveUi.resolve(360,220,1,AdaptiveUi.Density.STANDARD,AdaptiveUi.Placement.BOTTOM,true,false);assertTrue(p.collapse());assertTrue(p.hideRulers());assertTrue(p.bottom());}
}
