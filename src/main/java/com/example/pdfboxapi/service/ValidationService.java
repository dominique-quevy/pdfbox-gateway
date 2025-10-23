package com.example.pdfboxapi.service;

import org.springframework.stereotype.Service;

@Service
public class ValidationService {
  public String validatePdfAStream(java.io.InputStream is) {
    try {
      var ds = new org.apache.pdfbox.io.IOUtils.ByteArrayDataSource(is);
      var parser = new org.apache.pdfbox.preflight.parser.PreflightParser(ds);
      parser.parse();
      var doc = parser.getPreflightDocument();
      doc.validate();
      var result = doc.getResult();
      doc.close();
      if (result.isValid()) return "VALIDPDFA";
      StringBuilder sb = new StringBuilder("INVALIDPDFA: ");
      result.getErrorsList()
            .forEach(e -> sb.append(e.getErrorCode())
                            .append(" : ")
                            .append(e.getDetails())
                            .append(" | "));
      return sb.toString();
    } catch (Exception e) {
      return "INVALIDPDFA: " + e.getMessage();
    }
  }
}
