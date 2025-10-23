package com.example.pdfboxapi.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.common.PDMetadata;
import org.apache.xmpbox.XMPMetadata;
import org.apache.xmpbox.schema.DublinCoreSchema;
import org.apache.xmpbox.schema.XMPBasicSchema;
import org.apache.xmpbox.xml.XmpSerializer;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.Calendar;

@Service
public class MetadataService {
  public String setBasicMetadata(InputStream is, String title, String author) {
    try (PDDocument doc = PDDocument.load(is)) {
      PDDocumentInformation info = doc.getDocumentInformation();
      if (title  != null) info.setTitle(title);
      if (author != null) info.setAuthor(author);
      doc.setDocumentInformation(info);

      XMPMetadata xmp = XMPMetadata.createXMPMetadata();
      DublinCoreSchema dc = xmp.createAndAddDublinCoreSchema();
      if (title  != null) dc.setTitle(title);
      if (author != null) dc.addCreator(author);
      XMPBasicSchema basic = xmp.createAndAddXMPBasicSchema();
      basic.setCreateDate(Calendar.getInstance());
      basic.setModifyDate(Calendar.getInstance());

      ByteArrayOutputStream xmpOut = new ByteArrayOutputStream();
      new XmpSerializer().serialize(xmp, xmpOut, true);
      PDMetadata meta = new PDMetadata(doc, new ByteArrayInputStream(xmpOut.toByteArray()));
      doc.getDocumentCatalog().setMetadata(meta);

      try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
        doc.save(baos);
        return Base64.getEncoder().encodeToString(baos.toByteArray());
      }
    } catch (Exception e) {
      throw new IllegalArgumentException("Metadata error: " + e.getMessage(), e);
    }
  }
}
