package utils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class CvFileTextExtractor {

    private static final String DOCX_DOCUMENT_ENTRY = "word/document.xml";
    private static final String UNSUPPORTED_DOC_MESSAGE
            = "Hiện tại hệ thống chỉ hỗ trợ phân tích PDF và DOCX. "
            + "Vui lòng chuyển file DOC sang PDF hoặc DOCX.";
    private static final String UNSUPPORTED_FILE_MESSAGE
            = "Hiện tại hệ thống chỉ hỗ trợ phân tích PDF và DOCX. "
            + "Vui lòng tải lên file CV định dạng PDF hoặc DOCX.";
    private static final String UNREADABLE_FILE_MESSAGE
            = "Không thể đọc nội dung CV đính kèm. "
            + "Vui lòng kiểm tra lại file CV.";

    /**
     * Extracts raw text from an uploaded CV file before sending it to the AI
     * extraction layer. PDF extraction keeps the existing PDFBox flow and DOCX
     * extraction reads word/document.xml from the DOCX zip package. DOC files
     * are not supported.
     */
    public String extractText(File file) throws Exception {
        if (file == null) {
            throw new IllegalArgumentException("CV file is null.");
        }
        if (!file.exists()) {
            throw new IllegalArgumentException("CV file does not exist.");
        }
        String extension = getFileExtension(file);
        if ("pdf".equals(extension)) {
            return extractPdfText(file);
        }
        if ("docx".equals(extension)) {
            return extractDocxText(file);
        }
        if ("doc".equals(extension)) {
            throw new IllegalArgumentException(UNSUPPORTED_DOC_MESSAGE);
        }
        throw new IllegalArgumentException(UNSUPPORTED_FILE_MESSAGE);
    }

    public String getFileExtension(File file) {
        if (file == null || file.getName() == null) {
            return "";
        }
        String name = file.getName().trim();
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == name.length() - 1) {
            return "";
        }
        return name.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    public String getExtractionMethod(File file) {
        String extension = getFileExtension(file);
        if ("pdf".equals(extension)) {
            return "PDF";
        }
        if ("docx".equals(extension)) {
            return "DOCX";
        }
        return "UNSUPPORTED";
    }

    private String extractPdfText(File file) throws IOException {
        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            // Return an empty string for PDFs with no extractable text. This
            // keeps the caller in control of whether empty CV text is allowed.
            return text == null ? "" : text.trim();
        }
    }

    private String extractDocxText(File file) throws Exception {
        try (ZipFile docx = new ZipFile(file)) {
            ZipEntry documentEntry = docx.getEntry(DOCX_DOCUMENT_ENTRY);
            if (documentEntry == null) {
                throw new IllegalArgumentException(UNREADABLE_FILE_MESSAGE);
            }
            try (InputStream inputStream = docx.getInputStream(documentEntry)) {
                return normalizeExtractedText(
                        extractDocxDocumentXmlText(inputStream));
            }
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (IOException | XMLStreamException ex) {
            throw new IllegalArgumentException(UNREADABLE_FILE_MESSAGE, ex);
        }
    }

    private String extractDocxDocumentXmlText(InputStream inputStream)
            throws XMLStreamException {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        disableXmlProperty(factory, XMLInputFactory.SUPPORT_DTD);
        disableXmlProperty(factory, "javax.xml.stream.isSupportingExternalEntities");

        StringBuilder builder = new StringBuilder();
        XMLStreamReader reader = factory.createXMLStreamReader(
                inputStream, "UTF-8");
        try {
            while (reader.hasNext()) {
                int event = reader.next();
                if (event == XMLStreamConstants.START_ELEMENT) {
                    String localName = reader.getLocalName();
                    if ("t".equals(localName)) {
                        appendText(builder, reader.getElementText());
                    } else if ("tab".equals(localName)) {
                        appendText(builder, " ");
                    } else if ("br".equals(localName)
                            || "cr".equals(localName)) {
                        appendLineBreak(builder);
                    }
                } else if (event == XMLStreamConstants.END_ELEMENT) {
                    String localName = reader.getLocalName();
                    if ("p".equals(localName) || "tr".equals(localName)) {
                        appendLineBreak(builder);
                    }
                }
            }
        } finally {
            reader.close();
        }
        return builder.toString();
    }

    private void disableXmlProperty(XMLInputFactory factory, String property) {
        try {
            if (factory.isPropertySupported(property)) {
                factory.setProperty(property, false);
            }
        } catch (IllegalArgumentException ignored) {
        }
    }

    private void appendText(StringBuilder builder, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        builder.append(value);
    }

    private void appendLineBreak(StringBuilder builder) {
        int length = builder.length();
        if (length > 0 && builder.charAt(length - 1) != '\n') {
            builder.append('\n');
        }
    }

    private String normalizeExtractedText(String text) {
        if (text == null) {
            return "";
        }
        return text.replace('\u00A0', ' ')
                .replaceAll("[ \\t\\x0B\\f\\r]+", " ")
                .replaceAll(" *\\n *", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
