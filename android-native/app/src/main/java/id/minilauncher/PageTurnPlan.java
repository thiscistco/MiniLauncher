package id.minilauncher;

/** Contiguous group of dividers currently on the same side as the touched tab. */
final class PageTurnPlan {
    final int first,last,destination,side;
    PageTurnPlan(int selected,int touched,int count) {
        if(count<=0 || selected< -1 || selected>=count || touched<0 || touched>=count)
            throw new IllegalArgumentException("Invalid tab index");
        boolean back=touched<=selected;
        first=back?touched:selected+1;
        last=back?selected:touched;
        destination=back?touched-1:touched;
        side=back?-1:1;
    }
    boolean includes(int tab) {return tab>=first && tab<=last;}
}
