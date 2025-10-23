package com.example.pdfboxapi.unit;

import com.example.pdfboxapi.service.ExtractService;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

public class ExtractServiceTest {

  // Petit PDF minimal depuis resources
  private static final String MINIMALPDF = """
      %PDF-1.4
      1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj
      2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj
      3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 200 200] >> endobj
      xref
      0 4
      0000000000 65535 f 
      0000000010 00000 n 
      0000000060 00000 n 
      0000000115 00000 n 
      trailer << /Root 1 0 R /Size 4 >>
      startxref
      170
      %%EOF
      """;

  @Test
  void extractdoesnotcrashonminimalpdf() {
    ExtractService svc = new ExtractService();
    var in = new ByteArrayInputStream(MINIMALPDF.getBytes(StandardCharsets.US_ASCII));
    var text = svc.extractTextFromStream(in);
    assertThat(text).isNotNull();
  }
}
