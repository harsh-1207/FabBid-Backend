package com.fabbid.order.fulfillment.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** A4 payment request. All amounts are supplied by the existing PO/payment workflow. */
final class PaymentInvoicePdf {
    record Line(String name, BigDecimal quantity, BigDecimal unitPrice, BigDecimal total) {}
    record Invoice(boolean advance, String number, String generated, String poNumber,
                   String rfqId, String buyer, String supplier, String deliveryAddress,
                   String currency, BigDecimal orderTotal, BigDecimal amountDue, List<Line> lines) {}

    private static final int LEFT = 42, RIGHT = 553, WIDTH = RIGHT - LEFT;
    private static final String INK = "0.10 0.15 0.22", MUTED = "0.32 0.38 0.44",
            ACCENT = "0.06 0.38 0.37", LINE = "0.83 0.86 0.88", PALE = "0.95 0.96 0.97";
    // Standard PDF Helvetica widths (ASCII), in thousandths of an em.
    private static final int[] NORMAL = {278, 278, 355, 556, 556, 889, 667, 191, 333, 333, 389, 584, 278, 333, 278, 278, 556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 278, 278, 584, 584, 584, 556, 1015, 667, 667, 722, 722, 667, 611, 778, 722, 278, 500, 667, 556, 833, 722, 778, 667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 278, 278, 278, 469, 556, 333, 556, 556, 500, 556, 556, 278, 556, 556, 222, 222, 500, 222, 833, 556, 556, 556, 556, 333, 500, 278, 556, 500, 722, 500, 500, 500, 334, 260, 334, 584};
    private static final int[] BOLD = {278, 333, 474, 556, 556, 889, 722, 238, 333, 333, 389, 584, 278, 333, 278, 278, 556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 333, 333, 584, 584, 584, 611, 975, 722, 722, 722, 722, 667, 611, 778, 722, 278, 556, 722, 611, 833, 722, 778, 667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 333, 278, 333, 584, 556, 333, 556, 611, 556, 611, 556, 333, 611, 611, 278, 278, 556, 278, 889, 611, 611, 611, 611, 389, 556, 333, 611, 556, 778, 556, 556, 500, 389, 280, 389, 584};
    private final Invoice data;
    private final List<StringBuilder> pages = new ArrayList<>();
    private StringBuilder page;
    private int y;

    private PaymentInvoicePdf(Invoice data) { this.data = data; }
    static byte[] create(Invoice invoice) { return new PaymentInvoicePdf(invoice).render(); }

    private byte[] render() {
        newPage();
        int start = y;
        int buyerBottom = party(LEFT, start, "BILL TO / BUYER", data.buyer());
        int supplierBottom = party(313, start, "ISSUED BY / SUPPLIER", data.supplier());
        y = Math.min(buyerBottom, supplierBottom) - 12;
        rule(y); y -= 22;
        y = field(y, "Invoice number", data.number());
        y = field(y, "Invoice date", data.generated());
        y = field(y, "Purchase order", data.poNumber());
        y = field(y, "RFQ reference", data.rfqId());
        y = field(y, "Delivery address", data.deliveryAddress());
        y -= 14;
        if (y < 180) newPage();
        tableHeader();
        boolean alternate = false;
        for (Line item : data.lines()) {
            List<String> names = wrap(item.name(), 155, 10, false);
            int height = Math.max(30, names.size() * 13 + 12);
            if (y - height < 78) { newPage(); tableHeader(); }
            if (alternate) rect(LEFT, y-height, WIDTH, height, "0.98 0.98 0.99");
            int baseline = y - 17;
            for (String name : names) { text(LEFT+9, baseline, 10, false, INK, name); baseline -= 13; }
            right(310, y-17, 10, false, INK, decimal(item.quantity()));
            right(423, y-17, 10, false, INK, decimal(item.unitPrice()));
            right(RIGHT-9, y-17, 10, false, INK, money(item.total()));
            y -= height; rule(y); alternate = !alternate;
        }
        if (y - 180 < 72) newPage();
        y -= 22;
        String currency = data.currency();
        totalRow("Order total", currency + " " + money(data.orderTotal()), false);
        if (data.advance()) {
            totalRow("Balance instalment (70%)", currency + " " + money(data.orderTotal().subtract(data.amountDue())), false);
        } else {
            totalRow("Advance instalment (30%)", currency + " " + money(data.orderTotal().subtract(data.amountDue())), false);
        }
        rect(LEFT+205, y-37, WIDTH-205, 37, PALE);
        text(LEFT+218, y-23, 10, true, ACCENT, data.advance() ? "Amount due (30%)" : "Amount due (70%)");
        right(RIGHT-12, y-24, 13, true, INK, currency + " " + money(data.amountDue()));
        y -= 61;
        rule(y); y -= 20;
        text(LEFT, y, 11, true, INK, "PAYMENT INSTRUCTIONS"); y -= 17;
        text(LEFT, y, 10, false, INK, data.advance() ? "Pay the supplier before manufacturing begins." : "Pay the supplier before dispatch."); y -= 14;
        text(LEFT, y, 10, false, INK, "Payment is external. Upload the payment receipt in FabBid for verification.");
        // No tax, bank details or signature are fabricated: the existing application has none.
        return pdf();
    }

    private void newPage() {
        page = new StringBuilder(); pages.add(page);
        rect(LEFT, 793, 30, 4, ACCENT);
        text(LEFT, 761, 25, true, INK, "FabBid");
        text(LEFT, 742, 9, false, MUTED, "B2B PROCUREMENT");
        right(RIGHT, 766, 23, true, INK, "PAYMENT INVOICE");
        right(RIGHT, 744, 11, true, ACCENT, data.advance() ? "ADVANCE / 30%" : "BALANCE / 70%");
        rule(725);
        if (pages.size() > 1) {
            text(LEFT, 705, 10, true, INK, "Invoice " + data.number() + " - continued");
            y = 683;
        } else y = 700;
    }
    private int party(int x, int top, String label, String name) {
        text(x, top, 9, true, MUTED, label);
        int baseline = top - 21;
        for (String s : wrap(name, 237, 13, true)) { text(x, baseline, 13, true, INK, s); baseline -= 16; }
        return baseline;
    }
    private int field(int top, String label, String value) {
        text(LEFT, top, 10, true, MUTED, label);
        for (String s : wrap(value, WIDTH-145, 10, false)) { text(LEFT+145, top, 10, false, INK, s); top -= 14; }
        return top - 4;
    }
    private void tableHeader() {
        text(LEFT, y, 9, true, ACCENT, "ORDER ITEMS  /  " + data.currency()); y -= 12;
        rect(LEFT, y-28, WIDTH, 28, PALE);
        text(LEFT+9, y-18, 9, true, INK, "Item description");
        right(310, y-18, 9, true, INK, "Quantity");
        right(423, y-18, 9, true, INK, "Unit price");
        right(RIGHT-9, y-18, 9, true, INK, "Line total");
        y -= 28;
    }
    private void totalRow(String label, String value, boolean bold) {
        text(LEFT+205, y, 10, bold, MUTED, label);
        right(RIGHT-9, y, 10, bold, INK, value);
        y -= 23;
    }
    private static String decimal(BigDecimal n) { return n.stripTrailingZeros().toPlainString(); }
    private static String money(BigDecimal n) { return String.format(Locale.US, "%,.2f", n.setScale(2, RoundingMode.HALF_UP)); }
    private static String clean(String value) {
        String s = Objects.toString(value, "Not specified");
        // Standard fonts use ASCII here, as in the existing PO renderer.
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFKD)
                .replaceAll("\\p{M}", "").replaceAll("\\s+", " ").replaceAll("[^\\x20-\\x7E]", "?").trim();
    }
    private static int width(String s, int size, boolean bold) {
        int w = 0; for (char c : s.toCharArray()) w += (bold ? BOLD : NORMAL)[c-32];
        return (w*size + 999)/1000;
    }
    private static List<String> wrap(String raw, int maxWidth, int size, boolean bold) {
        String s = clean(raw); if (s.isEmpty()) s = "Not specified";
        List<String> result = new ArrayList<>();
        while (!s.isEmpty()) {
            int n = 0; while (n < s.length() && width(s.substring(0, n+1), size, bold) <= maxWidth) n++;
            if (n == s.length()) { result.add(s); break; }
            int space = s.lastIndexOf(' ', n); if (space > 0) n = space;
            n = Math.max(1, n); result.add(s.substring(0, n)); s = s.substring(n).trim();
        }
        return result;
    }
    private void text(int x, int y, int size, boolean bold, String color, String raw) {
        String s = clean(raw).replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
        page.append(color).append(" rg BT /").append(bold?"F2":"F1").append(' ').append(size)
                .append(" Tf 1 0 0 1 ").append(x).append(' ').append(y).append(" Tm (").append(s).append(") Tj ET\n");
    }
    private void right(int x, int y, int size, boolean bold, String color, String raw) {
        text(x-width(clean(raw),size,bold), y,size,bold,color,raw);
    }
    private void rect(int x,int y,int w,int h,String color) { page.append(color).append(" rg ").append(x).append(' ').append(y).append(' ').append(w).append(' ').append(h).append(" re f\n"); }
    private void rule(int y) { page.append(LINE).append(" RG 0.6 w ").append(LEFT).append(' ').append(y).append(" m ").append(RIGHT).append(' ').append(y).append(" l S\n"); }
    private byte[] pdf() {
        List<String> objects = new ArrayList<>(List.of("<< /Type /Catalog /Pages 2 0 R >>", "", "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>", "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>"));
        StringBuilder kids = new StringBuilder();
        for (int i=0;i<pages.size();i++) {
            page = pages.get(i); rule(55);
            text(LEFT, 40, 8, false, MUTED, "FabBid payment request - not a statutory tax invoice.");
            right(RIGHT, 40, 8, false, MUTED, "Page " + (i+1) + " of " + pages.size());
            int id=objects.size()+1; kids.append(id).append(" 0 R ");
            objects.add("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + (id+1) + " 0 R >>");
            objects.add("<< /Length " + page.length() + " >>\nstream\n" + page + "endstream");
        }
        objects.set(1,"<< /Type /Pages /Count " + pages.size() + " /Kids [" + kids + "] >>");
        StringBuilder out = new StringBuilder("%PDF-1.4\n"); List<Integer> offsets = new ArrayList<>();
        for (int i=0;i<objects.size();i++) { offsets.add(out.length()); out.append(i+1).append(" 0 obj\n").append(objects.get(i)).append("\nendobj\n"); }
        int xref=out.length(); out.append("xref\n0 ").append(objects.size()+1).append("\n0000000000 65535 f \n");
        for (int offset:offsets) out.append(String.format(Locale.ROOT,"%010d 00000 n \n",offset));
        out.append("trailer\n<< /Size ").append(objects.size()+1).append(" /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF\n");
        return out.toString().getBytes(StandardCharsets.US_ASCII);
    }
}
