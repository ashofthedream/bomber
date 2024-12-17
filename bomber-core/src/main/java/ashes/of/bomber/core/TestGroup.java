package ashes.of.bomber.core;

import java.util.List;

public record TestGroup(String name, List<TestSuite<?>> testSuites) {
}
