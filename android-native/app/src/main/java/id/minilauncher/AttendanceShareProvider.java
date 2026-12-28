package id.minilauncher;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;

/** Read-only, URI-granted access to short-lived attendance exports. */
public final class AttendanceShareProvider extends ContentProvider {
    static final long MAX_AGE_MS=24L*60*60*1000;
    static final String XLSX="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    @Override public boolean onCreate(){return true;}
    private File resolve(Uri uri) throws FileNotFoundException {
        if(getContext()==null||uri.getPathSegments().size()!=1)throw new FileNotFoundException();
        String name=uri.getLastPathSegment();if(name==null||!name.matches("(?:jurnal-)?[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(csv|xlsx|pdf)"))throw new FileNotFoundException();
        File file=new File(new File(getContext().getCacheDir(),"attendance-share"),name);if(!file.isFile()||System.currentTimeMillis()-file.lastModified()>MAX_AGE_MS)throw new FileNotFoundException();return file;
    }
    @Override public String getType(Uri uri){String name=uri.getLastPathSegment();if(name==null)return null;if(name.endsWith(".pdf"))return "application/pdf";if(name.endsWith(".xlsx"))return XLSX;if(name.endsWith(".csv"))return "text/csv";return null;}
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {if(!"r".equals(mode))throw new FileNotFoundException();return ParcelFileDescriptor.open(resolve(uri),ParcelFileDescriptor.MODE_READ_ONLY);}
    @Override public Cursor query(Uri uri,String[] projection,String selection,String[] selectionArgs,String order){try{File file=resolve(uri);String[] cols=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;MatrixCursor result=new MatrixCursor(cols);Object[] row=new Object[cols.length];String ext=file.getName().substring(file.getName().lastIndexOf('.'));for(int i=0;i<cols.length;i++){if(OpenableColumns.DISPLAY_NAME.equals(cols[i]))row[i]=(file.getName().startsWith("jurnal-")?"jurnal":"absen")+ext;else if(OpenableColumns.SIZE.equals(cols[i]))row[i]=file.length();}result.addRow(row);return result;}catch(FileNotFoundException e){return null;}}
    @Override public Uri insert(Uri uri,ContentValues values){throw new UnsupportedOperationException();}
    @Override public int update(Uri uri,ContentValues values,String selection,String[] args){throw new UnsupportedOperationException();}
    @Override public int delete(Uri uri,String selection,String[] args){throw new UnsupportedOperationException();}
}
