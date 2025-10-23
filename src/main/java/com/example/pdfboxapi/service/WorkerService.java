package com.example.pdfboxapi.service;

import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WorkerService {
  public record Task(String id, String op, Path inputPath, Map<String,String> params) {}
  public enum Status { PENDING, RUNNING, DONE, FAILED }
  public record TaskState(Status status, String message, Path outputPath) {}

  private final Map<String, TaskState> states = new ConcurrentHashMap<>();
  private final ThreadPoolTaskExecutor executor;
  private final ExtractService extract;
  private final RenderService render;
  private final ValidationService validate;

  public WorkerService(ThreadPoolTaskExecutor ex,
                       ExtractService e,
                       RenderService r,
                       ValidationService v) {
    this.executor = ex; this.extract = e; this.render = r; this.validate = v;
  }

  public String submit(String op, InputStream data, Map<String,String> params) {
    try {
      String id = UUID.randomUUID().toString();
      Path in = Files.createTempFile("pdfin-", ".pdf");
      Files.copy(data, in, StandardCopyOption.REPLACE_EXISTING);
      states.put(id, new TaskState(Status.PENDING, "queued", null));
      executor.submit(() -> process(new Task(id, op, in, params)));
      return id;
    } catch (Exception e) {
      throw new IllegalStateException("Queue submit failed: " + e.getMessage(), e);
    }
  }

  private void process(Task t) {
    states.put(t.id(), new TaskState(Status.RUNNING, "processing", null));
    try (InputStream is = Files.newInputStream(t.inputPath())) {
      Path out = Files.createTempFile("pdfout-", ".bin");
      String result;
      switch (t.op()) {
        case "extractText" -> {
          result = extract.extractTextFromStream(is);
          Files.writeString(out, result);
        }
        case "renderPng" -> {
          int dpi = Integer.parseInt(t.params().getOrDefault("dpi","150"));
          result = render.renderStreamToBase64Png(is, 0, dpi);
          Files.writeString(out, result);
        }
        case "validatePdfA" -> {
          result = validate.validatePdfAStream(is);
          Files.writeString(out, result);
        }
        default -> throw new IllegalArgumentException("Unknown op: " + t.op());
      }
      states.put(t.id(), new TaskState(Status.DONE, "ok", out));
    } catch (Exception e) {
      states.put(t.id(), new TaskState(Status.FAILED, e.getMessage(), null));
    } finally {
      try { Files.deleteIfExists(t.inputPath()); } catch (Exception ignore) {}
    }
  }

  public TaskState state(String id) { return states.get(id); }
}
