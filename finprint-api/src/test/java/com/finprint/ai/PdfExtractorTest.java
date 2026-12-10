package com.finprint.ai;

import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.*;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import static org.assertj.core.api.Assertions.*;

class PdfExtractorTest {

    @Test
    void extractsTextFromValidPdfBytes() throws Exception {
        var out = new ByteArrayOutputStream();
        try (var doc = new PDDocument()) {
            var page = new PDPage();
            doc.addPage(page);
            try (var cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                cs.newLineAtOffset(50, 700);
                cs.showText("APR 42% Min Due 5%");
                cs.endText();
            }
            doc.save(out);
        }
        assertThat(PdfExtractor.extractText(out.toByteArray())).contains("APR 42% Min Due 5%");
    }

    @Test
    void throwsOnCorruptPdfBytes() {
        assertThatThrownBy(() -> PdfExtractor.extractText("not-a-pdf".getBytes())).isInstanceOf(Exception.class);
    }
}
