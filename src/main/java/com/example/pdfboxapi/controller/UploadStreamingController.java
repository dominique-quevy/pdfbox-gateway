package com.example.pdfboxapi.controller;

import com.example.pdfboxapi.service.ExtractService;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.fileupload.FileItemIterator;
import org.apache.commons.fileupload.FileItemStream;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.springframework.web.bind.annotation.;

@RestController
@RequestMapping("/api/v1/streaming")
public class UploadStreamingController {
  private final ExtractService extractService;
  public UploadStreamingController(ExtractService s) { this.extractService = s; }

  /*
   * IMPORTANT :
   *   - pour utiliser ce contrôleur, désactiver le multipart Spring :
   *       spring.servlet.multipart.enabled=false
   *   - sinon, Spring interceptera la requête multipart avant nous.
   */
  @PostMapping("/extract/text")
  public String streamExtract(HttpServletRequest request) throws Exception {
    if (!ServletFileUpload.isMultipartContent(request))
      throw new IllegalArgumentException("multipart/form-data required");

    ServletFileUpload upload = new ServletFileUpload();
    FileItemIterator it = upload.getItemIterator(request);
    while (it.hasNext()) {
      FileItemStream item = it.next();
      if (!item.isFormField() && "file".equals(item.getFieldName())) {
        try (var is = item.openStream()) {
          return extractService.extractTextFromStream(is);
        }
      }
    }
    throw new IllegalArgumentException("no file part 'file'");
  }
}
