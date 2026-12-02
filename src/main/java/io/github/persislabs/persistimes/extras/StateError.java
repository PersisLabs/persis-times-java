package io.github.persislabs.persistimes.extras;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 04.11
 */
/** Galat setara {@code StateError} Dart (extras/internal.ts); nama class dipertahankan. */
public class StateError extends IllegalStateException {
    private static final long serialVersionUID = 1L;

    public StateError(String message) {
        super(message);
    }
}
