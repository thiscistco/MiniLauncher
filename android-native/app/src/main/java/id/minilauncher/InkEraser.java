package id.minilauncher;

import java.util.ArrayList;
import java.util.List;

/** Subtract a circular eraser from stroke centerlines, preserving their style and remaining pieces. */
final class InkEraser {
    private InkEraser() {}
    static List<PageInkStore.Stroke> erase(List<PageInkStore.Stroke> input,float x,float y,float radius) {
        List<PageInkStore.Stroke> output=new ArrayList<>();
        for(PageInkStore.Stroke stroke:input) {
            if(stroke.points.isEmpty())continue;
            float actualRadius=radius+(stroke.tool==2?3.5f:stroke.tool==0?.6f:1f);
            float r2=actualRadius*actualRadius;
            if(stroke.points.size()==1) {
                PageInkStore.Point p=stroke.points.get(0);
                if(distance2(p.x,p.y,x,y)>r2)output.add(stroke);
                continue;
            }
            PageInkStore.Stroke part=null;
            for(int i=1;i<stroke.points.size();i++) {
                PageInkStore.Point a=stroke.points.get(i-1),b=stroke.points.get(i);
                double dx=b.x-a.x,dy=b.y-a.y,fx=a.x-x,fy=a.y-y;
                double aa=dx*dx+dy*dy, bb=2*(fx*dx+fy*dy), cc=fx*fx+fy*fy-r2;
                if(aa<1e-12) {
                    if(cc>0){if(part==null)part=new PageInkStore.Stroke(stroke.tool,stroke.color);append(part,a);}
                    else {if(part!=null){output.add(part);part=null;}}
                    continue;
                }
                double disc=bb*bb-4*aa*cc;
                if(disc<=0) {
                    if(cc>=0){if(part==null)part=new PageInkStore.Stroke(stroke.tool,stroke.color);append(part,a);append(part,b);}
                    else {if(part!=null){output.add(part);part=null;}}
                    continue;
                }
                double root=Math.sqrt(disc),lo=Math.max(0,(-bb-root)/(2*aa)),hi=Math.min(1,(-bb+root)/(2*aa));
                if(lo>=hi) {
                    if(part==null)part=new PageInkStore.Stroke(stroke.tool,stroke.color);append(part,a);append(part,b);continue;
                }
                if(lo>0) {
                    if(part==null)part=new PageInkStore.Stroke(stroke.tool,stroke.color);
                    append(part,a);append(part,interpolate(a,b,lo));
                }
                if(part!=null){output.add(part);part=null;}
                if(hi<1) {
                    part=new PageInkStore.Stroke(stroke.tool,stroke.color);
                    append(part,interpolate(a,b,hi));append(part,b);
                }
            }
            if(part!=null)output.add(part);
        }
        return output;
    }
    private static double distance2(float x,float y,float cx,float cy){double dx=x-cx,dy=y-cy;return dx*dx+dy*dy;}
    private static PageInkStore.Point interpolate(PageInkStore.Point a,PageInkStore.Point b,double t){
        return new PageInkStore.Point((float)(a.x+(b.x-a.x)*t),(float)(a.y+(b.y-a.y)*t));
    }
    private static void append(PageInkStore.Stroke s,PageInkStore.Point p) {
        if(s.points.isEmpty()){s.points.add(p);return;}
        PageInkStore.Point last=s.points.get(s.points.size()-1);
        if(distance2(last.x,last.y,p.x,p.y)>1e-8)s.points.add(p);
    }
}
