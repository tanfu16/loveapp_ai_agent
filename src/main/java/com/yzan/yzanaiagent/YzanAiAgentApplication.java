package com.yzan.yzanaiagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = {
        org.springframework.ai.model.ollama.autoconfigure.OllamaChatAutoConfiguration.class,
})
public class YzanAiAgentApplication {
    public static void main(String[] args) {
        SpringApplication.run(YzanAiAgentApplication.class, args);
    }
}
