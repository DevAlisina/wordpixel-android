package io.github.devalisina.wordpixel;
import android.app.Instrumentation;
import android.content.Context;
import android.os.Bundle;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import org.junit.Test;import org.junit.runner.RunWith;import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class AdaptiveEditorTest{
 private View find(View view,java.util.function.Predicate<View> condition){if(condition.test(view))return view;if(view instanceof ViewGroup){ViewGroup g=(ViewGroup)view;for(int i=0;i<g.getChildCount();i++){View hit=find(g.getChildAt(i),condition);if(hit!=null)return hit;}}return null;}
 private void verifyTargets(View v,int touch){if(v.getVisibility()!=View.VISIBLE)return;if(v instanceof ImageButton&&v.isShown()){assertTrue("Icon target width: "+v.getContentDescription(),v.getWidth()>=touch-1);assertTrue("Icon target height: "+v.getContentDescription(),v.getHeight()>=touch-1);assertNotNull(v.getContentDescription());}if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)verifyTargets(g.getChildAt(i),touch);}}
 @Test public void editorFitsWindowAndIme(){Instrumentation inst=InstrumentationRegistry.getInstrumentation();Bundle args=InstrumentationRegistry.getArguments();Context c=inst.getTargetContext();boolean rtl="fa".equals(args.getString("language","en"));c.getSharedPreferences("interface",0).edit().putBoolean("persian",rtl).commit();c.getSharedPreferences("ui_design",0).edit().putString("density",args.getString("density","STANDARD")).putString("placement",args.getString("placement","AUTO")).commit();c.getSharedPreferences("MainActivity",0).edit().putBoolean("defaultPrint",false).putBoolean("compactRibbon",false).commit();
  try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
   scenario.onActivity(a->{String text=new UiLanguage(a).text("Continue editing");View resume=find(a.getWindow().getDecorView(),v->v instanceof Button&&text.contentEquals(((Button)v).getText()));assertNotNull("Document home",resume);resume.performClick();});
   inst.waitForIdleSync();
   scenario.onActivity(a->{View decor=a.getWindow().getDecorView();View ribbon=find(decor,v->v instanceof RibbonBar);assertNotNull("Ribbon",ribbon);assertTrue(ribbon.getWidth()>0);assertTrue(ribbon.getWidth()<=decor.getWidth());assertEquals(rtl?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR,ribbon.getLayoutDirection());verifyTargets(ribbon,new DesignTokens(a).touch());View editor=find(decor,v->v instanceof EditText&&v.isShown());assertNotNull("Mobile editor",editor);assertTrue(editor.getWidth()>0);try{org.json.JSONObject report=a.layoutReport();assertTrue("Document must retain space",report.getInt("editorAreaPercent")>0);android.util.Log.i("WordPixelLayout",report.toString());}catch(org.json.JSONException e){throw new AssertionError(e);}editor.requestFocus();if("true".equals(args.getString("keyboard","false")))((InputMethodManager)a.getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(editor,InputMethodManager.SHOW_IMPLICIT);});
   if("true".equals(args.getString("keyboard","false"))){boolean[] visible={false};for(int i=0;i<20&&!visible[0];i++){android.os.SystemClock.sleep(200);inst.waitForIdleSync();scenario.onActivity(a->{WindowInsetsCompat insets=ViewCompat.getRootWindowInsets(a.getWindow().getDecorView());visible[0]=insets!=null&&insets.isVisible(WindowInsetsCompat.Type.ime());});}assertTrue("IME is visible",visible[0]);scenario.onActivity(a->{View editor=find(a.getWindow().getDecorView(),v->v instanceof EditText&&v.isShown());assertNotNull(editor);android.graphics.Rect visibleRect=new android.graphics.Rect();assertTrue("Editor retains visible space",editor.getGlobalVisibleRect(visibleRect)&&visibleRect.height()>0);});}
  }
 }
}
