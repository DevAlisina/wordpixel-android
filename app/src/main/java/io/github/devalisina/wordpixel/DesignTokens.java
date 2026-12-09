package io.github.devalisina.wordpixel;
import android.content.*;import android.view.View;import io.github.devalisina.wordpixel.core.AdaptiveUi;
/** Central UI tokens; never used for physical document sizes. */
final class DesignTokens{
 static final int SPACE_XS=4,SPACE_SM=8,SPACE_MD=12,SPACE_LG=16,SPACE_XL=24;
 static final int INK=0xff252a31,BLUE=0xff2359a6,ACTIVE=0xffe1edfc,LINE=0xffd9dee5;
 final Context context;final SharedPreferences prefs;AdaptiveUi.Density density;AdaptiveUi.Metrics metrics;AdaptiveUi.Placement placement;
 DesignTokens(Context c){context=c;prefs=c.getSharedPreferences("ui_design",0);reload();}
 void reload(){Context c=context;density=parse(AdaptiveUi.Density.class,prefs.getString("density","STANDARD"),AdaptiveUi.Density.STANDARD);placement=parse(AdaptiveUi.Placement.class,prefs.getString("placement","AUTO"),AdaptiveUi.Placement.AUTO);metrics=AdaptiveUi.metrics(density,c.getResources().getConfiguration().fontScale);}
 static <T extends Enum<T>> T parse(Class<T> type,String value,T fallback){try{return Enum.valueOf(type,value);}catch(Exception e){return fallback;}}
 int dp(float n){return Math.round(n*context.getResources().getDisplayMetrics().density);}
 int touch(){return dp(metrics.touch());}int row(){return dp(metrics.row());}int icon(){return dp(metrics.icon());}
 int width(int baseline){return dp(Math.max(metrics.touch(),Math.round(baseline*metrics.text()/14f*Math.max(1,context.getResources().getConfiguration().fontScale))));}
 AdaptiveUi.Policy policy(int w,int h,boolean keyboard,boolean compact){float d=context.getResources().getDisplayMetrics().density;return AdaptiveUi.resolve(Math.round(w/d),Math.round(h/d),context.getResources().getConfiguration().fontScale,density,placement,keyboard,compact);}
 boolean leftHand(){return prefs.getBoolean("leftHand",false);}
 String favorites(){return prefs.getString("favorites","Bold,Italic,Underline");}
}
