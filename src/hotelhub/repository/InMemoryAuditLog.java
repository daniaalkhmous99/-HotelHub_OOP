package hotelhub.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InMemoryAuditLog implements AuditLog {

    private final List<String> entries = new ArrayList<>();

    @Override
    public void record(String message) {
        entries.add(message);
        System.out.println("[AUDIT] " + message);
    }

    @Override
    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}