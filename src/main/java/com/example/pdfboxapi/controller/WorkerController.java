package com.example.pdfboxapi.controller;

import com.example.pdfboxapi.service.WorkerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/worker")
public class WorkerController {
  private final WorkerService service;
  public WorkerController(WorkerService s) { this.service = s; }

  @PostMapping(path="/submit", consumes="multipart/form-data")
  public Map<String,String> submit(@RequestPart("file") MultipartFile file,
                                   @RequestParam String op,
                                   @RequestParam(required=false) Integer dpi) throws Exception {
    var id = service.submit(op, file.getInputStream(),
        Map.of("dpi", dpi == null ? "150" : dpi.toString()));
    return Map.of("taskId", id);
  }

  @GetMapping("/status/{id}")
  public Map<String,String> status(@PathVariable String id) {
    var st = service.state(id);
    if (st == null) return Map.of("status","UNKNOWN");
    return Map.of("status", st.status().name(), "message", st.message());
  }

  @GetMapping("/result/{id}")
  public ResponseEntity<byte[]> result(@PathVariable String id) throws Exception {
    var st = service.state(id);
    if (st == null || st.outputPath() == null) return ResponseEntity.notFound().build();
    return ResponseEntity.ok(Files.readAllBytes(st.outputPath()));
  }
}
