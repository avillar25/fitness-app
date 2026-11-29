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
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;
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

    private static final int[] FORMATS = { Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E, Barcode.FORMAT_CODE_128 };

    /** Abre el escáner de códigos de barras de Google (cámara en directo). Necesita los servicios de Google Play. */
    @PluginMethod
    public void scanBarcode(final PluginCall call) {
        try {
            GmsBarcodeScannerOptions opts = new GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, FORMATS)
                .enableAutoZoom()
                .build();
            GmsBarcodeScanner scanner = GmsBarcodeScanning.getClient(getActivity(), opts);
            scanner.startScan()
                .addOnSuccessListener(b -> {
                    JSObject out = new JSObject();
                    out.put("code", b.getRawValue());
                    call.resolve(out);
                })
                .addOnCanceledListener(() -> {
                    JSObject out = new JSObject();
                    out.put("canceled", true);
                    call.resolve(out);
                })
                .addOnFailureListener(e -> call.reject("scanner: " + e.getMessage()));
        } catch (Throwable e) {
            call.reject("scanner: " + e.getMessage());
        }
    }

    /** Lee un código de barras de una foto, con el lector que va dentro de la app (sin Google Play ni internet). */
    @PluginMethod
    public void readBarcode(final PluginCall call) {
        final Bitmap bmp = decode(call);
        if (bmp == null) return;
        BarcodeScanner sc = BarcodeScanning.getClient(new BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_EAN_13, FORMATS).build());
        sc.process(InputImage.fromBitmap(bmp, 0))
            .addOnSuccessListener(list -> {
                JSObject out = new JSObject();
                for (Barcode b : list) { if (b.getRawValue() != null) { out.put("code", b.getRawValue()); break; } }
                call.resolve(out);
            })
            .addOnFailureListener(e -> call.reject("No se pudo leer el código: " + e.getMessage()));
    }

    private Bitmap decode(PluginCall call) {
        String b64 = call.getString("base64", "");
        if (b64 == null || b64.isEmpty()) { call.reject("Falta la imagen"); return null; }
        int comma = b64.indexOf(',');
        if (b64.startsWith("data:") && comma > 0) b64 = b64.substring(comma + 1);
        try {
            byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
            Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            if (bmp == null) call.reject("No se pudo abrir la imagen");
            return bmp;
        } catch (Exception e) { call.reject("No se pudo abrir la imagen"); return null; }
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
