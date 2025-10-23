package com.example.pdfboxapi.service;

import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.SignatureInterface;
import org.bouncycastle.cert.jcajce.JcaCertStore;
import org.bouncycastle.cms.CMSProcessableByteArray;
import org.bouncycastle.cms.CMSSignedData;
import org.bouncycastle.cms.CMSSignedDataGenerator;
import org.bouncycastle.cms.jcajce.JcaSignerInfoGeneratorBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder;
import org.springframework.stereotype.Service;

import java.io.;
import java.security.;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.*;

@Service
public class SignatureService {

  public String signWithPkcs12(InputStream is,
                               String keystorePath,
                               String password,
                               String alias,
                               String tsaUrl) {
    try (PDDocument doc = PDDocument.load(is)) {
      KeyStore ks = KeyStore.getInstance("PKCS12");
      try (InputStream kis = new FileInputStream(keystorePath)) {
        ks.load(kis, password.toCharArray());
      }
      PrivateKey pk = (PrivateKey) ks.getKey(alias, password.toCharArray());
      Certificate[] chain = ks.getCertificateChain(alias);

      PDSignature sig = new PDSignature();
      sig.setFilter(COSName.ADOBEPPKLITE);
      sig.setSubFilter(COSName.ADBEPKCS7_DETACHED);
      sig.setName(((X509Certificate) chain[0]).getSubjectX500Principal().getName());
      sig.setSignDate(Calendar.getInstance());

      doc.addSignature(sig, (SignatureInterface) content -> createCmsSignature(content, pk, chain));

      try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
        doc.saveIncremental(baos); // conserve le PDF + ajoute la Signature
        return Base64.getEncoder().encodeToString(baos.toByteArray());
      }
    } catch (Exception e) {
      throw new IllegalArgumentException("Sign error: " + e.getMessage(), e);
    }
  }

  private byte[] createCmsSignature(InputStream content, PrivateKey pk, Certificate[] chain) throws Exception {
    byte[] bytes = content.readAllBytes();
    var signer = new JcaContentSignerBuilder("SHA256withRSA").build(pk);
    List<Certificate> certList = Arrays.asList(chain);
    var certs = new JcaCertStore(certList);

    CMSSignedDataGenerator gen = new CMSSignedDataGenerator();
    gen.addSignerInfoGenerator(
        new JcaSignerInfoGeneratorBuilder(new JcaDigestCalculatorProviderBuilder().build())
            .build(signer, (X509Certificate) chain[0]));
    gen.addCertificates(certs);

    CMSSignedData sigData = gen.generate(new CMSProcessableByteArray(bytes), false);
    return sigData.getEncoded();
  }
}
``
