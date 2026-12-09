package io.github.devalisina.wordpixel;
import android.graphics.*;import android.text.StaticLayout;import io.github.devalisina.wordpixel.core.*;import java.util.*;
/** Multi-section print document; each page retains its own physical dimensions. */
final class PrintLayout{
 interface Selection{int start();int end();boolean focused();}
 interface Measure{StaticLayout measure(TreeDocument.Paragraph paragraph,RichDocument source,boolean last);}
 private record Page(SectionPrintLayout section,int local,int start,int end){}
 final List<Pagination.Slice> pages=new ArrayList<>();private final List<Page> physical=new ArrayList<>();final int w;private final int[] pageTops;
 PrintLayout(RichDocument doc,Measure measure,ParagraphLayout.Overlay overlay,Selection selection){int maximum=1;for(Sections.Part part:Sections.split(doc)){RichDocument local=part.document();int offset=part.start(),length=local.text.length();Selection relative=new Selection(){public int start(){return Math.max(0,Math.min(length,selection.start()-offset));}public int end(){return Math.max(0,Math.min(length,selection.end()-offset));}public boolean focused(){return selection.focused()&&selection.start()>=offset&&selection.start()<=part.end();}};SectionPrintLayout section=new SectionPrintLayout(local,(p,last)->measure.measure(p,local,last),overlay,relative,pages.size());maximum=Math.max(maximum,section.w);for(int i=0;i<section.pages.size();i++){pages.add(section.pages.get(i));physical.add(new Page(section,i,offset,part.end()));}}w=maximum;pageTops=new int[physical.size()+1];for(int i=0;i<physical.size();i++)pageTops[i+1]=pageTops[i]+height(i);}
 RichDocument.Sheet sheet(int page){return physical.get(page).section.doc.sheet;}
 int sectionStart(int page){return physical.get(page).start;}
 int width(int page){return physical.get(page).section.w;}
 int height(int page){return physical.get(page).section.h;}
 int top(int page,int gap){return pageTops[page]+page*gap;}
 int totalHeight(int gap){return top(physical.size(),gap);}
 int pageAt(float y,int gap){int lo=0,hi=physical.size()-1;while(lo<hi){int mid=(lo+hi+1)/2;if(top(mid,gap)<=y)lo=mid;else hi=mid-1;}return lo;}
 void draw(Canvas c,int index,boolean selection){Page p=physical.get(index);p.section.draw(c,p.local,selection);}
 void highlight(Canvas c,int page,List<DocumentSearch.Match> matches,Paint paint){Page p=physical.get(page);for(DocumentSearch.Match m:matches){int a=Math.max(m.start(),p.start),b=Math.min(m.end(),p.end);if(a<b)p.section.highlight(c,p.local,a-p.start,b-p.start,paint);}}
 int[] pageRange(int index){Page p=physical.get(index);int[] r=p.section.range(p.local);return new int[]{p.start+r[0],p.start+r[1]};}
 RectF rangeBounds(int index,int start,int end){Page p=physical.get(index);return p.section.rangeBounds(p.local,start-p.start,end-p.start);}
 record Caret(int page,RectF bounds){}
 Caret caret(int offset){for(int i=0;i<physical.size();i++){Page p=physical.get(i);if(offset<p.start||offset>p.end)continue;RectF bounds=p.section.caret(p.local,offset-p.start);if(bounds!=null)return new Caret(i,bounds);}return null;}
 int hit(int index,float x,float y){Page p=physical.get(index);return p.start+p.section.hit(p.local,x,y);}
 FloatingLayout.Hit graphicHit(int index,float x,float y){Page p=physical.get(index);FloatingLayout.Hit hit=p.section.graphicHit(p.local,x,y);return hit==null?null:new FloatingLayout.Hit(p.start+hit.offset(),hit.bounds());}
 ParagraphLayout.TableHit tableHit(int index,float x,float y){Page p=physical.get(index);ParagraphLayout.TableHit hit=p.section.tableHit(p.local,x,y);return hit==null?null:new ParagraphLayout.TableHit(p.start+hit.offset(),hit.row(),hit.column(),hit.bounds());}
}
