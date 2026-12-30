package com.fabbid.order.fulfillment.service.impl;
import static com.fabbid.order.common.exception.ApiException.*;
import static com.fabbid.order.common.util.BusinessValues.now;
import com.fabbid.order.common.security.*;
import com.fabbid.order.purchaseorder.entity.PurchaseOrder;
import com.fabbid.order.purchaseorder.enums.OrderStatus;
import com.fabbid.order.purchaseorder.service.PurchaseOrderService;
import com.fabbid.order.purchaseorder.repository.PoItemRepository;
import java.math.*;
import java.util.*;
import java.io.IOException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
@Service
public class PaymentService {
 private final PurchaseOrderService orders; private final CompanyAccessPolicy access; private final PoItemRepository items;
 public PaymentService(PurchaseOrderService orders, CompanyAccessPolicy access, PoItemRepository items){this.orders=orders;this.access=access;this.items=items;}
 private void notifyAfterCommit(UUID recipient,String title,String message,UUID orderId){
  TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){@Override public void afterCommit(){access.notify(recipient,title,message,"ORDER",orderId);}});
 }
 private boolean advance(String stage){require(Set.of("advance","balance").contains(stage),"Unknown payment stage");return stage.equals("advance");}
 private PurchaseOrder order(UUID id,boolean lock,String... roles){Actor actor=Actor.current();access.active(actor,!actor.is("ADMIN"),roles);return orders.own(id,actor,lock);}
 private String status(PurchaseOrder p,boolean a){return Objects.toString(a?p.advancePaymentStatus:p.finalPaymentStatus,"PENDING");}
 private void available(PurchaseOrder p,boolean a){state((a?p.advanceInvoiceGeneratedAt:p.finalInvoiceGeneratedAt)!=null,"Invoice not generated");}
 private void payable(PurchaseOrder p,boolean a){available(p,a);state(p.orderStatus==(a?OrderStatus.ORDER_ACCEPTED:OrderStatus.READY_FOR_DISPATCH),"Payment not available at current stage");}
 @Transactional(readOnly=true) public Map<String,Object> details(UUID id){var p=order(id,false,"BUYER","SUPPLIER","ADMIN");return Map.of("advance",summary(p,true),"balance",summary(p,false),"cancellationLocked",p.advancePaymentSubmittedAt!=null,"buyerName",Objects.toString(p.invoiceBuyerName,Objects.toString(access.eligibility(p.buyerCompanyId).get("companyName"),p.buyerCompanyId.toString())),"supplierName",Objects.toString(p.invoiceSupplierName,Objects.toString(access.eligibility(p.supplierCompanyId).get("companyName"),p.supplierCompanyId.toString())));}
 private Map<String,Object> summary(PurchaseOrder p,boolean a){var m=new LinkedHashMap<String,Object>();var advance=p.totalValue.multiply(new BigDecimal("0.30")).setScale(2,RoundingMode.HALF_UP);m.put("amount",a?advance:p.totalValue.subtract(advance));m.put("status",status(p,a));m.put("invoiceNumber",p.poNumber+(a?"-ADV":"-BAL"));m.put("invoiceGeneratedAt",a?p.advanceInvoiceGeneratedAt:p.finalInvoiceGeneratedAt);m.put("reference",a?p.advancePaymentReference:p.finalPaymentReference);m.put("filename",a?p.advancePaymentFilename:p.finalPaymentFilename);m.put("rejectionReason",a?p.advancePaymentRejectionReason:p.finalPaymentRejectionReason);m.put("submittedAt",a?p.advancePaymentSubmittedAt:p.finalPaymentSubmittedAt);m.put("verifiedAt",a?p.advancePaymentVerifiedAt:p.finalPaymentVerifiedAt);return m;}
 @Transactional public void submit(UUID id,String stage,String reference,MultipartFile file) throws IOException {
  boolean a=advance(stage);var p=order(id,true,"BUYER");payable(p,a);state(Set.of("PENDING","REJECTED").contains(status(p,a)),"Payment proof already submitted or verified");
  require(reference!=null&&!reference.isBlank()&&reference.length()<=100,"Transaction reference required");
  require(file!=null&&!file.isEmpty()&&file.getSize()<=10*1024*1024,"Choose a non-empty file up to 10 MB");
  byte[] data=file.getBytes();String type=proofType(data);require(type!=null,"Only PDF, PNG and JPEG are accepted");
  String name="payment-proof"+(type.equals("application/pdf")?".pdf":type.equals("image/png")?".png":".jpg");
  if(a){p.advancePaymentProof=data;p.advancePaymentFilename=name;p.advancePaymentContentType=type;p.advancePaymentReference=reference.trim();p.advancePaymentStatus="SUBMITTED";p.advancePaymentSubmittedAt=now();p.advancePaymentRejectionReason=null;}
  else{p.finalPaymentProof=data;p.finalPaymentFilename=name;p.finalPaymentContentType=type;p.finalPaymentReference=reference.trim();p.finalPaymentStatus="SUBMITTED";p.finalPaymentSubmittedAt=now();p.finalPaymentRejectionReason=null;}
  notifyAfterCommit(p.supplierCompanyId,(a?"Advance":"Balance")+" payment proof submitted",p.poNumber+": Review the buyer’s payment proof.",id);
 }
 static String proofType(byte[] b){if(b.length>=5&&b[0]==37&&b[1]==80&&b[2]==68&&b[3]==70&&b[4]==45)return "application/pdf";if(b.length>=8&&(b[0]&255)==137&&b[1]==80&&b[2]==78&&b[3]==71&&b[4]==13&&b[5]==10&&b[6]==26&&b[7]==10)return "image/png";if(b.length>=3&&(b[0]&255)==255&&(b[1]&255)==216&&(b[2]&255)==255)return "image/jpeg";return null;}
 @Transactional public void review(UUID id,String stage,boolean verified,String remarks){boolean a=advance(stage);var p=order(id,true,"SUPPLIER");payable(p,a);state("SUBMITTED".equals(status(p,a)),"No pending proof");if(!verified)require(remarks!=null&&!remarks.isBlank()&&remarks.length()<=1000,"Enter rejection remarks");String next=verified?"VERIFIED":"REJECTED";if(a){p.advancePaymentStatus=next;p.advancePaymentVerifiedAt=verified?now():null;p.advancePaymentRejectionReason=verified?null:remarks.trim();}else{p.finalPaymentStatus=next;p.finalPaymentVerifiedAt=verified?now():null;p.finalPaymentRejectionReason=verified?null:remarks.trim();}notifyAfterCommit(p.buyerCompanyId,(a?"Advance":"Balance")+" payment proof "+(verified?"verified":"rejected"),p.poNumber+(verified?": Payment confirmed.":": "+remarks.trim()),id); }
 @Transactional(readOnly=true) public ResponseEntity<byte[]> proof(UUID id,String stage){boolean a=advance(stage);var p=order(id,false,"BUYER","SUPPLIER","ADMIN");byte[] data=a?p.advancePaymentProof:p.finalPaymentProof;if(data==null)throw notFound();return download(data,a?p.advancePaymentContentType:p.finalPaymentContentType,a?p.advancePaymentFilename:p.finalPaymentFilename);}
 @Transactional(readOnly=true) public ResponseEntity<byte[]> purchaseOrder(UUID id){var p=order(id,false,"BUYER","SUPPLIER","ADMIN");var lines=new ArrayList<String>();lines.add("FabBid - Purchase Order "+p.poNumber);lines.add("Date: "+p.orderDate);lines.add("Buyer: "+Objects.toString(p.invoiceBuyerName,Objects.toString(access.eligibility(p.buyerCompanyId).get("companyName"),p.buyerCompanyId.toString())));lines.add("Supplier: "+Objects.toString(p.invoiceSupplierName,Objects.toString(access.eligibility(p.supplierCompanyId).get("companyName"),p.supplierCompanyId.toString())));lines.add("Delivery address: "+p.deliveryAddress);lines.add("Expected delivery: "+Objects.toString(p.expectedDeliveryDate,"Not specified"));for(var item:items.findAllByPurchaseOrderId(id))lines.add(item.itemName+" | Qty "+item.quantity+" | Unit "+item.unitPrice+" | Total "+item.totalPrice);lines.add("Total: "+p.currencyCode+" "+p.totalValue);lines.add("Advance (30%): "+p.currencyCode+" "+summary(p,true).get("amount"));lines.add("Balance (70%): "+p.currencyCode+" "+summary(p,false).get("amount"));lines.add("Advance verified before manufacturing; balance verified before dispatch.");lines.add("Cancellation locked after advance proof submission.");return download(InvoicePdf.create(lines),"application/pdf",p.poNumber+".pdf");}
 @Transactional(readOnly=true) public ResponseEntity<byte[]> invoice(UUID id,String stage){boolean a=advance(stage);var p=order(id,false,"BUYER","SUPPLIER","ADMIN");available(p,a);var m=summary(p,a);var lines=new ArrayList<String>();lines.add("FabBid - "+(a?"Advance":"Balance")+" payment request");lines.add("Not a statutory tax invoice");lines.add("Invoice: "+m.get("invoiceNumber"));lines.add("Purchase order: "+p.poNumber);lines.add("Generated: "+m.get("invoiceGeneratedAt"));lines.add("Buyer: "+Objects.toString(p.invoiceBuyerName,p.buyerCompanyId.toString()));lines.add("Supplier: "+Objects.toString(p.invoiceSupplierName,p.supplierCompanyId.toString()));lines.add("Total: "+p.currencyCode+" "+p.totalValue);lines.add("Amount due ("+(a?"30":"70")+"%): "+p.currencyCode+" "+m.get("amount"));lines.add(a?"Pay before manufacturing.":"Pay before dispatch.");lines.add("Payments occur externally. Upload receipt in FabBid.");for(var item:items.findAllByPurchaseOrderId(id))lines.add(item.itemName+" | Qty "+item.quantity+" | "+p.currencyCode+" "+item.totalPrice);return download(InvoicePdf.create(lines),"application/pdf",m.get("invoiceNumber")+".pdf");}
 private ResponseEntity<byte[]> download(byte[] data,String type,String name){return ResponseEntity.ok().contentType(MediaType.parseMediaType(type)).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(name).build().toString()).header("X-Content-Type-Options","nosniff").body(data);}
}
