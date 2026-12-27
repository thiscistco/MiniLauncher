package id.minilauncher;

/** Seven dated columns on a left page, seventeen on its right continuation. */
final class AttendancePages {
    private AttendancePages() {}
    static int extendedMeetings(int meetings){return Math.min(60,(recapSpread(meetings)+1)*24);}
    static int recapSpread(int meetings){return (meetings+23)/24;}
    static int first(int spread,int side){return spread*24+(side==0?1:8);}
    static int last(int meetings,int spread,int side){return Math.min(meetings,spread*24+(side==0?7:24));}
}
