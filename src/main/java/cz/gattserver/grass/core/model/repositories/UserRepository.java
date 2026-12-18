package cz.gattserver.grass.core.model.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import cz.gattserver.grass.core.model.domain.User;

public interface UserRepository extends JpaRepository<User, Long> {

	User findByName(String name);

	User findByNameAndPassword(String name, String passwordHash);

	User findByIdAndFavouritesId(long userId, long contentNodeId);

	List<User> findByFavouritesId(long contentNodeId);
	
	@Modifying
	@Query("update USER_ACCOUNTS u set u.confirmed = ?2 where u.id = ?1")
	void updateConfirmed(long userId, boolean b);

    User findByIdAndPassword(Long id, String encoded);

    @Modifying
    @Query("update USER_ACCOUNTS u set u.password = ?2 where u.id = ?1")
    void changePassword(Long userId, String newPassword);
}
