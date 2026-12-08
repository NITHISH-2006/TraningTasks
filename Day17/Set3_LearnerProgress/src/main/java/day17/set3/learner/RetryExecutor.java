package day17.set3.learner;

import java.sql.SQLException;

public final class RetryExecutor {

    private RetryExecutor() {
    }

    public static <T> T withRetry(DbAction<T> action, int attempts, long backoffMs) throws DataAccessException {
        SQLException last = null;
        for (int attempt = 1; attempt <= attempts; attempt++) {
            try {
                return action.run();
            } catch (SQLException ex) {
                last = ex;
                System.out.println("  attempt " + attempt + " failed: " + ex.getMessage()
                        + " (retrying)");
                if (attempt < attempts) {
                    try {
                        Thread.sleep(backoffMs);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        throw new DataAccessException("interrupted while waiting to retry", interrupted);
                    }
                }
            }
        }
        throw new DataAccessException("operation failed after " + attempts + " attempts", last);
    }
}
