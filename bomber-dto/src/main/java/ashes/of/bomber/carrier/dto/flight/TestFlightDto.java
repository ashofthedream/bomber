package ashes.of.bomber.carrier.dto.flight;

import java.util.List;

public record TestFlightDto(Long id, List<TestSuiteDto> testSuites) {
}
