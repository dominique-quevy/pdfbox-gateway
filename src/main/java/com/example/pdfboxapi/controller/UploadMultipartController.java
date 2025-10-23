package com.example.pdfboxapi.controller;

import com.example.pdfboxapi.service.;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/upload")
public class UploadMultipartController {
  private final ExtractService extract;
  private final RenderService render;
  private final ValidationService validate;
  private final MetadataService meta;
  private final SignatureService sign;

  public UploadMultipartController(
      ExtractService e, RenderService r, ValidationService v,
      MetadataService m, SignatureService s) {
    this.extract = e; this.render = r; this.validate = v; this.meta = m; this.sign = s;
  }

  @PostMapping(value="/extract/text",
               consumes=MediaType.MULTIPARTFORMDATAVALUE,
               produces=MediaType.TEXTPLAINVALUE)
  public String extractText(@RequestPart("file") MultipartFile file) throws Exception {
    try (var is = file.getInputStream()) {
      return extract.extractTextFromStream(is);
    }
  }

  @PostMapping(value="/render/png",
               consumes=MediaType.MULTIPARTFORMDATAVALUE,
               produces=MediaType.TEXTPLAINVALUE)
  public String renderPng(@RequestPart("file") MultipartFile file,
                          @RequestParam(defaultValue="0") int pageIndex,
                          @RequestParam(defaultValue="150") int dpi) throws Exception {
    try (var is = file.getInputStream()) {
      return render.renderStreamToBase64Png(is, pageIndex, dpi);
    }
  }

  @PostMapping(value="/validate/pdfa",
               consumes=MediaType.MULTIPARTFORMDATAVALUE,
               produces=MediaType.TEXTPLAINVALUE)
  public String validatePdfA(@RequestPart("file") MultipartFile file) throws Exception {
    try (var is = file.getInputStream()) {
      return validate.validatePdfAStream(is);
    }
  }

  @PostMapping(value="/metadata/set",
               consumes=MediaType.MULTIPARTFORMDATAVALUE,
               produces=MediaType.TEXTPLAINVALUE)
  public String setMetadata(@RequestPart("file") MultipartFile file,
                            @RequestParam(required=false) String title,
                            @RequestParam(required=false) String author) throws Exception {
    try (var is = file.getInputStream()) {
      return meta.setBasicMetadata(is, title, author);
    }
  }

  @PostMapping(value="/sign/pkcs12",
               consumes=MediaType.MULTIPARTFORMDATAVALUE,
               produces=MediaType.TEXTPLAIN_VALUE)
  public String signPkcs12(@RequestPart("file") MultipartFile file,
                           @RequestParam String keystorePath,
                           @RequestParam String keystorePassword,
                           @RequestParam String keyAlias,
                           @RequestParam(required=false) String tsaUrl) throws Exception {
    try (var is = file.getInputStream()) {
      return sign.signWithPkcs12(is, keystorePath, keystorePassword, keyAlias, tsaUrl);
    }
  }
}
