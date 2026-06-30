import java.util.*;

public class Main {
    private static final int DEFAULT_CAPACITY = 3;
    private static final List<String> DEMO = Arrays.asList(
            "put:atlas=7", "put:birch=3", "put:cedar=5", "get:atlas",
            "put:delta=9", "get:birch", "put:ember=4", "put:cedar=6", "get:delta");

    public static void main(String[] args) {
        try {
            boolean hasCapacity = args.length > 0 && isInteger(args[0]);
            int capacity = hasCapacity ? Integer.parseInt(args[0]) : DEFAULT_CAPACITY;
            List<String> operations = new ArrayList<>(Arrays.asList(args).subList(hasCapacity ? 1 : 0, args.length));
            if (capacity < 1) {
                throw new IllegalArgumentException("Capacity must be at least 1.");
            }
            if (operations.isEmpty()) {
                operations.addAll(DEMO);
            }

            LruCache cache = new LruCache(capacity);
            System.out.printf("LRU cache capacity: %d%n", capacity);
            System.out.println("Operations: " + String.join(" ", operations));
            System.out.println();

            int step = 1;
            for (String operation : operations) {
                Trace trace = apply(cache, operation);
                System.out.printf("%2d. %-18s %s%n", step++, operation, trace.message);
                if (trace.evicted != null) {
                    System.out.println("    evicted: " + trace.evicted);
                }
                System.out.println("    LRU -> MRU: " + cache.snapshot());
            }
        } catch (IllegalArgumentException error) {
            System.err.println(error.getMessage());
            usage();
            System.exit(1);
        }
    }

    private static Trace apply(LruCache cache, String operation) {
        if (operation.startsWith("put:")) {
            String spec = operation.substring(4);
            int equals = spec.indexOf('=');
            if (equals <= 0 || equals == spec.length() - 1) {
                throw new IllegalArgumentException("Bad put operation: " + operation);
            }
            return cache.put(spec.substring(0, equals), spec.substring(equals + 1));
        }
        if (operation.startsWith("get:")) {
            String key = operation.substring(4);
            if (key.isEmpty()) {
                throw new IllegalArgumentException("Bad get operation: " + operation);
            }
            return cache.get(key);
        }
        throw new IllegalArgumentException("Unknown operation: " + operation);
    }

    private static boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    private static void usage() {
        System.err.println("Usage: java -cp src Main [capacity] [put:key=value|get:key]...");
        System.err.println("Example: java -cp src Main 2 put:a=1 put:b=2 get:a put:c=3");
    }

    private static final class LruCache {
        private final int capacity;
        private final LinkedHashMap<String, String> entries = new LinkedHashMap<>(16, 0.75f, true);

        LruCache(int capacity) {
            this.capacity = capacity;
        }

        Trace put(String key, String value) {
            boolean updated = entries.containsKey(key);
            entries.put(key, value);
            String evicted = null;
            if (entries.size() > capacity) {
                Iterator<Map.Entry<String, String>> it = entries.entrySet().iterator();
                Map.Entry<String, String> eldest = it.next();
                evicted = eldest.getKey() + "=" + eldest.getValue();
                it.remove();
            }
            String message = updated ? "updated existing entry, promoted to MRU" : "stored new entry as MRU";
            return new Trace(message, evicted);
        }

        Trace get(String key) {
            String value = entries.get(key);
            if (value == null) {
                return new Trace("miss, cache unchanged", null);
            }
            return new Trace("hit " + key + "=" + value + ", promoted to MRU", null);
        }

        String snapshot() {
            if (entries.isEmpty()) {
                return "(empty)";
            }
            StringBuilder out = new StringBuilder("[");
            for (Map.Entry<String, String> entry : entries.entrySet()) {
                if (out.length() > 1) {
                    out.append(", ");
                }
                out.append(entry.getKey()).append("=").append(entry.getValue());
            }
            return out.append("]").toString();
        }
    }

    private static final class Trace {
        final String message;
        final String evicted;

        Trace(String message, String evicted) {
            this.message = message;
            this.evicted = evicted;
        }
    }
}
