package id.minilauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/** Imports local media without uploading it. All potentially expensive methods run off the UI thread. */
final class PageMediaImporter {
    private static final long MAX_BYTES=25L*1024*1024;
    private static final int MAX_SIDE=1280;
    private PageMediaImporter() {}
    static File copySource(Context context,Uri uri) throws IOException {
        File file=File.createTempFile("page-import-",".tmp",context.getCacheDir());
        try(InputStream in=context.getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(file)) {
            if(in==null)throw new IOException("File tidak dapat dibuka");
            byte[] bytes=new byte[32768];int n;long count=0;
            while((n=in.read(bytes))!=-1){count+=n;if(count>MAX_BYTES)throw new IOException("File melebihi 25 MB");out.write(bytes,0,n);}
            if(count==0)throw new IOException("File kosong");
            return file;
        } catch(IOException | RuntimeException e){file.delete();throw e;}
    }
    static int pageCount(File pdf) throws IOException {
        try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(pdf,ParcelFileDescriptor.MODE_READ_ONLY);PdfRenderer renderer=new PdfRenderer(fd)) {
            int count=renderer.getPageCount();if(count<=0)throw new IOException("PDF tidak memiliki halaman");return count;
        }
    }
    static String image(Context context,File file) throws IOException {
        BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
        BitmapFactory.decodeFile(file.getAbsolutePath(),bounds);
        if(bounds.outWidth<=0||bounds.outHeight<=0)throw new IOException("Format gambar tidak didukung");
        BitmapFactory.Options options=new BitmapFactory.Options();options.inSampleSize=1;
        while(Math.max(bounds.outWidth/options.inSampleSize,bounds.outHeight/options.inSampleSize)>MAX_SIDE*2)options.inSampleSize*=2;
        Bitmap original=BitmapFactory.decodeFile(file.getAbsolutePath(),options);
        if(original==null)throw new IOException("Gambar tidak dapat dibaca");
        Bitmap scaled=null,oriented=null;
        try {
            int orientation;
            try(FileInputStream in=new FileInputStream(file)){orientation=new android.media.ExifInterface(in).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,android.media.ExifInterface.ORIENTATION_NORMAL);}
            catch(IOException | RuntimeException e){orientation=android.media.ExifInterface.ORIENTATION_NORMAL;}
            android.graphics.Matrix matrix=new android.graphics.Matrix();
            switch(orientation) {
                case android.media.ExifInterface.ORIENTATION_FLIP_HORIZONTAL: matrix.setScale(-1,1);break;
                case android.media.ExifInterface.ORIENTATION_ROTATE_180: matrix.setRotate(180);break;
                case android.media.ExifInterface.ORIENTATION_FLIP_VERTICAL: matrix.setScale(1,-1);break;
                case android.media.ExifInterface.ORIENTATION_TRANSPOSE: matrix.setRotate(90);matrix.postScale(-1,1);break;
                case android.media.ExifInterface.ORIENTATION_ROTATE_90: matrix.setRotate(90);break;
                case android.media.ExifInterface.ORIENTATION_TRANSVERSE: matrix.setRotate(-90);matrix.postScale(-1,1);break;
                case android.media.ExifInterface.ORIENTATION_ROTATE_270: matrix.setRotate(-90);break;
                default: break;
            }
            oriented=matrix.isIdentity()?original:Bitmap.createBitmap(original,0,0,original.getWidth(),original.getHeight(),matrix,true);
            float factor=Math.min(1f,MAX_SIDE/(float)Math.max(oriented.getWidth(),oriented.getHeight()));
            scaled=factor<1?Bitmap.createScaledBitmap(oriented,Math.max(1,Math.round(oriented.getWidth()*factor)),Math.max(1,Math.round(oriented.getHeight()*factor)),true):oriented;
            return savePng(context,scaled);
        } finally {if(scaled!=null && scaled!=oriented)scaled.recycle();if(oriented!=null && oriented!=original)oriented.recycle();original.recycle();}
    }
    static String pdfPage(Context context,File file,int pageIndex) throws IOException {
        try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY);PdfRenderer renderer=new PdfRenderer(fd)) {
            if(pageIndex<0||pageIndex>=renderer.getPageCount())throw new IOException("Halaman PDF tidak tersedia");
            try(PdfRenderer.Page page=renderer.openPage(pageIndex)) {
                int pw=page.getWidth(),ph=page.getHeight();if(pw<=0||ph<=0)throw new IOException("Ukuran PDF tidak valid");
                float factor=MAX_SIDE/(float)Math.max(pw,ph);
                int w=Math.max(1,Math.round(pw*factor)),h=Math.max(1,Math.round(ph*factor));
                Bitmap bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
                try {new Canvas(bitmap).drawColor(Color.WHITE);page.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);return savePng(context,bitmap);}
                finally {bitmap.recycle();}
            }
        }
    }
    private static String savePng(Context context,Bitmap bitmap) throws IOException {
        String name="page-"+UUID.randomUUID()+".png";File file=new File(context.getFilesDir(),name);
        try(FileOutputStream out=new FileOutputStream(file)) {
            if(!bitmap.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException("Gambar tidak dapat disimpan");
            out.getFD().sync();return name;
        } catch(IOException | RuntimeException e){file.delete();throw e;}
    }
}
