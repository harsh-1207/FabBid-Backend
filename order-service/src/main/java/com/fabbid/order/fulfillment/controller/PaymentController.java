package com.fabbid.order.fulfillment.controller;
import com.fabbid.order.fulfillment.service.impl.PaymentService;
import java.util.*;
import java.io.IOException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
@RestController
@RequestMapping("/api/v1/orders/{id}/payments")
public class PaymentController {
 private final PaymentService payments; public PaymentController(PaymentService payments){this.payments=payments;}
 public record Review(boolean verified,String remarks){}
 @GetMapping("/purchase-order") public ResponseEntity<byte[]> purchaseOrder(@PathVariable UUID id){return payments.purchaseOrder(id);}
 @GetMapping public Map<String,Object> details(@PathVariable UUID id){return payments.details(id);}
 @PostMapping(value="/{stage}/proof",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @ResponseStatus(HttpStatus.NO_CONTENT) public void submit(@PathVariable UUID id,@PathVariable String stage,@RequestParam String reference,@RequestParam MultipartFile file)throws IOException{payments.submit(id,stage,reference,file);}
 @PostMapping("/{stage}/review") @ResponseStatus(HttpStatus.NO_CONTENT) public void review(@PathVariable UUID id,@PathVariable String stage,@RequestBody Review body){payments.review(id,stage,body.verified(),body.remarks());}
 @GetMapping("/{stage}/proof") public ResponseEntity<byte[]> proof(@PathVariable UUID id,@PathVariable String stage){return payments.proof(id,stage);}
 @GetMapping("/{stage}/invoice") public ResponseEntity<byte[]> invoice(@PathVariable UUID id,@PathVariable String stage){return payments.invoice(id,stage);}
}
