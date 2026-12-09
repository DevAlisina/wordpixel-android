package io.github.devalisina.wordpixel;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.text.TextUtils;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.TooltipCompat;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Compact mobile ribbon. Anchored choices display their actual value and never steal editor focus. */
final class RibbonBar extends LinearLayout {
 static final int INK=0xff252a31, BLUE=0xff2359a6, ACTIVE=0xffe1edfc, LINE=0xffd9dee5;
 record Option(String value,String label){}
 interface ChoicePresenter{boolean show(View anchor,String id,List<Option> options,String selected,Consumer<String> apply);}
 private ChoicePresenter presenter;
 void presenter(ChoicePresenter value){presenter=value;}
 private final UiLanguage language;private final Map<String,TextView> fields=new HashMap<>(),tabs=new LinkedHashMap<>();
 private final Map<String,View> toggles=new HashMap<>();private final Map<String,String> values=new HashMap<>();
 private final Map<String,String> labels=new HashMap<>();
 private final LinearLayout tools,tabItems,tabRow,compactRow; private String contextTab="";private boolean compact;private TextView compactTab;private final HorizontalScrollView strip;private final ImageButton collapse;
 private boolean expanded=true;private final Consumer<String> onTab;
 RibbonBar(Context context,UiLanguage language,Consumer<String> onTab){super(context);this.language=language;this.onTab=onTab;setOrientation(VERTICAL);setBackgroundColor(Color.WHITE);
  tabRow=new LinearLayout(context);tabRow.setGravity(Gravity.CENTER_VERTICAL);
  HorizontalScrollView tabScroll=new HorizontalScrollView(context);tabScroll.setHorizontalScrollBarEnabled(false);tabScroll.setFillViewport(true);
  tabItems=new LinearLayout(context);tabItems.setGravity(Gravity.CENTER_VERTICAL);
  for(String key:new String[]{"Home","Insert","Layout","Review","View","Table Design","Table Layout","Picture Format","Shape Format"}){TextView v=new TextView(context);v.setText(language.text(key));v.setTextSize(14);v.setGravity(Gravity.CENTER);v.setPadding(dp(12),0,dp(12),0);v.setMinWidth(dp(58));v.setFocusable(true);v.setBackground(buttonBackground(false));v.setOnClickListener(w->{setExpanded(true);onTab.accept(key);});tabs.put(key,v);tabItems.addView(v,new LayoutParams(-2,dp(48)));if(key.endsWith("Format")||key.startsWith("Table "))v.setVisibility(GONE);}
  tabScroll.addView(tabItems,new FrameLayout.LayoutParams(-2,-1));tabRow.addView(tabScroll,new LayoutParams(0,dp(48),1));
  collapse=icon(tabRow,null,"Collapse ribbon","up",()->setExpanded(!expanded));addView(tabRow,new LayoutParams(-1,dp(48)));compactRow=new LinearLayout(context);compactRow.setGravity(Gravity.CENTER_VERTICAL);addView(compactRow,new LayoutParams(-1,dp(48)));compactRow.setVisibility(GONE);addRule(this);
  strip=new HorizontalScrollView(context);strip.setHorizontalScrollBarEnabled(true);strip.setFillViewport(true);
  tools=new LinearLayout(context);tools.setGravity(Gravity.TOP);tools.setPadding(dp(4),0,dp(4),0);strip.addView(tools,new FrameLayout.LayoutParams(-2,-2));addView(strip,new LayoutParams(-1,-2));addRule(this);
 }
 int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private Drawable buttonBackground(boolean outlined){GradientDrawable normal=new GradientDrawable();normal.setColor(outlined?Color.WHITE:Color.TRANSPARENT);normal.setCornerRadius(dp(5));if(outlined)normal.setStroke(dp(1),LINE);GradientDrawable active=new GradientDrawable();active.setColor(ACTIVE);active.setCornerRadius(dp(5));if(outlined)active.setStroke(dp(1),BLUE);StateListDrawable state=new StateListDrawable();state.addState(new int[]{android.R.attr.state_selected},active);state.addState(new int[]{},normal);return new RippleDrawable(ColorStateList.valueOf(0x332359a6),state,null);}
 private void addRule(LinearLayout parent){View line=new View(getContext());line.setBackgroundColor(LINE);parent.addView(line,new LayoutParams(-1,dp(1)));}
 void setExpanded(boolean value){expanded=value;strip.setVisibility(value&&!compact?VISIBLE:GONE);collapse.setImageDrawable(new RibbonIcon(value?"up":"down",INK,dp(24)));String label=language.text(value?"Collapse ribbon":"Expand ribbon");collapse.setContentDescription(label);TooltipCompat.setTooltipText(collapse,label);}
 boolean expanded(){return expanded;}
 void context(String key){if(contextTab.equals(key))return;contextTab=key;for(String name:new String[]{"Table Design","Table Layout","Picture Format","Shape Format"})tabs.get(name).setVisibility(name.equals(key)||key.equals("Table Layout")&&name.equals("Table Design")?VISIBLE:GONE);}
 void compact(boolean value){compact=value;tabRow.setVisibility(value?GONE:VISIBLE);compactRow.setVisibility(value?VISIBLE:GONE);strip.setVisibility(!value&&expanded?VISIBLE:GONE);}
 void compactActions(Runnable bold,Runnable italic,Runnable underline,Runnable expand){compactRow.removeAllViews();TextView home=fieldView("Home",92,true);compactTab=home;home.setOnClickListener(v->show(home,options("Home","Insert","Layout","Review","View"),null,key->{compact(false);setExpanded(true);onTab.accept(key);}));compactRow.addView(home,new LayoutParams(0,dp(48),1));icon(compactRow,null,"Bold","bold",bold);icon(compactRow,null,"Italic","italic",italic);icon(compactRow,null,"Underline","underline",underline);icon(compactRow,null,"Expand ribbon","down",expand);}
 boolean compact(){return compact;}
 void begin(String tab){if(compactTab!=null)compactTab.setText(language.text(tab));tools.removeAllViews();fields.clear();toggles.clear();values.clear();labels.clear();for(Map.Entry<String,TextView> e:tabs.entrySet()){boolean active=e.getKey().equals(tab);TextView v=e.getValue();v.setSelected(active);v.setTextColor(active?BLUE:INK);v.setTypeface(android.graphics.Typeface.DEFAULT,active?android.graphics.Typeface.BOLD:android.graphics.Typeface.NORMAL);}strip.scrollTo(0,0);strip.post(()->strip.scrollTo(getLayoutDirection()==LAYOUT_DIRECTION_RTL?Math.max(0,tools.getWidth()-strip.getWidth()):0,0));}
 LinearLayout group(String label){if(tools.getChildCount()>0){View rule=new View(getContext());rule.setBackgroundColor(LINE);LayoutParams lp=new LayoutParams(dp(1),dp(100));lp.setMargins(dp(4),dp(5),dp(4),dp(5));tools.addView(rule,lp);}
  LinearLayout column=new LinearLayout(getContext());column.setOrientation(VERTICAL);column.setPadding(dp(2),dp(2),dp(2),dp(2));tools.addView(column,new LayoutParams(-2,-2));TextView caption=new TextView(getContext());caption.setText(language.text(label));caption.setTextColor(0xff606a76);caption.setTextSize(11);caption.setGravity(Gravity.CENTER);caption.setPadding(0,dp(1),0,dp(2));column.addView(caption,new LayoutParams(-1,dp(18)));return column;}
 LinearLayout row(LinearLayout group){LinearLayout row=new LinearLayout(getContext());row.setGravity(Gravity.CENTER_VERTICAL);group.addView(row,Math.max(0,group.getChildCount()-1),new LayoutParams(-1,dp(48)));return row;}
 ImageButton icon(LinearLayout row,String id,String label,String name,Runnable action){ImageButton b=new ImageButton(getContext());b.setImageDrawable(new RibbonIcon(name,INK,dp(24)));b.setScaleType(ImageView.ScaleType.CENTER);b.setPadding(dp(12),dp(12),dp(12),dp(12));b.setBackground(buttonBackground(false));b.setFocusable(true);b.setContentDescription(language.text(label));TooltipCompat.setTooltipText(b,language.text(label));b.setOnClickListener(v->action.run());row.addView(b,new LayoutParams(dp(48),dp(48)));if(id!=null){toggles.put(id,b);b.setAccessibilityDelegate(new View.AccessibilityDelegate(){@Override public void onInitializeAccessibilityNodeInfo(View host,AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(host,info);info.setCheckable(true);info.setChecked(host.isSelected());}});}return b;}
 void checked(String id,boolean checked){View v=toggles.get(id);if(v!=null)v.setSelected(checked);}
 void action(LinearLayout row,String label,int width,Runnable callback){TextView v=fieldView(label,width,false);v.setOnClickListener(w->callback.run());row.addView(v,new LayoutParams(dp(width),dp(48)));}
 void labeledIcon(LinearLayout row,String label,String name,int width,Runnable callback){TextView v=fieldView(label,width,false);RibbonIcon glyph=new RibbonIcon(name,INK,dp(22));glyph.setBounds(0,0,dp(22),dp(22));v.setCompoundDrawablesRelative(glyph,null,null,null);v.setCompoundDrawablePadding(dp(7));v.setOnClickListener(w->callback.run());row.addView(v,new LayoutParams(dp(width),dp(48)));}
 void menu(LinearLayout row,String label,int width,Supplier<List<Option>> items,Consumer<String> onChoose){TextView v=fieldView(label,width,true);v.setOnClickListener(w->show(v,items.get(),null,onChoose));row.addView(v,new LayoutParams(dp(width),dp(48)));}
 void select(LinearLayout row,String id,String label,int width,Supplier<List<Option>> items,Consumer<String> onChoose){TextView v=fieldView(label,width,true);fields.put(id,v);labels.put(id,label);v.setOnClickListener(w->{List<Option> options=items.get();if(presenter==null||!presenter.show(v,id,options,values.get(id),onChoose))show(v,options,values.get(id),onChoose);});row.addView(v,new LayoutParams(dp(width),dp(48)));}
 private TextView fieldView(String title,int width,boolean dropdown){TextView v=new TextView(getContext());v.setText(language.text(title));v.setTextColor(INK);v.setTextSize(14);v.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);v.setSingleLine(true);v.setEllipsize(TextUtils.TruncateAt.END);v.setPadding(dp(9),0,dp(6),0);v.setBackground(buttonBackground(true));v.setFocusable(true);v.setContentDescription(language.text(title));v.setAccessibilityDelegate(new View.AccessibilityDelegate(){@Override public void onInitializeAccessibilityNodeInfo(View host,AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(host,info);info.setClassName(dropdown?"android.widget.Spinner":"android.widget.Button");}});TooltipCompat.setTooltipText(v,language.text(title));if(dropdown){RibbonIcon arrow=new RibbonIcon("down",INK,dp(16));arrow.setBounds(0,0,dp(16),dp(16));v.setCompoundDrawablesRelative(null,null,arrow,null);v.setCompoundDrawablePadding(dp(2));}return v;}
 void value(String id,String key,String display){TextView v=fields.get(id);if(v==null)return;if(Objects.equals(values.get(id),key)&&TextUtils.equals(v.getText(),display))return;values.put(id,key);v.setText(display);String title=language.text(labels.get(id))+", "+display;v.setContentDescription(title);TooltipCompat.setTooltipText(v,title);}
 static List<Option> options(String... items){List<Option> out=new ArrayList<>();for(String s:items)out.add(new Option(s,s));return out;}
 private void show(View anchor,List<Option> items,String selected,Consumer<String> callback){PopupMenu popup=new PopupMenu(getContext(),anchor,Gravity.START);for(int i=0;i<items.size();i++){Option item=items.get(i);MenuItem m=popup.getMenu().add(1,i,i,language.text(item.label()));if(selected!=null){m.setCheckable(true);m.setChecked(item.value().equals(selected));}}if(selected!=null)popup.getMenu().setGroupCheckable(1,true,true);popup.setOnMenuItemClickListener(item->{int i=item.getItemId();if(i>=0&&i<items.size())callback.accept(items.get(i).value());return true;});popup.show();}
 void popup(View anchor,String[] options,Consumer<String> callback){show(anchor,options(options),null,callback);}
}
