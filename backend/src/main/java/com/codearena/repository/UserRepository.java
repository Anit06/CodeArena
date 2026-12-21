package com.codearena.repository;
import com.codearena.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameIgnoreCase(String username);
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);

    @Query(value = "select u.id as userId, u.username as username, count(s.id) as submissionCount, " +
            "count(case when s.status = 'ACCEPTED' then s.id end) as acceptedSubmissionCount " +
            "from users u join submissions s on s.user_id = u.id group by u.id, u.username " +
            "order by submissionCount desc, u.username asc, u.id asc", nativeQuery = true)
    List<MostActiveUserView> findMostActiveUsers(Pageable pageable);

    interface MostActiveUserView {
        Long getUserId();
        String getUsername();
        Long getSubmissionCount();
        Long getAcceptedSubmissionCount();
    }
}
