package org.springframework.samples.petclinic.transfer;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data JPA репозиторий истории передач и перепривязки владельца питомца.
 */
public interface PetTransferRepository extends JpaRepository<PetTransfer, Integer> {

	List<PetTransfer> findByPetIdOrderByTransferredAtDescIdDesc(Integer petId);

	List<PetTransfer> findAllByOrderByTransferredAtDescIdDesc();

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query(value = "UPDATE pets SET owner_id = :toOwnerId WHERE id = :petId AND owner_id = :fromOwnerId",
			nativeQuery = true)
	int reassignPetOwner(@Param("petId") Integer petId, @Param("fromOwnerId") Integer fromOwnerId,
			@Param("toOwnerId") Integer toOwnerId);

}
