package edu.msrit.qr;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class QrController {

    private final QrService qrService;
    private final BuildProperties build;

    public QrController(QrService qrService, ObjectProvider<BuildProperties> build) {
        this.qrService = qrService;
        this.build = build.getIfAvailable();
    }

    /** GET /qr?text=hello&size=300 returns the QR code as a PNG image. */
    @GetMapping(value = "/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] generate(@RequestParam(required = false) String text,
                           @RequestParam(required = false) Integer size) {
        return qrService.generate(text, size);
    }

    /** POST /qr/decode with a multipart "file" returns the text stored in the QR code. */
    @PostMapping("/qr/decode")
    public Map<String, String> decode(@RequestParam("file") MultipartFile file) throws IOException {
        return Map.of("text", qrService.decode(file.getInputStream()));
    }

    /** GET /version shows the build and which pod answered (useful when there are several replicas). */
    @GetMapping("/version")
    public Map<String, String> version() {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("app", "qr-code-api");
        info.put("version", build != null ? build.getVersion() : "dev");
        info.put("built", build != null ? build.getTime().toString() : "-");
        info.put("host", System.getenv().getOrDefault("HOSTNAME", "local"));
        return info;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("error", e.getMessage()));
    }
}
