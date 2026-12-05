package org.example.service.port;

/** Password hashing. The algorithm is a detail that lives in an adapter. */
public interface PasswordHasher {

    /** Returns a hash that is different from the raw password; hashing the same password twice may differ. */
    String hash(String rawPassword);

    /** True when the raw password belongs to the stored hash. Never throws for null arguments. */
    boolean matches(String rawPassword, String passwordHash);
}
