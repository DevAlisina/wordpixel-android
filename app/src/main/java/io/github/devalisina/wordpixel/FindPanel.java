package io.github.devalisina.wordpixel;
import android.content.Context;import android.text.*;import android.view.*;import android.widget.*;
/** Non-modal search panel; keeps the editor visible and exposes result navigation. */
final class FindPanel extends LinearLayout{
 interface Actions{int find(String query,boolean sensitive);void step(boolean previous);void replace(String value,boolean all);void close();}
 private final EditText query,replacement;private final TextView status;private final CheckBox sensitive;
 FindPanel(Context c,UiLanguage lang,Actions a){super(c);setOrientation(VERTICAL);setBackgroundColor(0xfff5f7fa);setPadding(8,4,8,4);LinearLayout row=new LinearLayout(c);query=new EditText(c);query.setSingleLine(true);query.setHint(lang.text("Find"));row.addView(query,new LayoutParams(0,-2,1));status=new TextView(c);row.addView(status);button(row,"↑",lang.text("Previous match"),()->a.step(true));button(row,"↓",lang.text("Next match"),()->a.step(false));button(row,"×",lang.text("Close"),a::close);addView(row);LinearLayout second=new LinearLayout(c);replacement=new EditText(c);replacement.setSingleLine(true);replacement.setHint(lang.text("Replacement"));second.addView(replacement,new LayoutParams(0,-2,1));button(second,lang.text("Replace"),lang.text("Replace match"),()->a.replace(replacement.getText().toString(),false));button(second,lang.text("All"),lang.text("Replace all"),()->a.replace(replacement.getText().toString(),true));addView(second);sensitive=new CheckBox(c);sensitive.setText(lang.text("Match case"));addView(sensitive);Runnable refresh=()->setCount(a.find(query.getText().toString(),sensitive.isChecked()));query.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){refresh.run();}public void afterTextChanged(Editable e){}});sensitive.setOnCheckedChangeListener((v,b)->refresh.run());}
 void setCount(int count){status.setText(Integer.toString(count));}
 void focusQuery(){query.requestFocus();}
 String query(){return query.getText().toString();}
 boolean sensitive(){return sensitive.isChecked();}
 private void button(LinearLayout row,String text,String description,Runnable action){Button b=new Button(getContext(),null,android.R.attr.borderlessButtonStyle);b.setText(text);b.setAllCaps(false);b.setContentDescription(description);b.setMinWidth((int)(48*getResources().getDisplayMetrics().density));b.setOnClickListener(v->action.run());row.addView(b);}
}
