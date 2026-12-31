package com.fabbid.discovery;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import static org.junit.jupiter.api.Assertions.*;
class DiscoveryConfigurationTest {
 @Test void discoveryBootstrapAnnotations(){assertTrue(DiscoveryServerApplication.class.isAnnotationPresent(EnableEurekaServer.class));assertTrue(DiscoveryServerApplication.class.isAnnotationPresent(SpringBootApplication.class));}

 private org.springframework.core.env.PropertySource<?> config() throws Exception {return new org.springframework.boot.env.YamlPropertySourceLoader().load("discovery",new org.springframework.core.io.ClassPathResource("application.yml")).get(0);}
 @Test void notRegisteredWithItself() throws Exception {assertEquals(false,config().getProperty("eureka.client.register-with-eureka"));}
 @Test void noRegistryFetch() throws Exception {assertEquals(false,config().getProperty("eureka.client.fetch-registry"));}
 @Test void serverAddressExternalized() throws Exception {assertEquals("${SERVER_ADDRESS}",config().getProperty("server.address"));}
 @Test void serverPortExternalized() throws Exception {assertEquals("${SERVER_PORT}",config().getProperty("server.port"));}
 @Test void healthProbesEnabled() throws Exception {assertEquals(true,config().getProperty("management.endpoint.health.probes.enabled"));}

}
