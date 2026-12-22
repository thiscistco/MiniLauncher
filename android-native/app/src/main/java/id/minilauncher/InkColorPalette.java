package id.minilauncher;

import android.graphics.Color;

/** Warm-to-cool color matrix plus grayscale, inspired by the supplied reference. */
final class InkColorPalette {
    static final int ROWS=10,COLUMNS=19;
    private static final float[] SATURATION={.13f,.26f,.38f,.51f,.64f,.76f,.87f,.94f,1f,1f};
    private static final float[] VALUE={1f,1f,1f,1f,1f,.94f,.87f,.79f,.69f,.57f};
    private InkColorPalette() {}
    static int colorAt(int row,int column) {
        if(row<0||row>=ROWS||column<0||column>=COLUMNS)throw new IllegalArgumentException();
        if(column==COLUMNS-1) {
            int gray=Math.round(255f*(1f-row/9f));return Color.rgb(gray,gray,gray);
        }
        float hue=350f-350f*column/(COLUMNS-2);
        return Color.HSVToColor(new float[]{hue,SATURATION[row],VALUE[row]});
    }
}
