package com.fabbid.identity.common.util;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RegistrationRulesTest {
 @Test void password(){assertTrue(RegistrationRules.password("FabBidTest!123"));assertTrue(RegistrationRules.password("fabbidtest!123"));assertTrue(RegistrationRules.password("FABBIDTEST!123"));assertFalse(RegistrationRules.password("fabbidtest123"));assertFalse(RegistrationRules.password("FabBid!123"+"é".repeat(35)));}
 @Test void identifiers(){assertTrue(RegistrationRules.registration("U28999HR2020PTC123456"));assertTrue(RegistrationRules.registration("AAA-1234"));assertFalse(RegistrationRules.registration("1234"));assertFalse(RegistrationRules.gst("INVALID"));}
}
