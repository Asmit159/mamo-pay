package gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OrderIdGeneratorTest {

    @Test
    void generatesUniquePrefixedIdsOfExpectedLength() {
        OrderIdGenerator generator = new OrderIdGenerator(new GatewayProperties("ord_", 12));
        Set<String> generated = new HashSet<>();

        for (int i = 0; i < 1000; i++) {
            String id = generator.generate();
            assertTrue(id.startsWith("ord_"));
            assertEquals(28, id.length());
            generated.add(id);
        }

        assertEquals(1000, generated.size());
    }
}