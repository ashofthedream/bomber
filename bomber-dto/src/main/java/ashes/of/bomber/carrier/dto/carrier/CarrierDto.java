package ashes.of.bomber.carrier.dto.carrier;

import ashes.of.bomber.carrier.dto.flight.TestGroupDto;

import java.net.URI;
import java.util.List;

public class CarrierDto {
    private String id;
    private URI uri;
    private List<TestGroupDto> groups;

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

    public List<TestGroupDto> getGroups() {
        return groups;
    }

    public CarrierDto setGroups(List<TestGroupDto> groups) {
        this.groups = groups;
        return this;
    }
}
