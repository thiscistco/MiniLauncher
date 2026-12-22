package id.minilauncher;

import com.google.android.gms.tasks.Task;
import com.google.mlkit.common.MlKitException;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.common.model.RemoteModelManager;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizer;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions;
import com.google.mlkit.vision.digitalink.recognition.Ink;
import com.google.mlkit.vision.digitalink.recognition.RecognitionResult;

/** Indonesian recognition runs locally; model download must be explicitly requested. */
final class HandwritingRecognizer implements AutoCloseable {
    private final DigitalInkRecognitionModel model;
    private final DigitalInkRecognizer recognizer;
    private final RemoteModelManager models;

    HandwritingRecognizer() throws MlKitException {
        DigitalInkRecognitionModelIdentifier id=DigitalInkRecognitionModelIdentifier.fromLanguageTag("id");
        if(id==null) throw new IllegalStateException("Model bahasa Indonesia tidak tersedia");
        model=DigitalInkRecognitionModel.builder(id).build();
        models=RemoteModelManager.getInstance();
        recognizer=DigitalInkRecognition.getClient(DigitalInkRecognizerOptions.builder(model).build());
    }
    Task<Boolean> isDownloaded() { return models.isModelDownloaded(model); }
    Task<Void> download() { return models.download(model,new DownloadConditions.Builder().build()); }
    Task<RecognitionResult> recognize(Ink ink) { return recognizer.recognize(ink); }
    @Override public void close() { recognizer.close(); }
}
