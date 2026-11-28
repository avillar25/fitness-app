package es.alexvillar.fitnessapp;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.util.Base64;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

/**
 * Lee el texto de una foto (etiquetas, capturas) con el lector de Google ML Kit, que va dentro de la app:
 * funciona sin internet y la foto no sale del móvil.
 * Devuelve cada línea con su posición, para poder emparejar "Proteínas" con su número en la misma fila.
 */
@CapacitorPlugin(name = "TextReader")
public class TextReaderPlugin extends Plugin {
    private TextRecognizer recognizer;

    private TextRecognizer get() {
        if (recognizer == null) recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        return recognizer;
    }

    @PluginMethod
    public void read(final PluginCall call) {
        String b64 = call.getString("base64", "");
        if (b64 == null || b64.isEmpty()) { call.reject("Falta la imagen"); return; }
        int comma = b64.indexOf(',');
        if (b64.startsWith("data:") && comma > 0) b64 = b64.substring(comma + 1);
        final Bitmap bmp;
        try {
            byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
            bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) { call.reject("No se pudo abrir la imagen"); return; }
        if (bmp == null) { call.reject("No se pudo abrir la imagen"); return; }
        InputImage img = InputImage.fromBitmap(bmp, 0);
        get().process(img)
            .addOnSuccessListener(result -> {
                JSArray lines = new JSArray();
                for (Text.TextBlock block : result.getTextBlocks()) {
                    for (Text.Line line : block.getLines()) {
                        JSObject l = new JSObject();
                        l.put("text", line.getText());
                        Rect r = line.getBoundingBox();
                        if (r != null) { l.put("x", r.left); l.put("y", r.top); l.put("w", r.width()); l.put("h", r.height()); }
                        lines.put(l);
                    }
                }
                JSObject out = new JSObject();
                out.put("text", result.getText());
                out.put("lines", lines);
                out.put("width", bmp.getWidth());
                out.put("height", bmp.getHeight());
                call.resolve(out);
            })
            .addOnFailureListener(e -> call.reject("No se pudo leer el texto: " + e.getMessage()));
    }
}
