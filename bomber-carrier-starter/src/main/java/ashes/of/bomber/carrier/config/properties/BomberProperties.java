package ashes.of.bomber.carrier.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties("bomber")
public record BomberProperties(List<String> sinks, List<String> watchers, List<String> tests, ScanProperties scan) {
}
