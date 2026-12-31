package com.fabbid.procurement.common.security;
import com.fabbid.procurement.common.feign.IdentityClient;
import com.fabbid.procurement.common.security.Actor;
import com.fabbid.procurement.common.exception.ApiException;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CompanyAccessPolicyScenariosTest {
  private final IdentityClient client=mock(IdentityClient.class);
  private final CompanyAccessPolicy policy=new CompanyAccessPolicy(client);
  private final UUID id=UUID.randomUUID();
  private final Actor actor=new Actor("COMPANY",id,"SUPPLIER",null,null,Long.MAX_VALUE);
  private void company(String status,String role,String verification) {when(client.eligibility(id)).thenReturn(Map.of("status",status,"companyRole",role,"verificationStatus",verification));}
  @Nested class PositiveTests {
    @Test void approvedActive() {company("ACTIVE","SUPPLIER","APPROVED");assertTrue(policy.eligible(id));assertNotNull(policy.active(actor,true,"SUPPLIER"));}
    @Test void unverifiedAllowedOnlyWhenNotRequired() {company("ACTIVE","SUPPLIER","PENDING");assertNotNull(policy.active(actor,false,"SUPPLIER"));}
  }
  @Nested class NegativeTests {
    @Test void inactiveDenied() {company("INACTIVE","SUPPLIER","APPROVED");assertFalse(policy.eligible(id));assertThrows(ApiException.class,()->policy.active(actor,true,"SUPPLIER"));}
    @Test void pendingDenied() {company("ACTIVE","SUPPLIER","PENDING");assertThrows(ApiException.class,()->policy.active(actor,true,"SUPPLIER"));}
    @Test void rejectedDenied() {company("ACTIVE","SUPPLIER","REJECTED");assertThrows(ApiException.class,()->policy.active(actor,true,"SUPPLIER"));}
    @Test void roleMismatchDenied() {company("ACTIVE","BUYER","APPROVED");assertThrows(ApiException.class,()->policy.active(actor,true,"SUPPLIER"));}
    @Test void actorRoleCheckedBeforeRemoteCall() {assertThrows(ApiException.class,()->policy.active(actor,true,"BUYER"));verifyNoInteractions(client);}
  }
  @Nested class EdgeTests {
    @Test void incompleteEligibilityDenied() {when(client.eligibility(id)).thenReturn(Map.of());assertThrows(ApiException.class,()->policy.active(actor,true,"SUPPLIER"));}
    @Test void unavailableOwnerPropagates() {when(client.eligibility(id)).thenThrow(new IllegalStateException("unavailable"));assertThrows(IllegalStateException.class,()->policy.active(actor,true,"SUPPLIER"));}
  }
}
