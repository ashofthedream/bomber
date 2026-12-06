package ashes.of.bomber.cli;

import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class BomberCliTest {

    @Test
    public void testAll() {
        String fixture = new File(BomberCliTest.class.getResource("/test-accounts-config.yml").getPath()).getAbsolutePath();
        String[] args = { "--file", fixture, "-t", "1", "-i", "100", "-s", "10" };
        BomberCli.main(args);
    }
}