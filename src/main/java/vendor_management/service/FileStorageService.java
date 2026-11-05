package vendor_management.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.List;

@Service
public class FileStorageService {

    @Value("${app.upload.dir:uploads}")
    private String configuredUploadDir;

    private Path baseUploadPath;

    // Allowed extensions for document uploads
    private static final List<String> ALLOWED_INVOICE_EXTENSIONS = List.of(".pdf");
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB

    @PostConstruct
    public void init() {
        try {
            this.baseUploadPath = Paths.get(configuredUploadDir).toAbsolutePath().normalize();

            // Create base directory if it does not exist (Railway volume mount or local)
            if (!Files.exists(this.baseUploadPath)) {
                Files.createDirectories(this.baseUploadPath);
            }

            // Create domain subdirectories
            Path invoicesPath = this.baseUploadPath.resolve("invoices");
            if (!Files.exists(invoicesPath)) {
                Files.createDirectories(invoicesPath);
            }

            Path proofsPath = this.baseUploadPath.resolve("proofs");
            if (!Files.exists(proofsPath)) {
                Files.createDirectories(proofsPath);
            }

            if (!Files.isWritable(this.baseUploadPath)) {
                System.err.println("WARNING: Upload directory is not writable: " + this.baseUploadPath);
            }

        } catch (IOException e) {
            throw new RuntimeException("Could not initialize file storage directory: " + configuredUploadDir, e);
        }
    }

    public Path getBaseUploadPath() {
        return this.baseUploadPath;
    }

    /**
     * Stores an uploaded invoice PDF file safely.
     * Validates file size, extension, and content type.
     * Prevents path traversal and returns the standard relative path for database storage.
     */
    public String storeInvoiceFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Invoice file is required and cannot be empty.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Maximum file size is 5 MB.");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("Invalid file name.");
        }

        // Validate extension
        String lowerName = originalFilename.toLowerCase();
        boolean validExt = ALLOWED_INVOICE_EXTENSIONS.stream().anyMatch(lowerName::endsWith);
        if (!validExt) {
            throw new IllegalArgumentException("Only PDF files are allowed.");
        }

        // Validate MIME type if present
        String contentType = file.getContentType();
        if (contentType != null && !contentType.isBlank()
                && !contentType.equalsIgnoreCase("application/pdf")
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new IllegalArgumentException("Invalid content type. Only PDF documents are accepted.");
        }

        // Sanitize filename to prevent path traversal
        String cleanBaseName = Paths.get(originalFilename).getFileName().toString()
                .replaceAll("[^a-zA-Z0-9._-]", "_");

        String uniqueFileName = System.currentTimeMillis() + "_" + cleanBaseName;

        Path targetLocation = this.baseUploadPath.resolve("invoices").resolve(uniqueFileName).normalize();

        // Security check: ensure target file is strictly inside base upload path
        if (!targetLocation.startsWith(this.baseUploadPath)) {
            throw new SecurityException("Cannot store file outside current storage directory.");
        }

        try {
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file " + uniqueFileName, e);
        }

        // Return standard relative database path: "uploads/invoices/" + uniqueFileName
        return "uploads/invoices/" + uniqueFileName;
    }

    /**
     * Resolves a stored file path to an absolute Path on the current filesystem.
     * Supports:
     * - Stored relative paths: "uploads/invoices/...", "invoices/..."
     * - Preserves existing database references
     * - Prevents path traversal
     */
    public Path resolveFile(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be null or empty.");
        }

        // Normalize path separators
        String normalized = storedPath.replace("\\", "/").trim();

        // Strip "uploads/" prefix if present to obtain relative subpath
        if (normalized.startsWith("uploads/")) {
            normalized = normalized.substring("uploads/".length());
        }

        Path resolved = this.baseUploadPath.resolve(normalized).normalize();

        // Path traversal validation
        if (!resolved.startsWith(this.baseUploadPath)) {
            throw new SecurityException("Access to path outside upload directory is forbidden: " + storedPath);
        }

        if (Files.exists(resolved)) {
            return resolved;
        }

        // Fallback for local development when path is relative to current working directory
        Path localFallback = Paths.get(storedPath).toAbsolutePath().normalize();
        if (Files.exists(localFallback)) {
            return localFallback;
        }

        return resolved;
    }

    /**
     * Loads a file as a Spring Resource for downloading.
     * Throws FileNotFoundException if not found, returning HTTP 404 cleanly.
     */
    public Resource loadAsResource(String storedPath) throws FileNotFoundException {
        try {
            Path file = resolveFile(storedPath);
            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new FileNotFoundException("File not found on storage: " + (resource.getFilename() != null ? resource.getFilename() : storedPath));
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid file URL: " + storedPath, e);
        }
    }

    /**
     * Safely deletes an existing file if present.
     */
    public boolean deleteFile(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            return false;
        }

        try {
            Path file = resolveFile(storedPath);
            return Files.deleteIfExists(file);
        } catch (Exception e) {
            return false;
        }
    }
}
