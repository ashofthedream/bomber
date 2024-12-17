package ashes.of.bomber.carrier.mappers;

import ashes.of.bomber.carrier.dto.flight.TestGroupDto;
import ashes.of.bomber.core.TestGroup;

public class TestSuiteGroupMapper {

    public static TestGroupDto toDto(TestGroup testGroup) {
        var testSuites = testGroup.testSuites().stream()
                .map(TestSuiteMapper::toDto)
                .toList();

        return new TestGroupDto(testGroup.name(), testSuites);
    }
}
