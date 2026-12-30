package com.fabbid.procurement.common.util;
import com.fabbid.procurement.common.exception.ApiException;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RequestValidationTest {
 @Test void requiredAddress(){assertEquals("Plant 1",RequestValidation.required(Map.of("deliveryLocation","Plant 1"),"deliveryLocation",500));assertThrows(ApiException.class,()->RequestValidation.required(Map.of("deliveryLocation"," "),"deliveryLocation",500));}
 @Test void bidOrPriceLimits(){assertEquals(0,new BigDecimal("12.34").compareTo(RequestValidation.decimal(Map.of("amount","12.34"),"amount",18,2,true,true)));assertThrows(ApiException.class,()->RequestValidation.decimal(Map.of("amount","-1"),"amount",18,2,true,true));assertThrows(ApiException.class,()->RequestValidation.decimal(Map.of("amount","1.001"),"amount",18,2,true,true));}
}
