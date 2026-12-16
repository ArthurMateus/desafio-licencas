package com.desafio.licencas.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// CORS: por segurança, o navegador bloqueia uma página de localhost:5173 que chama
// uma API em localhost:8080 (portas diferentes = "origens" diferentes).
// Aqui a API avisa ao navegador que o frontend React tem permissão.
//
// Com o proxy do Vite (frontend/vite.config.js) isso nem seria necessário, mas deixa
// a API pronta para um frontend que chame http://localhost:8080 direto.
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE");
    }
}
