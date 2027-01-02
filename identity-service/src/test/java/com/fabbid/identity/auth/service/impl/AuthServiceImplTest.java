package com.fabbid.identity.auth.service.impl;

import com.fabbid.identity.auth.dto.request.*;
import com.fabbid.identity.common.exception.ApiException;
import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.enums.*;
import com.fabbid.identity.companies.repository.CompanyRepository;
import com.fabbid.identity.notifications.repository.NotificationRepository;
import org.junit.jupiter.api.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceImplTest {
  private final CompanyRepository companies = mock(CompanyRepository.class);
  private final PasswordEncoder passwords = mock(PasswordEncoder.class);
  private final NotificationRepository notifications = mock(NotificationRepository.class);
  private AuthServiceImpl service;
  private static final String GST = "06AAACX6101A1Z1";
  private static final String CIN = "U28999HR2020PTC910001";
  private static final String PASSWORD = "testPassword!1";
  @BeforeEach void setup() { when(passwords.encode(anyString())).thenReturn("hash"); service = new AuthServiceImpl(companies,passwords,"j".repeat(32),notifications); }
  private RegisterRequest request(CompanyRole role, Industry industry,String email,String password,String gst,String cin) {
    return new RegisterRequest("Test company",role,email,password,gst,cin,industry,null,null,null,null,null,null,null,"India");
  }
  private RegisterRequest valid() { return request(CompanyRole.BUYER,Industry.STEEL,"test@example.test",PASSWORD,GST,CIN); }
  private Company activeCompany() { Company c=new Company();c.companyRole=CompanyRole.BUYER;c.passwordHash="hash";c.companyName="Test company";return c; }
  @Nested class PositiveTests {
    @Test void registersBuyer() { var result=service.register(valid());assertEquals(CompanyRole.BUYER,result.companyRole());assertEquals("UPLOAD_DOCUMENTS",result.nextStep());verify(companies).saveAndFlush(any(Company.class)); }
    @Test void registersSupplier() { assertEquals(CompanyRole.SUPPLIER,service.register(request(CompanyRole.SUPPLIER,Industry.STEEL,"supplier@example.test",PASSWORD,GST,CIN)).companyRole()); }
    @Test void loginIssuesAccessAndRefresh() { var c=activeCompany();when(companies.findFirstByEmail("test@example.test")).thenReturn(c);when(passwords.matches(PASSWORD,"hash")).thenReturn(true);var result=service.login(new LoginRequest("test@example.test",PASSWORD));assertNotNull(result.accessToken());assertNotNull(result.refreshToken());assertNotNull(c.lastLoginAt); }
    @Test void reviewTokenCoversAtLeastOneHour() throws Exception {
      var c=activeCompany();when(companies.findFirstByEmail("test@example.test")).thenReturn(c);
      when(passwords.matches(PASSWORD,"hash")).thenReturn(true);
      var result=service.login(new LoginRequest("test@example.test",PASSWORD));
      var claims=com.nimbusds.jwt.SignedJWT.parse(result.accessToken()).getJWTClaimsSet();
      assertEquals(4500,result.expiresIn());
      assertEquals(4500_000L,claims.getExpirationTime().getTime()-claims.getIssueTime().getTime());
    }
    @Test void refreshRotatesToken() { var c=activeCompany();when(companies.findFirstByEmail("test@example.test")).thenReturn(c);when(companies.findById(c.id)).thenReturn(Optional.of(c));when(passwords.matches(PASSWORD,"hash")).thenReturn(true);var first=service.login(new LoginRequest("test@example.test",PASSWORD));var refreshed=service.refresh(first.refreshToken());assertNotEquals(first.refreshToken(),refreshed.refreshToken());assertThrows(ApiException.class,()->service.refresh(first.refreshToken())); }
  }
  @Nested class NegativeTests {
    @Test void duplicateGst() { when(companies.existsByGstNumber(GST)).thenReturn(true);var ex=assertThrows(ApiException.class,()->service.register(valid()));assertEquals(409,ex.status);assertEquals("GST number already exists",ex.getMessage());verify(companies,never()).saveAndFlush(any()); }
    @Test void duplicateRegistration() { when(companies.existsByRegistrationNumber(CIN)).thenReturn(true);var ex=assertThrows(ApiException.class,()->service.register(valid()));assertEquals(409,ex.status);assertEquals("Registration number already exists",ex.getMessage());verify(companies,never()).saveAndFlush(any()); }
    @Test void duplicateEmail() { when(companies.findFirstByEmail("test@example.test")).thenReturn(activeCompany());assertEquals("Email already registered",assertThrows(ApiException.class,()->service.register(valid())).getMessage()); }
    @Test void invalidGst() { assertThrows(ApiException.class,()->service.register(request(CompanyRole.BUYER,Industry.STEEL,"test@example.test",PASSWORD,"BAD",CIN))); }
    @Test void invalidCin() { assertThrows(ApiException.class,()->service.register(request(CompanyRole.BUYER,Industry.STEEL,"test@example.test",PASSWORD,GST,"BAD"))); }
    @Test void noPublicAdmin() { assertThrows(ApiException.class,()->service.register(request(CompanyRole.ADMIN,null,"test@example.test",PASSWORD,GST,CIN))); }
    @Test void supplierNeedsIndustry() { assertThrows(ApiException.class,()->service.register(request(CompanyRole.SUPPLIER,null,"test@example.test",PASSWORD,GST,CIN))); }
    @Test void invalidEmail() { assertThrows(ApiException.class,()->service.register(request(CompanyRole.BUYER,Industry.STEEL,"bad-email",PASSWORD,GST,CIN))); }
    @Test void incorrectPassword() { when(companies.findFirstByEmail("test@example.test")).thenReturn(activeCompany());assertEquals(401,assertThrows(ApiException.class,()->service.login(new LoginRequest("test@example.test","wrong"))).status); }
    @Test void unknownAccount() { assertEquals(401,assertThrows(ApiException.class,()->service.login(new LoginRequest("test@example.test",PASSWORD))).status); }
    @Test void disabledAccount() { var c=activeCompany();c.status=CompanyStatus.INACTIVE;when(companies.findFirstByEmail("test@example.test")).thenReturn(c);when(passwords.matches(PASSWORD,"hash")).thenReturn(true);assertEquals(401,assertThrows(ApiException.class,()->service.login(new LoginRequest("test@example.test",PASSWORD))).status); }
    @Test void invalidRefreshToken() { assertEquals(401,assertThrows(ApiException.class,()->service.refresh("unknown")).status); }
  }
  @Nested class EdgeTests {
    @Test void normalizesGstCinAndEmail() { service.register(request(CompanyRole.BUYER,Industry.STEEL,"TEST@EXAMPLE.TEST",PASSWORD,GST.toLowerCase(Locale.ROOT),CIN.toLowerCase(Locale.ROOT)));verify(companies).existsByGstNumber(GST);verify(companies).existsByRegistrationNumber(CIN);verify(companies).findFirstByEmail("test@example.test"); }
    @Test void longPasswordRejectedBeforeLookup() { assertEquals(401,assertThrows(ApiException.class,()->service.login(new LoginRequest("test@example.test","a".repeat(73)))).status);verifyNoInteractions(companies); }
    @Test void revokedRefreshCannotBeReused() { var c=activeCompany();when(companies.findFirstByEmail("test@example.test")).thenReturn(c);when(passwords.matches(PASSWORD,"hash")).thenReturn(true);var token=service.login(new LoginRequest("test@example.test",PASSWORD)).refreshToken();service.revoke(token);assertThrows(ApiException.class,()->service.refresh(token)); }
    @Test void refreshAfterAccountDisabled() { var c=activeCompany();when(companies.findFirstByEmail("test@example.test")).thenReturn(c);when(passwords.matches(PASSWORD,"hash")).thenReturn(true);var token=service.login(new LoginRequest("test@example.test",PASSWORD)).refreshToken();c.status=CompanyStatus.INACTIVE;when(companies.findById(c.id)).thenReturn(Optional.of(c));assertThrows(ApiException.class,()->service.refresh(token)); }
  }
}
