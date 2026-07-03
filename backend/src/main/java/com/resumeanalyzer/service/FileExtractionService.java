package com.resumeanalyzer.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

@Service
@Slf4j
public class FileExtractionService {

    private final Tika tika = new Tika();

    public String extractText(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            BodyContentHandler handler = new BodyContentHandler(-1); // -1 = no limit
            Metadata metadata = new Metadata();
            metadata.set(Metadata.CONTENT_TYPE, file.getContentType());
            ParseContext context = new ParseContext();

            AutoDetectParser parser = new AutoDetectParser();
            parser.parse(inputStream, handler, metadata, context);

            String text = handler.toString();
            log.debug("Extracted {} characters from file: {}", text.length(), file.getOriginalFilename());
            return text;
        } catch (Exception e) {
            log.error("Error extracting text from file: {}", file.getOriginalFilename(), e);
            // Fallback to simple Tika extraction
            try (InputStream is = file.getInputStream()) {
                return tika.parseToString(is);
            } catch (Exception ex) {
                log.error("Fallback extraction also failed", ex);
                return "";
            }
        }
    }

    public String extractTextFromPath(String filePath) {
        try {
            java.io.File file = new java.io.File(filePath);
            return tika.parseToString(file);
        } catch (Exception e) {
            log.error("Error extracting text from path: {}", filePath, e);
            return "";
        }
    }

    public boolean isSupportedFileType(String contentType) {
        return contentType != null && (
                contentType.equals("application/pdf") ||
                contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document") ||
                contentType.equals("application/msword") ||
                contentType.equals("text/plain")
        );
    }
}
