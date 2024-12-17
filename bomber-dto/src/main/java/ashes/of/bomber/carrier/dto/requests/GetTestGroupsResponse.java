package ashes.of.bomber.carrier.dto.requests;

import ashes.of.bomber.carrier.dto.flight.TestGroupDto;

import java.util.List;

public record GetTestGroupsResponse(List<TestGroupDto> testGroups) {
}
