package com.shewell.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;

/**
 * 将 SheWell 专属环境变量映射到 Spring Boot 的标准配置属性。
 * 避免同一部署主机的通用环境变量覆盖已经明确配置的本项目值。
 */
public class SheWellEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String SOURCE_NAME = "sheWellProjectEnvironment";
    private static final Map<String, List<String>> BINDINGS = Map.ofEntries(
            Map.entry("SERVER_PORT", List.of("server.port")),
            Map.entry("DB_URL", List.of("spring.datasource.url")),
            Map.entry("DB_USERNAME", List.of("spring.datasource.username")),
            Map.entry("DB_PASSWORD", List.of("spring.datasource.password")),
            Map.entry("REDIS_HOST", List.of("spring.data.redis.host")),
            Map.entry("REDIS_PORT", List.of("spring.data.redis.port")),
            Map.entry("REDIS_PASSWORD", List.of("spring.data.redis.password")),
            Map.entry("REDIS_DATABASE", List.of("spring.data.redis.database")),
            Map.entry("JWT_SECRET", List.of("jwt.secret")),
            Map.entry("JWT_TTL", List.of("jwt.ttl")),
            Map.entry("FTP_HOST", List.of("ftp.host")),
            Map.entry("FTP_PORT", List.of("ftp.port")),
            Map.entry("FTP_USERNAME", List.of("ftp.username")),
            Map.entry("FTP_PASSWORD", List.of("ftp.password")),
            Map.entry("FTP_BASE_PATH", List.of("ftp.base-path")),
            Map.entry("FTP_URL_PREFIX", List.of("ftp.url-prefix")),
            Map.entry("SWAGGER_ENABLED", List.of("knife4j.enable",
                    "springdoc.api-docs.enabled", "springdoc.swagger-ui.enabled"))
    );

    /**
     * 只读取真正传入的专属环境变量，不读取其他项目的变量作为兼容回退。
     * 将显式配置放在通用系统环境之前，同时保留命令行和 JVM 参数的优先级。
     *
     * @param environment 当前 Spring 环境
     * @param application 当前应用
     */
    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String envSource = StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME;
        PropertySource<?> systemEnvironment = environment.getPropertySources().get(envSource);
        if (systemEnvironment == null) {
            return;
        }
        Map<String, Object> properties = new LinkedHashMap<>();
        BINDINGS.forEach((key, targets) -> {
            Object value = systemEnvironment.getProperty("SHE_WELL_" + key);
            // 空密码是合法的显式设置，不能丢弃。
            if (value != null) {
                targets.forEach(target -> properties.put(target, value));
            }
        });
        if (!properties.isEmpty()) {
            environment.getPropertySources().addBefore(envSource,
                    new MapPropertySource(SOURCE_NAME, properties));
        }
    }

    /**
     * 在常规环境准备阶段安装专属映射。
     *
     * @return 执行顺序
     */
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 11;
    }
}
