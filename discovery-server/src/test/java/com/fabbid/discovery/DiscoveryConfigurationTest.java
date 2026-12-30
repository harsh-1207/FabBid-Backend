package com.fabbid.discovery;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import static org.junit.jupiter.api.Assertions.*;
class DiscoveryConfigurationTest {
 @Test void discoveryBootstrapAnnotations(){assertTrue(DiscoveryServerApplication.class.isAnnotationPresent(EnableEurekaServer.class));assertTrue(DiscoveryServerApplication.class.isAnnotationPresent(SpringBootApplication.class));}
}
