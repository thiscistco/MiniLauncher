package id.minilauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.TextView;
import java.io.File;
import java.io.InputStream;
import java.io.FileOutputStream;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Voice actions use the device's chosen recognizer/recorder; recordings are private to the app. */
final class NoteVoice {
    private final Context context;private final TextView status;private final BooleanSupplier closed;private final Supplier<String> audio;private final Consumer<String> setAudio;
    private TextToSpeech tts;private MediaPlayer player;private String temporary="";private boolean copying;
    NoteVoice(Context c,TextView s,BooleanSupplier closed,Supplier<String> audio,Consumer<String> setAudio){context=c;status=s;this.closed=closed;this.audio=audio;this.setAudio=setAudio;}
    static void delete(Context c,String name){if(name!=null&&name.matches("note-[A-Za-z0-9._-]+\\.audio"))new File(c.getFilesDir(),name).delete();}
    void speak(String title,String body){if(title.trim().isEmpty()&&body.trim().isEmpty()){status.setText("Catatan masih kosong.");return;}if(tts!=null){tts.stop();tts.shutdown();tts=null;}String text=title+". "+body;tts=new TextToSpeech(context,result->{if(closed.getAsBoolean()||tts==null)return;if(result!=TextToSpeech.SUCCESS){status.setText("Pembaca suara tidak tersedia.");return;}int language=tts.setLanguage(new Locale("id","ID"));if(language==TextToSpeech.LANG_MISSING_DATA||language==TextToSpeech.LANG_NOT_SUPPORTED){status.setText("Suara bahasa Indonesia tidak tersedia di perangkat.");return;}int chunk=Math.max(1,TextToSpeech.getMaxSpeechInputLength()-1);for(int i=0;i<text.length();){int end=Math.min(text.length(),i+chunk);if(end<text.length()&&Character.isHighSurrogate(text.charAt(end-1)))end--;tts.speak(text.substring(i,end),i==0?TextToSpeech.QUEUE_FLUSH:TextToSpeech.QUEUE_ADD,null,"note-"+i);i=end;}});}
    void menu(Consumer<String> dictated){String[] actions=audio.get().isEmpty()?new String[]{"Dikte menjadi teks","Rekam voice note"}:new String[]{"Dikte menjadi teks","Rekam ulang voice note","Putar voice note","Hapus voice note"};new AlertDialog.Builder(context).setTitle("Suara catatan").setItems(actions,(d,index)->{if(index==0)dictate(dictated);else if(index==1)record();else if(index==2)play();else{if(audio.get().equals(temporary)){delete(context,temporary);temporary="";}setAudio.accept("");status.setText("Voice note akan dihapus saat catatan disimpan.");}}).setNegativeButton("Batal",null).show();}
    private void dictate(Consumer<String> done){if(!(context instanceof MainActivity)){status.setText("Dikte tidak tersedia.");return;}Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,"id-ID").putExtra(RecognizerIntent.EXTRA_PROMPT,"Ucapkan teks untuk baris terpilih");((MainActivity)context).launchNoteVoice(i,(result,data)->{if(closed.getAsBoolean()||result!=Activity.RESULT_OK||data==null)return;java.util.ArrayList<String> values=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(values!=null&&!values.isEmpty())done.accept(values.get(0).replace('\n',' '));});}
    private void record(){if(!(context instanceof MainActivity)||copying){status.setText("Perekam belum siap.");return;}Intent intent=new Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION);((MainActivity)context).launchNoteVoice(intent,(result,data)->{if(closed.getAsBoolean()||result!=Activity.RESULT_OK)return;if(data==null||data.getData()==null||!"content".equals(data.getData().getScheme())){status.setText("Perekam tidak mengembalikan audio.");return;}Uri uri=data.getData();copying=true;status.setText("Menyimpan rekaman…");new Thread(()->{File output=null;String failure=null;try{output=File.createTempFile("note-", ".audio",context.getFilesDir());try(InputStream in=context.getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(output)){if(in==null)throw new java.io.IOException();byte[] b=new byte[8192];int n,total=0;while((n=in.read(b))!=-1){total+=n;if(total>20*1024*1024)throw new java.io.IOException();out.write(b,0,n);}if(total==0)throw new java.io.IOException();}}catch(Exception e){failure="Rekaman gagal disalin atau melebihi 20 MB.";if(output!=null)output.delete();output=null;}final File file=output;final String error=failure;((Activity)context).runOnUiThread(()->{copying=false;if(closed.getAsBoolean()){if(file!=null)file.delete();return;}if(error!=null){status.setText(error);return;}if(!temporary.isEmpty())delete(context,temporary);temporary=file.getName();setAudio.accept(temporary);status.setText("Voice note siap. Simpan catatan untuk menyertakannya.");});}).start();});}
    private void play(){String name=audio.get();if(!name.matches("note-[A-Za-z0-9._-]+\\.audio")){status.setText("Rekaman tidak tersedia.");return;}try{if(player!=null)player.release();player=new MediaPlayer();player.setDataSource(new File(context.getFilesDir(),name).getAbsolutePath());player.setOnCompletionListener(mp->{mp.release();if(player==mp)player=null;});player.prepare();player.start();status.setText("Memutar voice note.");}catch(Exception e){if(player!=null)player.release();player=null;status.setText("Rekaman tidak dapat diputar.");}}
    boolean isCopying(){return copying;}
    void close(){if(tts!=null){tts.stop();tts.shutdown();tts=null;}if(player!=null){player.release();player=null;}}
}
