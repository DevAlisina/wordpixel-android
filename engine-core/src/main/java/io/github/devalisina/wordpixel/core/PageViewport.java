package io.github.devalisina.wordpixel.core;

/** Viewport-only zoom and pan in screen pixels; the document geometry never changes. */
public final class PageViewport {
 public static final float MIN_ZOOM=.6f, MAX_ZOOM=4f;
 private float width=1,height=1,documentWidth=1,documentHeight=1,padX,padY,zoom=1,scale=1,panX,panY;
 private boolean initialized;
 public void configure(float width,float height,float docWidth,float docHeight,float horizontalPadding,float verticalPadding){
  boolean preserve=initialized&&this.width!=width;
  float ax=preserve?logicalX(this.width/2):0,ay=preserve?logicalY(this.height/2):0;
  this.width=Math.max(1,width);this.height=Math.max(1,height);documentWidth=Math.max(1,docWidth);documentHeight=Math.max(1,docHeight);padX=Math.max(0,horizontalPadding);padY=Math.max(0,verticalPadding);recalculate();
  if(preserve){panX=baseX()+ax*scale-this.width/2;panY=padY+ay*scale-this.height/2;}
  initialized=true;setPan(panX,panY);
 }
 private void recalculate(){scale=Math.max(.05f,Math.max(1,width-2*padX)/documentWidth*zoom);}
 private static float clamp(float n,float low,float high){return Math.max(low,Math.min(high,n));}
 private float baseX(){return Math.max(padX,(width-documentWidth*scale)/2);}
 public float originX(){return baseX()-panX;}
 public float originY(){return padY-panY;}
 public float scale(){return scale;}
 public float zoom(){return zoom;}
 public float panX(){return panX;}
 public float panY(){return panY;}
 public float maxX(){return Math.max(0,documentWidth*scale+2*padX-width);}
 public float maxY(){return Math.max(0,documentHeight*scale+2*padY-height);}
 public float logicalX(float screen){return (screen-originX())/scale;}
 public float logicalY(float screen){return (screen-originY())/scale;}
 public void setPan(float x,float y){panX=clamp(x,0,maxX());panY=clamp(y,0,maxY());}
 public void panBy(float dx,float dy){setPan(panX+dx,panY+dy);}
 /** Keeps the logical location at the old gesture centroid under the new centroid. */
 public void zoomAt(float factor,float oldX,float oldY,float newX,float newY){
  if(!Float.isFinite(factor)||factor<=0)return;
  float x=logicalX(oldX),y=logicalY(oldY);zoom=clamp(zoom*factor,MIN_ZOOM,MAX_ZOOM);recalculate();
  setPan(baseX()+x*scale-newX,padY+y*scale-newY);
 }
}
