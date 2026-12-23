package id.minilauncher;

import android.content.Context;
import android.graphics.Typeface;

/** Bundled, offline fonts; invalid saved choices fall back to the original. */
final class LauncherFonts {
    static final String[] NAMES={"Just Another Hand","Patrick Hand","Kalam","Indie Flower","Architects Daughter","Handlee","Shadows Into Light","Schoolbell"};
    private static final String[] FILES={"JustAnotherHand-Regular.ttf","PatrickHand-Regular.ttf","Kalam-Regular.ttf","IndieFlower-Regular.ttf","ArchitectsDaughter-Regular.ttf","Handlee-Regular.ttf","ShadowsIntoLight.ttf","Schoolbell-Regular.ttf"};
    private static final String KEY="launcher_font";
    static int selected(Context context) {
        try {
            int index=context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).getInt(KEY,0);
            return index>=0 && index<NAMES.length?index:0;
        } catch(ClassCastException ignored) {return 0;}
    }
    static String name(Context context){return NAMES[selected(context)];}
    static void save(Context context,int index){
        if(index<0 || index>=NAMES.length)throw new IllegalArgumentException("Unknown font");
        context.getSharedPreferences(BinderStateStore.PREFERENCES,Context.MODE_PRIVATE).edit().putInt(KEY,index).apply();
    }
    static Typeface load(Context context){return Typeface.createFromAsset(context.getAssets(),"fonts/"+FILES[selected(context)]);}
    private LauncherFonts(){}
}
