package io.github.devalisina.wordpixel;
import android.graphics.*;import android.text.*;import io.github.devalisina.wordpixel.core.*;import java.util.*;
/** Global layout adapter. Virtual lines allow tables to flow at safe row boundaries without modifying source offsets. */
final class ParagraphLayout {
 interface Measure{StaticLayout measure(TreeDocument.Paragraph p,boolean last);}
 interface Overlay{void draw(Canvas c,StaticLayout local);}
 interface TableGeometry{int[] rowBreaks(Paint p);int tableHeight(Paint p);int tableWidth(Paint p);CellHit cellAt(Paint p,float x,float y);}
 record CellHit(int row,int column,RectF bounds){}
 record TableHit(int offset,int row,int column,RectF bounds){}
 private record Part(StaticLayout layout,int offset,int y,int height,int first,int last){}
 private record Line(Part part,int nativeLine,int top,int bottom,boolean lastFragment){}
 private final List<Part> parts=new ArrayList<>();private final List<Line> lines=new ArrayList<>();private final int length;
 ParagraphLayout(RichDocument doc,Measure measure){List<TreeDocument.Paragraph> paragraphs=TreeDocument.from(doc,null).section.paragraphs();int offset=0,y=0;int available=Math.max(1,(doc.sheet.height()-doc.sheet.top()-doc.sheet.bottom())/15);ListSpec.Counter counter=new ListSpec.Counter();
  for(int i=0;i<paragraphs.size();i++){TreeDocument.Paragraph p=paragraphs.get(i);boolean last=i==paragraphs.size()-1;List<RichDocument.Mark> local=new ArrayList<>(p.marks());RichDocument.Mark list=null;for(RichDocument.Mark m:local)if(m.kind().equals("list")){list=m;break;}if(list==null)counter.reset();else try{local.add(new RichDocument.Mark(list.start(),list.end(),"listLabel",counter.next(ListSpec.decode(list.value()))));p=new TreeDocument.Paragraph(p.text(),local);}catch(IllegalArgumentException ignored){}
   StaticLayout l=measure.measure(p,last);int n=l.getLineCount();if(!last&&p.text().endsWith("\n")&&n>1&&l.getLineStart(n-1)==p.text().length())n--;n=Math.max(1,n);int height=l.getLineBottom(n-1);Part part=new Part(l,offset,y,height,lines.size(),n);parts.add(part);
   for(int line=0;line<n;line++){int top=l.getLineTop(line),bottom=l.getLineBottom(line);List<Integer> cuts=new ArrayList<>();if(l.getText() instanceof Spanned){Spanned sp=(Spanned)l.getText();TableGeometry[] tables=sp.getSpans(l.getLineStart(line),l.getLineEnd(line),TableGeometry.class);List<TableGeometry> actual=new ArrayList<>();for(TableGeometry obj:tables)if(obj.tableHeight(l.getPaint())>0)actual.add(obj);if(actual.size()==1){TableGeometry table=actual.get(0);int origin=l.getLineBaseline(line)-table.tableHeight(l.getPaint());for(int cut:table.rowBreaks(l.getPaint()))if(origin+cut>top&&origin+cut<bottom)cuts.add(origin+cut);}}
    int cursor=top;for(int cut:cuts){if(cut<=cursor)continue;while(cut-cursor>available){lines.add(new Line(part,line,y+cursor,y+cursor+available,false));cursor+=available;}lines.add(new Line(part,line,y+cursor,y+cut,false));cursor=cut;}if(!cuts.isEmpty()||bottom-top>available){while(bottom-cursor>available){lines.add(new Line(part,line,y+cursor,y+cursor+available,false));cursor+=available;}}lines.add(new Line(part,line,y+cursor,y+bottom,true));
   }offset+=p.text().length();y+=height;
  }length=offset;
 }
 private Line line(int i){return lines.get(Math.max(0,Math.min(lines.size()-1,i)));}
 private Part byOffset(int offset){int lo=0,hi=parts.size()-1;while(lo<hi){int mid=(lo+hi+1)/2;if(parts.get(mid).offset<=offset)lo=mid;else hi=mid-1;}return parts.get(lo);}
 int getLineCount(){return lines.size();}
 int getLineStart(int index){Line l=line(index);return l.part.offset+l.part.layout.getLineStart(l.nativeLine);}
 int getLineEnd(int index){Line l=line(index);return l.part.offset+l.part.layout.getLineEnd(l.nativeLine);}
 int getLineTop(int index){return index==lines.size()?line(index-1).bottom:line(index).top;}
 int getLineBottom(int index){return line(index).bottom;}
 boolean lastFragment(int index){return line(index).lastFragment;}
 boolean continuation(int index){return index>0&&!line(index-1).lastFragment;}
 int getLineForOffset(int offset){Part p=byOffset(Math.max(0,Math.min(length,offset)));int target=Math.min(p.last-1,p.layout.getLineForOffset(Math.max(0,Math.min(p.layout.getText().length(),offset-p.offset))));int lo=p.first,hi=lines.size()-1;while(lo<hi){int mid=(lo+hi)/2;Line l=line(mid);if(l.part.offset<p.offset||l.part==p&&l.nativeLine<target)lo=mid+1;else hi=mid;}return lo;}
 int getLineForVertical(int y){int lo=0,hi=lines.size()-1;while(lo<hi){int mid=(lo+hi+1)/2;if(line(mid).top<=y)lo=mid;else hi=mid-1;}return lo;}
 int getOffsetForHorizontal(int index,float x){Line l=line(index);return l.part.offset+l.part.layout.getOffsetForHorizontal(l.nativeLine,x);}
 float getPrimaryHorizontal(int offset){Part p=byOffset(offset);return p.layout.getPrimaryHorizontal(Math.max(0,Math.min(p.layout.getText().length(),offset-p.offset)));}
 void getSelectionPath(int a,int b,Path out){if(a>=b)return;int i=Collections.binarySearch(parts,byOffset(a),Comparator.comparingInt(Part::offset));for(;i>=0&&i<parts.size();i++){Part p=parts.get(i);if(p.offset>=b)break;int start=Math.max(0,a-p.offset),end=Math.min(p.layout.getText().length(),b-p.offset);if(start<end){Path path=new Path();p.layout.getSelectionPath(start,end,path);path.offset(0,p.y);out.addPath(path);}}}
 TableHit tableHit(int index,float x,float y){Line l=line(index);StaticLayout layout=l.part.layout;if(!(layout.getText() instanceof Spanned))return null;Spanned text=(Spanned)layout.getText();for(TableGeometry table:text.getSpans(layout.getLineStart(l.nativeLine),layout.getLineEnd(l.nativeLine),TableGeometry.class)){int st=text.getSpanStart(table),en=text.getSpanEnd(table);if(st<0||en<=st)continue;float left=Math.min(layout.getPrimaryHorizontal(st),layout.getPrimaryHorizontal(en));int width=table.tableWidth(layout.getPaint());if(layout.getLineForOffset(en)!=l.nativeLine)left=layout.getParagraphDirection(l.nativeLine)<0?layout.getPrimaryHorizontal(st)-width:layout.getPrimaryHorizontal(st);float top=l.part.y+layout.getLineBaseline(l.nativeLine)-table.tableHeight(layout.getPaint());CellHit hit=table.cellAt(layout.getPaint(),x-left,y-top);if(hit!=null){RectF rect=new RectF(hit.bounds);rect.offset(left,top);return new TableHit(l.part.offset+st,hit.row,hit.column,rect);}}return null;}
 FloatingLayout.Hit graphicHit(int index,float x,float y){Line l=line(index);StaticLayout p=l.part.layout;if(!(p.getText() instanceof Spanned))return null;FloatingLayout.Hit hit=FloatingLayout.hit(p,(Spanned)p.getText(),p.getPaint(),x,y-l.part.y);if(hit==null)return null;RectF bounds=new RectF(hit.bounds());bounds.offset(0,l.part.y);return new FloatingLayout.Hit(l.part.offset+hit.offset(),bounds);}
 void draw(Canvas canvas,Overlay overlay){Rect clip=canvas.getClipBounds();Part first=line(getLineForVertical(clip.top)).part;int index=Collections.binarySearch(parts,first,Comparator.comparingInt(Part::first));for(int i=Math.max(0,index);i<parts.size();i++){Part p=parts.get(i);if(p.y>=clip.bottom)break;canvas.save();canvas.translate(0,p.y);canvas.clipRect(0,0,p.layout.getWidth(),p.height);if(p.layout.getText() instanceof Spanned)FloatingLayout.draw(canvas,p.layout,(Spanned)p.layout.getText(),p.layout.getPaint(),true);p.layout.draw(canvas);if(p.layout.getText() instanceof Spanned)FloatingLayout.draw(canvas,p.layout,(Spanned)p.layout.getText(),p.layout.getPaint(),false);overlay.draw(canvas,p.layout);canvas.restore();}}
}
