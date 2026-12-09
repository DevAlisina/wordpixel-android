package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;
public class RibbonBudgetTest{
 @Test public void narrowUsesGroups(){assertEquals(AdaptiveUi.RibbonMode.GROUPS,AdaptiveUi.budget(320,568,AdaptiveUi.metrics(AdaptiveUi.Density.STANDARD,1),false,false,AdaptiveUi.Placement.AUTO,0).mode());}
 @Test public void keyboardProtectsDocument(){AdaptiveUi.Budget b=AdaptiveUi.budget(360,240,AdaptiveUi.metrics(AdaptiveUi.Density.STANDARD,1),true,false,AdaptiveUi.Placement.AUTO,0);assertEquals(AdaptiveUi.RibbonMode.FOCUS,b.mode());assertFalse(b.status());}
 @Test public void landscapeUsesSide(){assertEquals(AdaptiveUi.RibbonMode.SIDE,AdaptiveUi.budget(800,360,AdaptiveUi.metrics(AdaptiveUi.Density.STANDARD,1),false,false,AdaptiveUi.Placement.AUTO,0).mode());}
 @Test public void widePortraitUsesFull(){assertEquals(AdaptiveUi.RibbonMode.FULL,AdaptiveUi.budget(800,1000,AdaptiveUi.metrics(AdaptiveUi.Density.STANDARD,1),false,false,AdaptiveUi.Placement.AUTO,0).mode());}
}
