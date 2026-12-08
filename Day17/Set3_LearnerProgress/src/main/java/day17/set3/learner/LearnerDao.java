package day17.set3.learner;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LearnerDao {

    private static final int QUERY_TIMEOUT_SECONDS = 5;

    private final ConnectionFactory factory;

    public LearnerDao(ConnectionFactory factory) {
        this.factory = factory;
    }

    public void create(Learner learner) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO learners(id, name, course, completed_lessons, total_lessons) VALUES(?, ?, ?, ?, ?)")) {
            ps.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            ps.setInt(1, learner.id());
            ps.setString(2, learner.name());
            ps.setString(3, learner.course());
            ps.setInt(4, learner.completedLessons());
            ps.setInt(5, learner.totalLessons());
            ps.executeUpdate();
        }
    }

    public Optional<Learner> findById(int id) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, name, course, completed_lessons, total_lessons FROM learners WHERE id = ?")) {
            ps.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
                return Optional.empty();
            }
        }
    }

    public int update(Learner learner) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE learners SET name = ?, course = ?, completed_lessons = ?, total_lessons = ? WHERE id = ?")) {
            ps.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            ps.setString(1, learner.name());
            ps.setString(2, learner.course());
            ps.setInt(3, learner.completedLessons());
            ps.setInt(4, learner.totalLessons());
            ps.setInt(5, learner.id());
            return ps.executeUpdate();
        }
    }

    public int delete(int id) throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM learners WHERE id = ?")) {
            ps.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    public List<Learner> list() throws SQLException {
        List<Learner> learners = new ArrayList<>();
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, name, course, completed_lessons, total_lessons FROM learners ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                learners.add(map(rs));
            }
        }
        return learners;
    }

    public List<LearnerProgress> readProgressView(int limit) throws SQLException {
        List<LearnerProgress> rows = new ArrayList<>();
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT learner_id, name, course, completed_lessons, total_lessons, percent "
                             + "FROM vw_learner_progress ORDER BY learner_id LIMIT ?")) {
            ps.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new LearnerProgress(rs.getInt("learner_id"), rs.getString("name"),
                            rs.getString("course"), rs.getInt("completed_lessons"),
                            rs.getInt("total_lessons"), rs.getDouble("percent")));
                }
            }
        }
        return rows;
    }

    public int count() throws SQLException {
        try (Connection conn = factory.open();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM learners");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public int updateIndividually(List<Learner> learners) throws SQLException {
        try (Connection conn = factory.open()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE learners SET completed_lessons = ? WHERE id = ?")) {
                ps.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                int total = 0;
                for (Learner learner : learners) {
                    ps.setInt(1, learner.completedLessons());
                    ps.setInt(2, learner.id());
                    total += ps.executeUpdate();
                }
                conn.commit();
                return total;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public int updateBatch(List<Learner> learners, int batchSize) throws SQLException {
        try (Connection conn = factory.open()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE learners SET completed_lessons = ? WHERE id = ?")) {
                ps.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                int pending = 0;
                int total = 0;
                for (Learner learner : learners) {
                    ps.setInt(1, learner.completedLessons());
                    ps.setInt(2, learner.id());
                    ps.addBatch();
                    if (++pending == batchSize) {
                        for (int rows : ps.executeBatch()) {
                            total += Math.max(rows, 0);
                        }
                        pending = 0;
                    }
                }
                if (pending > 0) {
                    for (int rows : ps.executeBatch()) {
                        total += Math.max(rows, 0);
                    }
                }
                conn.commit();
                return total;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private static Learner map(ResultSet rs) throws SQLException {
        return new Learner(rs.getInt("id"), rs.getString("name"), rs.getString("course"),
                rs.getInt("completed_lessons"), rs.getInt("total_lessons"));
    }
}
