package flightbooking.user.domain;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByFirstNameAndLastName(String firstName, String lastName);

    @Query("SELECT DISTINCT u.firstName FROM User u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT(:query, '%'))")
    List<String> findFirstNamesStartingWith(@Param("query") String query);

    @Query("SELECT DISTINCT u.lastName FROM User u WHERE LOWER(u.lastName) LIKE LOWER(CONCAT(:query, '%'))")
    List<String> findLastNamesStartingWith(@Param("query") String query);


    @EntityGraph(attributePaths = {"reservations"})
    Optional<User> findByEmail(String email);

    @Override
    @NotNull
    @EntityGraph(attributePaths = {"reservations"})
    Optional<User> findById(@NotNull Long id);

    @NotNull
    @EntityGraph(attributePaths = {"reservations"})
    List<User> findAll();
}
