package id.minilauncher;

import java.util.ArrayList;
import java.util.List;

/** Two-dimensional reflection across a crease, with the spine pinned. */
final class PageCurl {
    static final class Point {
        final float x,y;
        Point(float x,float y){this.x=x;this.y=y;}
    }
    final float nx,ny,distance;
    final List<Point> front,back;
    PageCurl(float width,float height,float startX,float startY,float x,float y,float hinge) {
        float dx=startX-x,dy=startY-y,length=(float)Math.hypot(dx,dy);
        List<Point> corners=new ArrayList<>();
        corners.add(new Point(0,0));corners.add(new Point(width,0));
        corners.add(new Point(width,height));corners.add(new Point(0,height));
        if(length<.01f){nx=1;ny=0;distance=width+1;front=corners;back=new ArrayList<>();return;}
        nx=dx/length;ny=dy/length;
        float midX=(startX+x)/2,midY=(startY+y)/2;
        distance=Math.max(nx*midX+ny*midY,Math.max(0,nx*hinge)+Math.max(0,ny*height)+.01f);
        front=clip(corners,nx,ny,distance,false);
        back=clip(corners,nx,ny,distance,true);
    }
    Point reflect(Point p) {
        float k=2*(distance-nx*p.x-ny*p.y);
        return new Point(p.x+k*nx,p.y+k*ny);
    }
    private static List<Point> clip(List<Point> points,float nx,float ny,float distance,boolean positive) {
        List<Point> out=new ArrayList<>();
        for(int i=0;i<points.size();i++) {
            Point a=points.get(i),b=points.get((i+1)%points.size());
            float da=(a.x*nx+a.y*ny-distance)*(positive?1:-1);
            float db=(b.x*nx+b.y*ny-distance)*(positive?1:-1);
            if(da>=0)out.add(a);
            if((da<0&&db>0)||(da>0&&db<0)) {
                float t=da/(da-db);out.add(new Point(a.x+(b.x-a.x)*t,a.y+(b.y-a.y)*t));
            }
        }
        return out;
    }
}
