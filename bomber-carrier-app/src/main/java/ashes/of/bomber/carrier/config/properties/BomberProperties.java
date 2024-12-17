package ashes.of.bomber.carrier.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties("bomber")
public record BomberProperties(List<String> sinks, List<String> watchers, List<String> tests) {
}
