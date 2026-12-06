package ashes.of.bomber.core;

public record Test(String testSuite, String testCase) {

    public String name() {
        return testSuite + "." + testCase;
    }
}
