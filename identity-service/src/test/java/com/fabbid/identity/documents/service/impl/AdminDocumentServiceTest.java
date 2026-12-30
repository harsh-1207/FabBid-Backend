package com.fabbid.identity.documents.service.impl;
import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.enums.*;
import com.fabbid.identity.companies.repository.CompanyRepository;
import com.fabbid.identity.companies.service.CompanyService;
import com.fabbid.identity.documents.entity.CompanyDocument;
import com.fabbid.identity.documents.enums.*;
import com.fabbid.identity.documents.repository.CompanyDocumentRepository;
import com.fabbid.identity.documents.service.DocumentService;
import com.fabbid.identity.documents.dto.request.DocumentReviewRequest;
import com.fabbid.identity.notifications.repository.NotificationRepository;
import com.fabbid.identity.common.security.Actor;
import com.fabbid.identity.common.exception.ApiException;
import jakarta.persistence.EntityManager;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class AdminDocumentServiceTest {
 private CompanyRepository companies=mock(CompanyRepository.class);private CompanyDocumentRepository docs=mock(CompanyDocumentRepository.class);private DocumentService documents=mock(DocumentService.class);private CompanyService companyService=mock(CompanyService.class);private AdminDocumentServiceImpl service;
 private Company admin=new Company(),company=new Company();private CompanyDocument current=new CompanyDocument(),other=new CompanyDocument(),third=new CompanyDocument();
 @BeforeEach void setup(){admin.companyRole=CompanyRole.ADMIN;admin.status=CompanyStatus.ACTIVE;company.verificationStatus=VerificationStatus.PENDING;current.documentType=CompanyDocumentType.GST_CERTIFICATE;current.documentStatus=DocumentStatus.PENDING;other.documentStatus=DocumentStatus.ACCEPTED;third.documentStatus=DocumentStatus.ACCEPTED;current.companyId=company.id;when(companies.findById(admin.id)).thenReturn(Optional.of(admin));when(companies.findLockedById(company.id)).thenReturn(Optional.of(company));when(documents.doc(company.id,current.id)).thenReturn(current);when(docs.findAllByCompanyId(company.id)).thenReturn(List.of(current,other,third));service=new AdminDocumentServiceImpl(companies,mock(FileStorageService.class),docs,mock(NotificationRepository.class),documents,companyService);ReflectionTestUtils.setField(service,"entityManager",mock(EntityManager.class));Actor actor=new Actor("COMPANY",admin.id,"ADMIN",null,null,Long.MAX_VALUE);SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(actor,null,List.of()));}
 @AfterEach void clear(){SecurityContextHolder.clearContext();}
 @Test void lastAcceptedVerifies(){current.reviewRemarks="Old remarks";service.review(company.id,current.id,new DocumentReviewRequest(DocumentStatus.ACCEPTED,null,null,current.version));assertNull(current.reviewRemarks);verify(companyService).verification(company,VerificationStatus.APPROVED,CompanyVerificationAction.APPROVED,admin.id,null);}
 @Test void lastRejectedRejectsCompany(){service.review(company.id,current.id,new DocumentReviewRequest(DocumentStatus.REJECTED,"Unreadable",null,current.version));verify(companyService).verification(eq(company),eq(VerificationStatus.REJECTED),eq(CompanyVerificationAction.REJECTED),eq(admin.id),anyString());}
 @Test void pendingDocumentPreventsDecision(){third.documentStatus=DocumentStatus.PENDING;service.review(company.id,current.id,new DocumentReviewRequest(DocumentStatus.ACCEPTED,null,null,current.version));verifyNoInteractions(companyService);}
 @Test void alreadyReviewedCannotChange(){current.documentStatus=DocumentStatus.ACCEPTED;assertThrows(ApiException.class,()->service.review(company.id,current.id,new DocumentReviewRequest(DocumentStatus.REJECTED,"Reason",null,current.version)));}
}
