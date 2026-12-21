package com.codearena.repository;
import com.codearena.entity.ContestParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ContestParticipantRepository extends JpaRepository<ContestParticipant, Long> {
    boolean existsByContest_IdAndUser_Id(Long contestId, Long userId);
    Optional<ContestParticipant> findByContest_IdAndUser_Id(Long contestId, Long userId);
    List<ContestParticipant> findAllByUser_Id(Long userId);
    List<ContestParticipant> findAllByContest_Id(Long contestId);
    long countByContest_Id(Long contestId);
    long countByUser_Id(Long userId);
    void deleteAllByContest_Id(Long contestId);

    @Query("select participant.contest.id from ContestParticipant participant where participant.user.id = :userId")
    List<Long> findContestIdsByUserId(@Param("userId") Long userId);

    @Query("select participant.user.id as userId, participant.user.username as username " +
            "from ContestParticipant participant where participant.contest.id = :contestId")
    List<ContestLeaderboardUserView> findLeaderboardUsersByContestId(@Param("contestId") Long contestId);

    interface ContestLeaderboardUserView {
        Long getUserId();
        String getUsername();
    }
}
