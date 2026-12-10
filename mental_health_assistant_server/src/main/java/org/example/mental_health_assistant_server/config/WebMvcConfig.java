package org.example.mental_health_assistant_server.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Value("${file.upload-dir:./src/main/java/org/example/mental_health_assistant_server/uploads}")
    private String localUploadCoverImageDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String path = new File(localUploadCoverImageDir).getAbsolutePath().replace("\\", "/");
        registry.addResourceHandler("/api/uploads/images/covers/**").addResourceLocations("file:" + path + "/");
    }
}
