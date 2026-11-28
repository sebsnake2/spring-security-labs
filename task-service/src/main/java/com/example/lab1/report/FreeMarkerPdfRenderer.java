package com.example.lab1.report;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.util.Map;

@Component
public class FreeMarkerPdfRenderer {

    private final Configuration configuration;
    private final PdfFontValidator fontValidator;

    public FreeMarkerPdfRenderer(
            Configuration pdfFreeMarkerConfiguration,
            PdfFontValidator fontValidator
    ) {
        this.configuration =
                pdfFreeMarkerConfiguration;
        this.fontValidator = fontValidator;
    }

    public byte[] render(
            String templateName,
            Map<String, Object> model
    ) {
        try {
            Template template =
                    configuration.getTemplate(templateName);

            StringWriter htmlWriter =
                    new StringWriter();

            template.process(model, htmlWriter);

            String html = htmlWriter.toString();

            try (
                    ByteArrayOutputStream pdf =
                            new ByteArrayOutputStream()
            ) {
                PdfRendererBuilder builder =
                        new PdfRendererBuilder();

                builder.useFont(
                        fontValidator
                                .getFontPath()
                                .toFile(),
                        "Lab12Font"
                );

                builder.withHtmlContent(
                        html,
                        null
                );

                builder.toStream(pdf);
                builder.run();

                return pdf.toByteArray();
            }
        } catch (Exception ex) {
            throw new PdfRenderingException(
                    "Failed to render PDF",
                    ex
            );
        }
    }
}