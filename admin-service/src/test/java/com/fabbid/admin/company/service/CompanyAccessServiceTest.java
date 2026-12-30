package com.fabbid.admin.company.service;
import com.fabbid.admin.company.feign.CompanyClient;
import com.fabbid.admin.common.security.Actor;
import com.fabbid.admin.common.exception.ApiException;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CompanyAccessServiceTest {
 @Test void eligibleAndRejected(){CompanyClient client=mock(CompanyClient.class);UUID id=UUID.randomUUID();Actor actor=new Actor("COMPANY",id,"ADMIN",null,null,Long.MAX_VALUE);CompanyAccessService service=new CompanyAccessService(client);when(client.eligibility(id)).thenReturn(Map.of("status","ACTIVE","companyRole","ADMIN","verificationStatus","APPROVED"));assertTrue(service.eligible(id));assertNotNull(service.active(actor,true,"ADMIN"));when(client.eligibility(id)).thenReturn(Map.of("status","ACTIVE","companyRole","ADMIN","verificationStatus","REJECTED"));assertThrows(ApiException.class,()->service.active(actor,true,"ADMIN"));}
 @Test void serviceFailurePropagates(){CompanyClient client=mock(CompanyClient.class);UUID id=UUID.randomUUID();when(client.eligibility(id)).thenThrow(new IllegalStateException("Service down"));assertThrows(IllegalStateException.class,()->new CompanyAccessService(client).eligible(id));}
}
