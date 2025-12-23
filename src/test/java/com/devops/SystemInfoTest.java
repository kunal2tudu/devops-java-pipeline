package com.devops;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SystemInfoTest {

    @Test
    public void testApplication() {
        assertTrue(SystemInfo.isWorking());
    }
}
