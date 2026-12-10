package com.finprint.ai;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import java.io.IOException;

public final class PdfExtractor {
    private PdfExtractor() {}

    public static String extractText(byte[] pdf) throws IOException {
        try (var doc = Loader.loadPDF(pdf)) { return new PDFTextStripper().getText(doc).trim(); }
    }
}
