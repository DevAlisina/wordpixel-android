package io.github.devalisina.wordpixel;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Small, density-independent line icons drawn without a bundled icon font. */
final class RibbonIcon extends Drawable {
 private final String name;private final int color;private final int size;
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private Canvas c;
 RibbonIcon(String name,int color,int size){this.name=name;this.color=color;this.size=size;}
 @Override public int getIntrinsicWidth(){return size;}@Override public int getIntrinsicHeight(){return size;}
 @Override public void setAlpha(int a){p.setAlpha(a);invalidateSelf();}
 @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);invalidateSelf();}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 private void line(float x,float y,float xx,float yy){c.drawLine(x,y,xx,yy,p);}
 private void path(float... xy){Path q=new Path();q.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)q.lineTo(xy[i],xy[i+1]);c.drawPath(q,p);}
 private void rect(float x,float y,float r,float b){c.drawRect(x,y,r,b,p);}
 private void circle(float x,float y,float r){c.drawCircle(x,y,r,p);}
 private void glyph(String text,float x,float y,float sp,int style){p.setStyle(Paint.Style.FILL);p.setTypeface(Typeface.create("sans-serif",style));p.setTextSize(sp);p.setTextAlign(Paint.Align.CENTER);c.drawText(text,x,y,p);p.setStyle(Paint.Style.STROKE);}
 private void dot(float x,float y){p.setStyle(Paint.Style.FILL);circle(x,y,1.25f);p.setStyle(Paint.Style.STROKE);}
 @Override public void draw(Canvas canvas){c=canvas;Rect b=getBounds();c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
  switch(name){
   case "documents":path(5,3,14,3,19,8,19,21,5,21,5,3);path(14,3,14,8,19,8);line(8,12,16,12);line(8,16,16,16);break;
   case "save":path(3,3,18,3,21,6,21,21,3,21,3,3);rect(7,3,16,9);rect(7,14,17,21);break;
   case "undo":case "redo":if(name.equals("redo")){c.translate(24,0);c.scale(-1,1);}path(8,4,3,9,8,14);Path arc=new Path();arc.moveTo(3,9);arc.lineTo(14,9);arc.cubicTo(23,9,23,20,13,20);c.drawPath(arc,p);break;
   case "more":dot(5,12);dot(12,12);dot(19,12);break;
   case "down":path(6,9,12,15,18,9);break;case "up":path(6,15,12,9,18,15);break;
   case "bold":glyph("B",12,18,20,Typeface.BOLD);break;
   case "italic":glyph("I",12,18,20,Typeface.ITALIC);break;
   case "underline":glyph("U",12,16,18,Typeface.NORMAL);line(5,20,19,20);break;
   case "strike":glyph("S",12,18,18,Typeface.NORMAL);line(3,12,21,12);break;
   case "super":glyph("x",9,18,18,0);glyph("2",19,10,10,0);break;
   case "sub":glyph("x",9,16,18,0);glyph("2",19,21,10,0);break;
   case "grow":case "shrink":glyph("A",9,18,17,0);path(15,name.equals("grow")?9:5,19,name.equals("grow")?5:9,23,name.equals("grow")?9:5);break;
   case "color":glyph("A",12,16,18,0);p.setStrokeWidth(3);line(4,20,20,20);break;
   case "highlight":path(5,16,15,6,20,11,10,21,5,16);line(13,8,18,13);p.setStrokeWidth(3);line(3,22,14,22);break;
   case "clear":glyph("A",9,15,16,0);path(12,17,18,11,23,16,17,22,12,17);break;
   case "left":case "center":case "right":case "justify":for(int i=0;i<4;i++){float y=5+i*5;float len=i%2==0||name.equals("justify")?18:12;float x=name.equals("right")?21-len:name.equals("center")?(24-len)/2:3;line(x,y,x+len,y);}break;
   case "bullet":case "number":for(int i=0;i<3;i++){float y=5+i*7;if(name.equals("bullet"))dot(4,y);else glyph(Integer.toString(i+1),4,y+3,8,0);line(9,y,21,y);}break;
   case "indent":path(3,8,7,12,3,16);line(10,5,21,5);line(10,12,21,12);line(10,19,21,19);break;
   case "spacing":path(5,3,2,6,5,9);path(5,15,2,18,5,21);line(2,6,2,18);line(9,5,21,5);line(9,12,21,12);line(9,19,21,19);break;
   case "rtl":case "ltr":glyph("¶",15,18,18,0);if(name.equals("ltr"))path(3,5,7,9,3,13);else path(7,5,3,9,7,13);break;
   case "image":rect(3,4,21,20);circle(16,8,2);path(3,17,9,10,13,15,16,12,21,18);break;
   case "table":rect(3,4,21,20);line(3,10,21,10);line(3,15,21,15);line(9,4,9,20);line(15,4,15,20);break;
   case "shape":rect(3,3,14,14);circle(16,16,6);break;
   case "textbox":rect(3,4,21,20);glyph("T",12,17,15,0);break;
   case "break":path(5,3,19,3,19,9,5,9,5,3);path(5,15,19,15,19,21,5,21,5,15);line(2,12,22,12);break;
   case "note":glyph("1",7,11,10,0);line(11,7,21,7);line(3,15,21,15);line(3,20,17,20);break;
   case "object":rect(5,5,19,19);rect(2,2,7,7);rect(17,17,22,22);break;
   case "paper":path(5,3,15,3,19,7,19,21,5,21,5,3);path(15,3,15,7,19,7);break;
   case "margins":rect(4,3,20,21);p.setPathEffect(new DashPathEffect(new float[]{2,2},0));rect(7,6,17,18);p.setPathEffect(null);break;
   case "binding":rect(4,3,20,21);line(8,3,8,21);line(2,7,6,7);line(2,12,6,12);line(2,17,6,17);break;
   case "columns":rect(3,3,21,21);line(12,3,12,21);for(int y=7;y<=17;y+=5){line(5,y,10,y);line(14,y,19,y);}break;
   case "header":case "footer":rect(4,3,20,21);p.setStyle(Paint.Style.FILL);c.drawRect(6,name.equals("header")?5:16,18,name.equals("header")?8:19,p);p.setStyle(Paint.Style.STROKE);break;
   case "pagenum":rect(4,3,20,21);glyph("#",12,17,16,0);break;
   case "find":circle(10,10,6);line(15,15,21,21);break;
   case "selectall":p.setPathEffect(new DashPathEffect(new float[]{2,2},0));rect(3,3,21,21);p.setPathEffect(null);glyph("A",12,17,15,0);break;
   case "cut":circle(5,6,3);circle(5,18,3);line(8,8,21,20);line(8,16,21,4);break;
   case "copy":rect(7,7,21,21);path(3,17,3,3,17,3);break;
   case "paste":rect(5,5,19,21);rect(9,2,15,7);line(8,12,16,12);line(8,16,16,16);break;
   case "phone":rect(6,2,18,22);line(10,19,14,19);break;
   case "zoomplus":case "zoomminus":circle(10,10,6);line(15,15,21,21);line(7,10,13,10);if(name.equals("zoomplus"))line(10,7,10,13);break;
   default:dot(5,12);dot(12,12);dot(19,12);
  }c.restore();c=null;
 }
}
