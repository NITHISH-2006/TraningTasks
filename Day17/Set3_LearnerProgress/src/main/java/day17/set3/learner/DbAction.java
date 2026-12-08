package day17.set3.learner;

import java.sql.SQLException;

@FunctionalInterface
public interface DbAction<T> {
    T run() throws SQLException;
}
