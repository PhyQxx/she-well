package com.shewell.config;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 使用隔离环境和实际 YAML 验证专属变量优先级，不启动应用或连接数据库。
 */
class SheWellEnvironmentPostProcessorTest {

    @Test
    void dedicatedVariablesOverrideOtherProjectsGenericEnvironment() throws Exception {
        StandardEnvironment env = environment(Map.ofEntries(
                Map.entry("SERVER_PORT", "1111"),
                Map.entry("SPRING_DATASOURCE_URL", "jdbc:mysql://other.invalid/db"),
                Map.entry("SPRING_DATASOURCE_USERNAME", "other"),
                Map.entry("SPRING_DATA_REDIS_DATABASE", "14"),
                Map.entry("SPRING_DATA_REDIS_PASSWORD", "other-password"),
                Map.entry("JWT_SECRET", "other-secret"),
                Map.entry("FTP_HOST", "other.invalid"),
                Map.entry("KNIFE4J_ENABLE", "true"),
                Map.entry("SPRINGDOC_SWAGGER_UI_ENABLED", "true"),
                Map.entry("SHE_WELL_SERVER_PORT", "19097"),
                Map.entry("SHE_WELL_DB_URL", "jdbc:mysql://fixture.invalid/she_well"),
                Map.entry("SHE_WELL_DB_USERNAME", "fixture-user"),
                Map.entry("SHE_WELL_REDIS_DATABASE", "11"),
                Map.entry("SHE_WELL_REDIS_PASSWORD", ""),
                Map.entry("SHE_WELL_JWT_SECRET", "fixture-only-secret"),
                Map.entry("SHE_WELL_FTP_HOST", "fixture.invalid"),
                Map.entry("SHE_WELL_SWAGGER_ENABLED", "false")
        ));

        assertThat(env.getProperty("server.port")).isEqualTo("19097");
        assertThat(env.getProperty("spring.datasource.url")).isEqualTo("jdbc:mysql://fixture.invalid/she_well");
        assertThat(env.getProperty("spring.datasource.username")).isEqualTo("fixture-user");
        assertThat(env.getProperty("spring.data.redis.database")).isEqualTo("11");
        assertThat(env.getProperty("spring.data.redis.password")).isEmpty();
        assertThat(env.getProperty("jwt.secret")).isEqualTo("fixture-only-secret");
        assertThat(env.getProperty("ftp.host")).isEqualTo("fixture.invalid");
        assertThat(env.getProperty("knife4j.enable")).isEqualTo("false");
        assertThat(env.getProperty("springdoc.api-docs.enabled")).isEqualTo("false");
        assertThat(env.getProperty("springdoc.swagger-ui.enabled")).isEqualTo("false");
    }

    @Test
    void existingLocalDefaultsRemainWhenNoDedicatedEnvironmentIsSet() throws Exception {
        StandardEnvironment env = environment(Map.of());
        assertThat(env.getProperty("server.port")).isEqualTo("8097");
        assertThat(env.getProperty("spring.data.redis.database")).isEqualTo("0");
        assertThat(env.getProperty("ftp.base-path")).isEqualTo("/");
        assertThat(env.getProperty("knife4j.enable")).isEqualTo("true");
    }

    private StandardEnvironment environment(Map<String, String> values) throws Exception {
        StandardEnvironment env = new StandardEnvironment();
        env.getPropertySources().remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        env.getPropertySources().replace(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                new SystemEnvironmentPropertySource(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                        new HashMap<>(values)));
        for (var source : new YamlPropertySourceLoader().load("sheWellYaml",
                new ClassPathResource("application.yml"))) {
            env.getPropertySources().addLast(source);
        }
        new SheWellEnvironmentPostProcessor().postProcessEnvironment(env,
                new SpringApplication(SheWellEnvironmentPostProcessor.class));
        return env;
    }
}
