package kz.iitu.springlab.tx;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MigrationTest extends AbstractDbTest {

    @Test
    void migrationsAreApplied() {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "select \"installed_rank\", \"version\", \"description\", \"success\" "
                        + "from \"flyway_schema_history\" order by \"installed_rank\"");
        rows.forEach(r -> System.out.println(">>> " + r));
        assertTrue(rows.size() >= 3);
        assertTrue(rows.stream().allMatch(r -> Boolean.TRUE.equals(r.get("SUCCESS"))));
    }
}
