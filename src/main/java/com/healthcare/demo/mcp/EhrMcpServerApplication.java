package com.healthcare.demo.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class EhrMcpServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EhrMcpServerApplication.class, args);
    }

    @Bean
    public ToolCallbackProvider ehrToolCallbackProvider(EhrTools ehrTools) {
        return MethodToolCallbackProvider.builder().toolObjects(ehrTools).build();
    }
}
