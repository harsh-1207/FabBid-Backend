package com.fabbid.order.fulfillment.service.impl;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PaymentInvoicePdfTest {
    private static BigDecimal number(String value) { return new BigDecimal(value); }
    private PaymentInvoicePdf.Invoice invoice(boolean advance, List<PaymentInvoicePdf.Line> lines) {
        return new PaymentInvoicePdf.Invoice(advance, "PO-TEST"+(advance?"-ADV":"-BAL"),
            "02 Jan 2027", "PO-TEST", "RFQ-TEST", "Buyer Ltd.", "Supplier Ltd.",
            "Delivery address", "INR", number("100.01"), number(advance?"30.00":"70.01"), lines);
    }
    private String pdf(PaymentInvoicePdf.Invoice invoice) {
        return new String(PaymentInvoicePdf.create(invoice), StandardCharsets.US_ASCII);
    }
    @Test void advanceUsesProvidedAmountAndOrderReference() {
        String result=pdf(invoice(true,List.of(new PaymentInvoicePdf.Line("Steel",number("1"),number("100.01"),number("100.01")))));
        assertTrue(result.startsWith("%PDF-1.4"));
        assertTrue(result.contains("PO-TEST-ADV"));
        assertTrue(result.contains("RFQ-TEST"));
        assertTrue(result.contains("INR 30.00"));
        assertTrue(result.contains("INR 70.01"));
        assertTrue(result.contains("before manufacturing"));
    }
    @Test void balanceUsesExactRemainderAndDispatchInstruction() {
        String result=pdf(invoice(false,List.of()));
        assertTrue(result.contains("PO-TEST-BAL"));
        assertTrue(result.contains("Amount due \\(70%\\)"));
        assertTrue(result.contains("INR 70.01"));
        assertTrue(result.contains("before dispatch"));
        assertTrue(result.contains("not a statutory tax invoice"));
    }
    @Test void longItemListPaginatesAndRepeatsHeader() {
        var line=new PaymentInvoicePdf.Line("Steel (long description) ".repeat(8),number("2"),number("50.005"),number("100.01"));
        String result=pdf(invoice(true,Collections.nCopies(40,line)));
        assertTrue(result.contains("- continued"));
        assertTrue(result.indexOf("Item description")<result.lastIndexOf("Item description"));
        assertTrue(result.contains("Steel \\(long description\\)"));
        assertTrue(result.contains("%%EOF"));
    }
}
