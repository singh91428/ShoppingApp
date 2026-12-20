package com.closet.inventory.infrastructure.web;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.servlet.config.annotation.*;
import java.nio.file.Path;
@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final String uploadDir;
    public WebConfig(@Value("${app.upload-dir:uploads}") String uploadDir) { this.uploadDir=uploadDir; }
    @Override public void addCorsMappings(CorsRegistry registry) { registry.addMapping("/api/**").allowedOrigins("http://localhost:5173").allowedMethods("GET","POST","PUT","PATCH","DELETE","OPTIONS").allowCredentials(true).allowedHeaders("Content-Type","X-XSRF-TOKEN"); }
    @Override public void addResourceHandlers(ResourceHandlerRegistry registry) { registry.addResourceHandler("/uploads/**").addResourceLocations(Path.of(uploadDir).toAbsolutePath().normalize().toUri().toString()+"/"); }
}
