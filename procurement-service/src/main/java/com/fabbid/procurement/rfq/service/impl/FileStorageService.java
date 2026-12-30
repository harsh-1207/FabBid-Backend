package com.fabbid.procurement.rfq.service.impl;

import static com.fabbid.procurement.common.exception.ApiException.*;
import static com.fabbid.procurement.common.util.ApiPayload.map;

import com.fabbid.procurement.common.exception.ApiException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileStorageService {
  private final Path root;
  private final ObjectMapper mapper;

  public FileStorageService(
      @Value("${fabbid.storage:./storage}") String directory, ObjectMapper mapper) {
    this.root = Path.of(directory).toAbsolutePath().normalize();
    this.mapper = mapper;
  }

  public record Upload(String key, String metadata) {}

  public Upload store(MultipartFile f) {
    try {
      require(f != null && !f.isEmpty() && f.getSize() <= 10 * 1024 * 1024, "Invalid file size");
      String name =
          Optional.ofNullable(f.getOriginalFilename())
              .orElse("file")
              .replaceAll("[^A-Za-z0-9._ -]", "_");
      require(name.length() <= 200, "File name too long");
      byte[] bytes = f.getBytes();
      String type = contentType(name, bytes);
      require(type != null, "Only valid PDF, PNG or JPEG allowed");
      require(type.equals(f.getContentType()), "File content type mismatch");
      Files.createDirectories(root);
      if (Files.isSymbolicLink(root)) throw bad("Invalid storage root");
      String key = UUID.randomUUID().toString();
      Path p = path(key);
      Files.write(p, bytes, StandardOpenOption.CREATE_NEW);
      return new Upload(
          key,
          mapper.writeValueAsString(map("name", name, "contentType", type, "size", bytes.length)));
    } catch (IOException e) {
      throw new ApiException(500, "File storage failure");
    }
  }

  private String contentType(String name, byte[] bytes) {
    String lower = name.toLowerCase(Locale.ROOT);
    if (lower.endsWith(".pdf") && bytes.length > 5
        && new String(bytes, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-")) {
      return "application/pdf";
    }
    if (lower.endsWith(".png") && bytes.length > 8
        && Arrays.equals(Arrays.copyOf(bytes, 8),
            new byte[] {(byte) 137, 80, 78, 71, 13, 10, 26, 10})) {
      return "image/png";
    }
    if ((lower.endsWith(".jpg") || lower.endsWith(".jpeg")) && bytes.length > 3
        && (bytes[0] & 255) == 255 && (bytes[1] & 255) == 216 && (bytes[2] & 255) == 255) {
      return "image/jpeg";
    }
    return null;
  }

  private Path path(String key) {
    if (!key.matches("[a-f0-9-]{36}")) throw notFound();
    Path p = root.resolve(key).normalize();
    if (!p.startsWith(root) || Files.isSymbolicLink(p)) throw notFound();
    return p;
  }

  public void delete(String key) {
    if (key == null) return;
    try {
      Files.deleteIfExists(path(key));
    } catch (IOException e) {
      org.slf4j.LoggerFactory.getLogger(FileStorageService.class).warn("File cleanup failed");
    }
  }

  public ResponseEntity<Resource> download(String key, String metadata) {
    try {
      Path p = path(key);
      if (!Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS)) throw notFound();
      var m = mapper.readTree(metadata);
      return ResponseEntity.ok()
          .contentType(MediaType.parseMediaType(m.get("contentType").asText()))
          .contentLength(Files.size(p))
          .header(
              HttpHeaders.CONTENT_DISPOSITION,
              ContentDisposition.attachment().filename(m.get("name").asText()).build().toString())
          .body(new FileSystemResource(p));
    } catch (IOException e) {
      throw notFound();
    }
  }

  public static void afterCommit(Runnable action) {
    if (org.springframework.transaction.support.TransactionSynchronizationManager
        .isSynchronizationActive()) {
      org.springframework.transaction.support.TransactionSynchronizationManager
          .registerSynchronization(
              new org.springframework.transaction.support.TransactionSynchronization() {
                @Override
                public void afterCommit() {
                  action.run();
                }
              });
    } else action.run();
  }
}
