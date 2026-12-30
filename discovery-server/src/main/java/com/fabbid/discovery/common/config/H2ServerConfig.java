package com.fabbid.discovery.common.config;

import java.nio.file.*;
import org.h2.tools.Server;
import org.springframework.context.annotation.*;

@Configuration
public class H2ServerConfig {
  @Bean(destroyMethod = "stop")
  Server h2() throws Exception {
    String path =
        System.getenv()
            .getOrDefault(
                "H2_DATA_DIR",
                Path.of(System.getProperty("user.home"), ".fabbid", "data").toString());
    Files.createDirectories(Path.of(path));
    System.setProperty("h2.bindAddress", "localhost");
    return Server.createTcpServer(
            "-tcpPort",
            System.getenv().getOrDefault("H2_PORT", "9092"),
            "-baseDir",
            Path.of(path).toAbsolutePath().toString(),
            "-ifNotExists")
        .start();
  }
}
