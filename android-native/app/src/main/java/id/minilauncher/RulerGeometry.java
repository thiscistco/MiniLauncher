package id.minilauncher;

/** Geometry for a ruler and its drawing edge, in binder coordinates. */
final class RulerGeometry {
    static final float HALF_LENGTH=105f, HALF_WIDTH=12f;
    final float cx,cy,angle,halfLength;
    RulerGeometry(float cx,float cy,float angle){this(cx,cy,angle,HALF_LENGTH);}
    RulerGeometry(float cx,float cy,float angle,float halfLength){this.cx=cx;this.cy=cy;this.angle=angle;this.halfLength=Math.max(30f,Math.min(180f,halfLength));}
    float ux(){return (float)Math.cos(angle);}
    float uy(){return (float)Math.sin(angle);}
    boolean hit(float x,float y,float margin) {
        float dx=x-cx,dy=y-cy;
        return Math.abs(dx*ux()+dy*uy())<=halfLength+margin &&
                Math.abs(-dx*uy()+dy*ux())<=HALF_WIDTH+margin;
    }
    /** Project to the ruler's upper edge, clipped to both ruler and page grid. */
    float[] project(float x,float y,float left,float top,float right,float bottom) {
        float u=ux(),v=uy(),ex=cx+HALF_WIDTH*v,ey=cy-HALF_WIDTH*u;
        float[] range={-halfLength,halfLength};
        if(!clip(ex,u,left,right,range)||!clip(ey,v,top,bottom,range))return null;
        float t=Math.max(range[0],Math.min(range[1],(x-ex)*u+(y-ey)*v));
        return new float[]{ex+t*u,ey+t*v};
    }
    private static boolean clip(float origin,float direction,float min,float max,float[] range) {
        if(Math.abs(direction)<1e-6f)return origin>=min&&origin<=max;
        float a=(min-origin)/direction,b=(max-origin)/direction;
        range[0]=Math.max(range[0],Math.min(a,b));range[1]=Math.min(range[1],Math.max(a,b));
        return range[0]<=range[1];
    }
}
