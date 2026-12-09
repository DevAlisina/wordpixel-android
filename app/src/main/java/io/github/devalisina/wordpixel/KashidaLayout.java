package io.github.devalisina.wordpixel;
import android.text.*;import android.text.style.MetricAffectingSpan;import io.github.devalisina.wordpixel.core.Kashida;import java.util.*;
/** Adds tatweel to measured display runs only, keeping reversible UTF-16 coordinates. */
final class KashidaLayout{
 private KashidaLayout(){}
 static final class Mapping{final Kashida.Projection projection;Mapping(Kashida.Projection p){projection=p;}}
 static Mapping mapping(CharSequence text){if(!(text instanceof Spanned))return null;Mapping[] m=((Spanned)text).getSpans(0,text.length(),Mapping.class);return m.length==0?null:m[0];}
 static int logical(Mapping m,int offset){return m==null?offset:m.projection.logical(offset);}
 static int display(Mapping m,int offset){return m==null?offset:m.projection.display(offset);}
 static SpannableString expand(SpannableString source,StaticLayout initial,TextPaint base){Map<Integer,Integer> insertions=new TreeMap<>();for(int line=0;line<initial.getLineCount()-1;line++){int a=initial.getLineStart(line),b=initial.getLineEnd(line);if(b<=a||source.charAt(b-1)=='\n'||source.charAt(b-1)=='\f'||initial.getParagraphDirection(line)>=0)continue;while(b>a&&Character.isWhitespace(source.charAt(b-1)))b--;int[] candidates=Kashida.candidates(source,a,b);if(candidates.length==0)continue;float extra=initial.getParagraphRight(line)-initial.getParagraphLeft(line)-initial.getLineMax(line)-2;if(extra<=1)continue;float budget=extra*.78f;for(int round=0;round<2&&budget>0;round++){for(int offset:candidates){TextPaint p=new TextPaint(base);for(MetricAffectingSpan span:source.getSpans(offset-1,offset,MetricAffectingSpan.class))span.updateMeasureState(p);float width=p.measureText("\u0640");if(width>0&&width<=budget){insertions.put(offset,insertions.getOrDefault(offset,0)+1);budget-=width;}}}}
  if(insertions.isEmpty())return source;Kashida.Projection projection=Kashida.project(source.toString(),insertions);SpannableString out=new SpannableString(projection.text);for(Object span:source.getSpans(0,source.length(),Object.class)){int a=source.getSpanStart(span),b=source.getSpanEnd(span);if(a<0||b<=a||span instanceof NoCopySpan)continue;out.setSpan(span,projection.display(a),projection.display(b),source.getSpanFlags(span));}out.setSpan(new Mapping(projection),0,out.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);return out;
 }
}
