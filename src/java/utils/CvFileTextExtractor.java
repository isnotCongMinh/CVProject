package utils;

import java.io.File;
import java.util.Locale;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class CvFileTextExtractor {

    /**
     * Extracts raw text from an uploaded CV PDF before sending it to the AI
     * extraction layer. This step supports only text-based PDF files and does
     * not perform OCR, so scanned image-only PDFs may produce an empty string.
     */
    public String extractText(File file) throws Exception {
        if (file == null) {
            throw new IllegalArgumentException("CV file is null.");
        }
        if (!file.exists()) {
            throw new IllegalArgumentException("CV file does not exist.");
        }
        if (!isPdfFile(file)) {
            throw new IllegalArgumentException(
                    "Unsupported CV file type. Only PDF is supported at this step.");
        }

        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            // Return an empty string for PDFs with no extractable text. This
            // keeps the caller in control of whether empty CV text is allowed.
            return text == null ? "" : text.trim();
        }
    }

    private boolean isPdfFile(File file) {
        String name = file.getName();
        return name != null
                && name.toLowerCase(Locale.ROOT).endsWith(".pdf");
    }
}
