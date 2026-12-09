package io.github.devalisina.wordpixel;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.widget.*;
import io.github.devalisina.wordpixel.core.FontMetadata;
import io.github.devalisina.wordpixel.core.FontRef;
import java.io.*;
import java.util.*;

/** Font library, metadata, face selection and previews. Files stay in private storage. */
final class FontLibrary {
 interface Actions {void select(String ref);void importFont();boolean remove(String id);}
 private final Context context;private final File dir;private final android.util.LruCache<String,Typeface> cache=new android.util.LruCache<>(64);
 FontLibrary(Context context,File dir){this.context=context;this.dir=dir;}
 private static boolean fontFile(File f){return f.isFile()&&f.getName().toLowerCase(Locale.ROOT).matches(".*\\.(ttf|otf|ttc)$");}
 Typeface typeface(String value){Typeface found=cache.get(value);if(found!=null)return found;Typeface t;try{FontRef ref=FontRef.parse(value);File f=new File(dir,ref.asset());if(!f.isFile())t=Typeface.create(ref.asset(),Typeface.NORMAL);else if(Build.VERSION.SDK_INT>=26){Typeface.Builder b=new Typeface.Builder(f).setTtcIndex(ref.face());if(!ref.axes().isEmpty())b.setFontVariationSettings(ref.settings());t=b.build();}else t=Typeface.createFromFile(f);if(t==null)t=Typeface.DEFAULT;}catch(Exception e){t=Typeface.DEFAULT;}cache.put(value,t);return t;}
 void invalidate(){cache.evictAll();}
 void show(Actions actions){show(actions,"");}
 private void show(Actions actions,String query){String needle=query.toLowerCase(Locale.ROOT);LinearLayout list=new LinearLayout(context);list.setOrientation(LinearLayout.VERTICAL);ScrollView scroll=new ScrollView(context);scroll.addView(list);
  AlertDialog dialog=new AlertDialog.Builder(context).setTitle("Font library").setView(scroll).setNegativeButton("Close",null).setNeutralButton("Search",(d,w)->{EditText input=new EditText(context);input.setText(query);new AlertDialog.Builder(context).setTitle("Find font family").setView(input).setNegativeButton("Cancel",null).setPositiveButton("Find",(di,which)->show(actions,input.getText().toString())).show();}).setPositiveButton("Import font",(d,w)->actions.importFont()).create();
  for(String system:new String[]{"sans-serif","serif","monospace"})if(system.contains(needle))row(list,system,system,()->{dialog.dismiss();actions.select(system);},null);
  File[] files=dir.listFiles();if(files!=null){Arrays.sort(files,Comparator.comparing(File::getName));for(File f:files)if(fontFile(f)){try{for(FontMetadata.Face face:FontMetadata.read(f)){String value=new FontRef(f.getName(),face.index(),"").encode();String title=face.family()+" · "+face.style()+" ("+face.weight()+")";if(!(title+" "+f.getName()).toLowerCase(Locale.ROOT).contains(needle))continue;if(face.index()>0&&Build.VERSION.SDK_INT<26){row(list,title+" · Android 8+ required",value,null,()->remove(f,actions,dialog));continue;}row(list,title,value,()->{dialog.dismiss();if(face.axes().isEmpty()||Build.VERSION.SDK_INT<26)actions.select(value);else variations(f,face,actions);},()->remove(f,actions,dialog));}}catch(IOException e){if(!f.getName().toLowerCase(Locale.ROOT).contains(needle))continue;row(list,f.getName()+" · unreadable metadata",f.getName(),()->{dialog.dismiss();actions.select(f.getName());},()->remove(f,actions,dialog));}}}
  dialog.show();
 }
 private void remove(File f,Actions actions,AlertDialog owner){new AlertDialog.Builder(context).setTitle("Remove font?").setMessage("Fonts used by the current document or undo history cannot be removed. Other saved documents may still reference this file.").setNegativeButton("Cancel",null).setPositiveButton("Remove",(d,w)->{if(actions.remove(f.getName())){invalidate();owner.dismiss();show(actions);}else Toast.makeText(context,"Font is in use or could not be removed",Toast.LENGTH_LONG).show();}).show();}
 private void row(LinearLayout list,String title,String value,Runnable select,Runnable remove){LinearLayout row=new LinearLayout(context);row.setGravity(android.view.Gravity.CENTER_VERTICAL);LinearLayout text=new LinearLayout(context);text.setOrientation(LinearLayout.VERTICAL);int padding=(int)(12*context.getResources().getDisplayMetrics().density);text.setPadding(padding,padding,padding,padding);TextView label=new TextView(context);label.setText(title);text.addView(label);TextView sample=new TextView(context);sample.setText("آزمایش قلم فارسی · WordPixel 123");sample.setTextSize(20);sample.setTypeface(typeface(value));text.addView(sample);row.addView(text,new LinearLayout.LayoutParams(0,-2,1));if(select!=null){text.setOnClickListener(v->select.run());text.setFocusable(true);}if(remove!=null){Button b=new Button(context);b.setText("Remove");b.setOnClickListener(v->remove.run());row.addView(b);}list.addView(row);}
 private void variations(File f,FontMetadata.Face face,Actions actions){LinearLayout form=new LinearLayout(context);form.setOrientation(LinearLayout.VERTICAL);ScrollView scroll=new ScrollView(context);scroll.addView(form);Map<FontMetadata.Axis,SeekBar> controls=new LinkedHashMap<>();TextView preview=new TextView(context);preview.setText("آزمایش قلم فارسی · WordPixel 123");preview.setTextSize(24);form.addView(preview);
  Runnable refresh=()->preview.setTypeface(typeface(reference(f,face,controls)));
  for(FontMetadata.Axis axis:face.axes()){TextView label=new TextView(context);SeekBar bar=new SeekBar(context);bar.setMax(1000);bar.setProgress(axis.max()==axis.min()?0:Math.round((axis.defaultValue()-axis.min())/(axis.max()-axis.min())*1000));controls.put(axis,bar);label.setText(axis.tag()+" · "+axis.defaultValue());form.addView(label);form.addView(bar);bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){refresh.run();}public void onProgressChanged(SeekBar b,int p,boolean user){label.setText(axis.tag()+" · "+axisValue(axis,b));}});}
  refresh.run();new AlertDialog.Builder(context).setTitle(face.family()+" · variations").setView(scroll).setNegativeButton("Cancel",null).setPositiveButton("Apply",(d,w)->actions.select(reference(f,face,controls))).show();
 }
 private static String axisValue(FontMetadata.Axis a,SeekBar b){return String.format(Locale.ROOT,"%.4f",a.min()+(a.max()-a.min())*b.getProgress()/1000f);}
 private static String reference(File f,FontMetadata.Face face,Map<FontMetadata.Axis,SeekBar> controls){StringJoiner axes=new StringJoiner(",");for(Map.Entry<FontMetadata.Axis,SeekBar> e:controls.entrySet())axes.add(e.getKey().tag()+"="+axisValue(e.getKey(),e.getValue()));return new FontRef(f.getName(),face.index(),axes.toString()).encode();}
}
