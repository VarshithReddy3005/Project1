
package com.ecommerce.util;

import com.ecommerce.model.InvoiceItem;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PDFInvoiceGenerator {

    public static void generateInvoice(
            String filePath,
            int orderId,
            String customerName,
            String customerEmail,
            String paymentMethod,
            String paymentStatus,
            List<InvoiceItem> items) throws Exception {

        if (orderId <= 0 || items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Invalid invoice details.");
        }

        Document document = new Document();

        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 20, Font.BOLD);
            Font headingFont = new Font(Font.HELVETICA, 12, Font.BOLD);

            Paragraph title = new Paragraph("NOVAMART INVOICE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Invoice Date: " + LocalDate.now()));
            document.add(new Paragraph("Order ID: " + orderId));
            document.add(new Paragraph("Customer: " + customerName));
            document.add(new Paragraph("Email: " + customerEmail));
            document.add(new Paragraph("Payment Method: " + paymentMethod));
            document.add(new Paragraph("Payment Status: " + paymentStatus));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4, 1, 2, 2});

            addHeader(table, "Product");
            addHeader(table, "Qty");
            addHeader(table, "Unit Price");
            addHeader(table, "Subtotal");

            BigDecimal total = BigDecimal.ZERO;

            for (InvoiceItem item : items) {

                if (item == null || item.getQuantity() <= 0 ||
                        item.getUnitPrice() == null ||
                        item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("Invalid invoice item.");
                }

                table.addCell(item.getProductName());
                table.addCell(String.valueOf(item.getQuantity()));
                table.addCell(item.getUnitPrice().toPlainString());
                table.addCell(item.getSubtotal().toPlainString());

                total = total.add(item.getSubtotal());
            }

            document.add(table);
            document.add(new Paragraph(" "));

            Paragraph totalText = new Paragraph(
                    "Total Amount: " + total.toPlainString(), headingFont);
            totalText.setAlignment(Element.ALIGN_RIGHT);
            document.add(totalText);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Thank you for shopping with NovaMart!"));

        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
    }

    private static void addHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }
}
