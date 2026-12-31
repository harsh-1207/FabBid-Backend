package com.fabbid.admin.company.service;
import com.fabbid.admin.company.feign.CompanyClient;
import com.fabbid.admin.common.security.Actor;
import com.fabbid.admin.common.exception.ApiException;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CompanyAccessServiceScenariosTest {
  private final CompanyClient client=mock(CompanyClient.class);
  private final CompanyAccessService policy=new CompanyAccessService(client);
  private final UUID id=UUID.randomUUID();
  private final Actor actor=new Actor("COMPANY",id,"ADMIN",null,null,Long.MAX_VALUE);
  private void company(String status,String role,String verification) {when(client.eligibility(id)).thenReturn(Map.of("status",status,"companyRole",role,"verificationStatus",verification));}
  @Nested class PositiveTests {
    @Test void approvedActive() {company("ACTIVE","ADMIN","APPROVED");assertTrue(policy.eligible(id));assertNotNull(policy.active(actor,true,"ADMIN"));}
    @Test void unverifiedAllowedOnlyWhenNotRequired() {company("ACTIVE","ADMIN","PENDING");assertNotNull(policy.active(actor,false,"ADMIN"));}
  }
  @Nested class NegativeTests {
    @Test void inactiveDenied() {company("INACTIVE","ADMIN","APPROVED");assertFalse(policy.eligible(id));assertThrows(ApiException.class,()->policy.active(actor,true,"ADMIN"));}
    @Test void pendingDenied() {company("ACTIVE","ADMIN","PENDING");assertThrows(ApiException.class,()->policy.active(actor,true,"ADMIN"));}
    @Test void rejectedDenied() {company("ACTIVE","ADMIN","REJECTED");assertThrows(ApiException.class,()->policy.active(actor,true,"ADMIN"));}
    @Test void roleMismatchDenied() {company("ACTIVE","BUYER","APPROVED");assertThrows(ApiException.class,()->policy.active(actor,true,"ADMIN"));}
    @Test void actorRoleCheckedBeforeRemoteCall() {assertThrows(ApiException.class,()->policy.active(actor,true,"BUYER"));verifyNoInteractions(client);}
  }
  @Nested class EdgeTests {
    @Test void incompleteEligibilityDenied() {when(client.eligibility(id)).thenReturn(Map.of());assertThrows(ApiException.class,()->policy.active(actor,true,"ADMIN"));}
    @Test void unavailableOwnerPropagates() {when(client.eligibility(id)).thenThrow(new IllegalStateException("unavailable"));assertThrows(IllegalStateException.class,()->policy.active(actor,true,"ADMIN"));}
  }
}
