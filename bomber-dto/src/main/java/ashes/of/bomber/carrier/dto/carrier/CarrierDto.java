package ashes.of.bomber.carrier.dto.carrier;

import ashes.of.bomber.carrier.dto.flight.TestGroupDto;
import ashes.of.bomber.carrier.dto.flight.TestSuiteDto;

import java.net.URI;
import java.util.List;

public class CarrierDto {
    private String id;
    private URI uri;
    private List<TestGroupDto> testGroups;
    private List<TestSuiteDto> testSuites;

    public String getId() {
        return id;
    }

    public CarrierDto setId(String id) {
        this.id = id;
        return this;
    }

    public URI getUri() {
        return uri;
    }

    public CarrierDto setUri(URI uri) {
        this.uri = uri;
        return this;
    }

    public List<TestGroupDto> getTestGroups() {
        return testGroups;
    }

    public CarrierDto setTestGroups(List<TestGroupDto> testGroups) {
        this.testGroups = testGroups;
        return this;
    }

    // name the same list "apps"/"suites" for the atc-frontend Carrier model
    // (frontend tree mapper reads .apps/.suites; backend field is testGroups/testSuites)
    public List<TestGroupDto> getApps() {
        return testGroups;
    }

    public List<TestSuiteDto> getSuites() {
        return testSuites;
    }

    public List<TestSuiteDto> getTestSuites() {
        return testSuites;
    }

    public CarrierDto setTestSuites(List<TestSuiteDto> testSuites) {
        this.testSuites = testSuites;
        return this;
    }
}
