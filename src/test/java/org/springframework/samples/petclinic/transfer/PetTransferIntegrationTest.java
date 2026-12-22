package org.springframework.samples.petclinic.transfer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.transaction.annotation.Transactional;

/**
 * Интеграционный тест переноса питомца с проверкой БД H2 и сохранности посещений (TC-11).
 */
@SpringBootTest
@Transactional
class PetTransferIntegrationTest {

	@Autowired
	private PetTransferService transferService;

	@Autowired
	private OwnerRepository ownerRepository;

	@Test
	void tc11_endToEndTransfer_movesPetPreservesVisitsAndRecordsHistory() {
		Owner jeanBefore = this.ownerRepository.findById(6).orElseThrow();
		Pet samanthaBefore = jeanBefore.getPet(7);
		assertNotNull(samanthaBefore);
		int visitsBefore = samanthaBefore.getVisits().size();

		PetTransfer saved = this.transferService.transferPet(6, 7, 1, "Передача родственнику в связи с переездом");

		assertNotNull(saved.getId());
		assertEquals(6, saved.getFromOwnerId());
		assertEquals(1, saved.getToOwnerId());
		assertEquals("Передача родственнику в связи с переездом", saved.getReason());

		Owner jeanAfter = this.ownerRepository.findById(6).orElseThrow();
		Owner georgeAfter = this.ownerRepository.findById(1).orElseThrow();

		assertNull(jeanAfter.getPet(7));
		Pet samanthaAfter = georgeAfter.getPet(7);
		assertNotNull(samanthaAfter);
		assertEquals("Samantha", samanthaAfter.getName());
		assertEquals(visitsBefore, samanthaAfter.getVisits().size());

		List<PetTransfer> history = this.transferService.getHistoryForPet(7);
		assertEquals(1, history.size());
		assertEquals("Jean Coleman", history.get(0).getFromOwnerName());
		assertEquals("George Franklin", history.get(0).getToOwnerName());

		assertThrows(IllegalArgumentException.class,
				() -> this.transferService.transferPet(1, 7, 1, "Повторная передача тому же владельцу"));
	}

}
