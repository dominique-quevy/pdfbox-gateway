package com.example.pdfboxapi.unit;

import com.example.pdfboxapi.service.ValidationService;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.nio.file.*;

public class FuzzingIT {
  @Test
  void runFuzzCorpus() throws Exception {
    ValidationService v = new ValidationService();
    Path dir = Paths.get("security/fuzz/samples");
    if (!Files.exists(dir)) return;
    try (var stream = Files.list(dir)) {
      stream.filter(p -> p.toString().endsWith(".pdf"))
            .limit(50)
            .forEach(p -> {
              try (InputStream is = Files.newInputStream(p)) {
                String res = v.validatePdfAStream(is);
                System.out.println(p + ": " + res);
              } catch (Exception e) {
                System.out.println(p + ": EXCEPTION: " + e.getMessage());
              }
            });
    }
  }
}
