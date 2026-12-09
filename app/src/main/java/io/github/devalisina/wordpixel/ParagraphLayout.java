package io.github.devalisina.wordpixel;
import android.graphics.*;
import android.text.StaticLayout;
import io.github.devalisina.wordpixel.core.*;
import java.util.*;
/** Global coordinate adapter over independently measured paragraphs. */
final class ParagraphLayout {
 interface Measure{StaticLayout measure(TreeDocument.Paragraph p,boolean last);}
 interface Overlay{void draw(Canvas c,StaticLayout local);}
 private record Part(StaticLayout layout,int offset,int y,int first,int count){}
 private final List<Part> parts=new ArrayList<>();
 private final int lines,length;
 ParagraphLayout(RichDocument doc,Measure measure){List<TreeDocument.Paragraph> paragraphs=TreeDocument.from(doc,null).section.paragraphs();int offset=0,y=0,line=0;ListSpec.Counter counter=new ListSpec.Counter();for(int i=0;i<paragraphs.size();i++){TreeDocument.Paragraph p=paragraphs.get(i);boolean last=i==paragraphs.size()-1;List<RichDocument.Mark> local=new ArrayList<>(p.marks());RichDocument.Mark list=null;for(RichDocument.Mark m:local)if(m.kind().equals("list")){list=m;break;}if(list==null)counter.reset();else try{String label=counter.next(ListSpec.decode(list.value()));local.add(new RichDocument.Mark(list.start(),list.end(),"listLabel",label));p=new TreeDocument.Paragraph(p.text(),local);}catch(IllegalArgumentException ignored){}StaticLayout l=measure.measure(p,last);int n=l.getLineCount();if(!last&&p.text().endsWith("\n")&&n>1&&l.getLineStart(n-1)==p.text().length())n--;n=Math.max(1,n);parts.add(new Part(l,offset,y,line,n));line+=n;offset+=p.text().length();y+=l.getLineBottom(n-1);}lines=line;length=offset;}
 private Part byLine(int line){int lo=0,hi=parts.size()-1;while(lo<hi){int mid=(lo+hi+1)/2;if(parts.get(mid).first<=line)lo=mid;else hi=mid-1;}return parts.get(lo);}
 private Part byOffset(int offset){int lo=0,hi=parts.size()-1;while(lo<hi){int mid=(lo+hi+1)/2;if(parts.get(mid).offset<=offset)lo=mid;else hi=mid-1;}return parts.get(lo);}
 private Part byY(int y){int lo=0,hi=parts.size()-1;while(lo<hi){int mid=(lo+hi+1)/2;if(parts.get(mid).y<=y)lo=mid;else hi=mid-1;}return parts.get(lo);}
 int getLineCount(){return lines;}
 int getLineStart(int line){Part p=byLine(line);return p.offset+p.layout.getLineStart(line-p.first);}
 int getLineEnd(int line){Part p=byLine(line);return p.offset+p.layout.getLineEnd(line-p.first);}
 int getLineTop(int line){if(line==lines){Part p=parts.get(parts.size()-1);return p.y+p.layout.getLineBottom(p.count-1);}Part p=byLine(line);return p.y+p.layout.getLineTop(line-p.first);}
 int getLineBottom(int line){Part p=byLine(line);return p.y+p.layout.getLineBottom(line-p.first);}
 int getLineForOffset(int offset){Part p=byOffset(Math.max(0,Math.min(length,offset)));return p.first+Math.min(p.count-1,p.layout.getLineForOffset(Math.max(0,offset-p.offset)));}
 int getLineForVertical(int y){Part p=byY(y);return p.first+Math.min(p.count-1,p.layout.getLineForVertical(y-p.y));}
 int getOffsetForHorizontal(int line,float x){Part p=byLine(line);return p.offset+p.layout.getOffsetForHorizontal(line-p.first,x);}
 float getPrimaryHorizontal(int offset){Part p=byOffset(offset);return p.layout.getPrimaryHorizontal(offset-p.offset);}
 void getSelectionPath(int a,int b,Path out){if(a>=b)return;int index=Collections.binarySearch(parts,byOffset(a),Comparator.comparingInt(Part::offset));for(int i=Math.max(0,index);i<parts.size();i++){Part p=parts.get(i);if(p.offset>=b)break;int start=Math.max(0,a-p.offset),end=Math.min(p.layout.getText().length(),b-p.offset);if(start<end){Path path=new Path();p.layout.getSelectionPath(start,end,path);path.offset(0,p.y);out.addPath(path);}}}
 void draw(Canvas canvas,Overlay overlay){Rect clip=canvas.getClipBounds();Part first=byY(clip.top);int index=Collections.binarySearch(parts,first,Comparator.comparingInt(Part::first));for(int i=Math.max(0,index);i<parts.size();i++){Part p=parts.get(i);if(p.y>=clip.bottom)break;canvas.save();canvas.translate(0,p.y);canvas.clipRect(0,0,p.layout.getWidth(),p.layout.getLineBottom(p.count-1));p.layout.draw(canvas);overlay.draw(canvas,p.layout);canvas.restore();}}
}
