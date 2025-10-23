Simulation simple (multipart vers /api/v1/upload/extract/text).
package com.example.pdfboxapi

import io.gatling.core.Predef.
import io.gatling.http.Predef.

class PdfboxGatewaySimulation extends Simulation {

  val httpProtocol = http.baseUrl("http://localhost:8080")

  val scn = scenario("ExtractTextMultipart")
    .exec(
      http("upload-extract")
        .post("/api/v1/upload/extract/text")
        .header("Content-Type", "multipart/form-data")
        .bodyPart(RawFileBodyPart("file", "sample.pdf").fileName("sample.pdf"))
        .asMultipartForm
        .check(status.is(200))
    )

  setUp(scn.inject(atOnceUsers(1))).protocols(httpProtocol)
}
