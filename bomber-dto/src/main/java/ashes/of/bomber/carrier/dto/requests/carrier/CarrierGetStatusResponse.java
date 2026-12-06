package ashes.of.bomber.carrier.dto.requests.carrier;

import ashes.of.bomber.carrier.dto.flight.TestGroupDto;
import ashes.of.bomber.carrier.dto.flight.TestSuiteDto;

import java.util.List;

public record CarrierGetStatusResponse(String id, List<TestGroupDto> testGroups, List<TestSuiteDto> testSuites) {
}
