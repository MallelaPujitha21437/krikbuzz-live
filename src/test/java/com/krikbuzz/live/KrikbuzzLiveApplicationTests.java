package com.krikbuzz.live;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.simulator.enabled=false")
class KrikbuzzLiveApplicationTests {

    @Test
    void contextLoads() {
    }

}