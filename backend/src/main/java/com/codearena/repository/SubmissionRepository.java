package com.codearena.repository;
import com.codearena.entity.Submission;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    Optional<Submission> findByIdAndUser_Id(Long id, Long userId);
    boolean existsByContest_Id(Long contestId);
    long countByUser_IdAndStatus(Long userId, String status);
    long countByUser_Id(Long userId);
    long countByStatus(String status);
    @Query("select s.id as id, p.id as problemId, p.title as problemTitle, s.language as language, " +
            "s.status as status, s.executionTimeMs as executionTimeMs, s.score as score, s.submittedAt as submittedAt " +
            "from Submission s join s.problem p where s.user.id = :userId and s.status = 'ACCEPTED' " +
            "order by s.submittedAt desc, s.id desc")
    List<SubmissionSummaryView> findRecentAcceptedHistoryByUserId(@Param("userId") Long userId, Pageable pageable);
    @Query("select s.id as id, p.id as problemId, p.title as problemTitle, s.language as language, " +
            "s.status as status, s.executionTimeMs as executionTimeMs, s.score as score, s.submittedAt as submittedAt " +
            "from Submission s join s.problem p where s.user.id = :userId " +
            "order by s.submittedAt desc, s.id desc")
    List<SubmissionSummaryView> findRecentHistoryByUserId(@Param("userId") Long userId, Pageable pageable);
    @Query("select s.status as status, count(s.id) as submissionCount from Submission s group by s.status")
    List<StatusCountView> findStatusCounts();
    @Query(value = "select cast(date(submitted_at) as char) as activityDate, count(*) as submissionCount " +
            "from submissions where submitted_at >= :startInclusive and submitted_at < :endExclusive " +
            "group by cast(date(submitted_at) as char) order by cast(date(submitted_at) as char)", nativeQuery = true)
    List<DailyActivityView> findDailyActivity(@Param("startInclusive") java.time.Instant startInclusive,
                                               @Param("endExclusive") java.time.Instant endExclusive);
    @Query("select s.user.id as userId, s.user.username as username, s.problem.id as problemId " +
            "from Submission s where s.status = 'ACCEPTED'")
    List<LeaderboardSubmissionView> findAcceptedSubmissionFacts();
    @Query("select s.user.id as userId, s.user.username as username, s.problem.id as problemId " +
            "from Submission s where s.status = 'ACCEPTED' and s.contest.id = :contestId " +
            "and s.user.id in :userIds and s.problem.id in :problemIds")
    List<LeaderboardSubmissionView> findAcceptedSubmissionFactsForUsersAndProblems(
            @Param("contestId") Long contestId, @Param("userIds") List<Long> userIds,
            @Param("problemIds") List<Long> problemIds);
    @Query("select s.id as id, p.id as problemId, p.title as problemTitle, s.language as language, " +
            "s.status as status, s.executionTimeMs as executionTimeMs, s.score as score, s.submittedAt as submittedAt " +
            "from Submission s join s.problem p where s.user.id = :userId")
    List<SubmissionSummaryView> findHistoryByUserId(@Param("userId") Long userId);

    @Query("select s.id as id, p.id as problemId, p.title as problemTitle, s.language as language, " +
            "s.status as status, s.executionTimeMs as executionTimeMs, s.score as score, s.submittedAt as submittedAt " +
            "from Submission s join s.problem p where s.user.id = :userId and p.id = :problemId")
    List<SubmissionSummaryView> findHistoryByUserIdAndProblemId(@Param("userId") Long userId,
                                                               @Param("problemId") Long problemId);

    interface SubmissionSummaryView {
        Long getId();
        Long getProblemId();
        String getProblemTitle();
        String getLanguage();
        String getStatus();
        Long getExecutionTimeMs();
        Integer getScore();
        java.time.Instant getSubmittedAt();
    }

    interface LeaderboardSubmissionView {
        Long getUserId();
        String getUsername();
        Long getProblemId();
    }

    interface StatusCountView {
        String getStatus();
        Long getSubmissionCount();
    }

    interface DailyActivityView {
        String getActivityDate();
        Long getSubmissionCount();
    }
}
