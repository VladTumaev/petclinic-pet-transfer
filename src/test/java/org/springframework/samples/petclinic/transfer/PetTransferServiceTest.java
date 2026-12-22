package org.springframework.samples.petclinic.transfer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.owner.Visit;

/**
 * Модульные тесты сервиса смены владельца питомца (Вариант 18, TC-01..TC-10).
 */
@ExtendWith(MockitoExtension.class)
class PetTransferServiceTest {

	@Mock
	private OwnerRepository ownerRepository;

	@Mock
	private PetTransferRepository transferRepository;

	@InjectMocks
	private PetTransferService transferService;

	private Owner sourceOwner;

	private Owner targetOwner;

	private Pet pet;

	@BeforeEach
	void setUp() {
		this.sourceOwner = createOwner(6, "Jean", "Coleman");
		this.targetOwner = createOwner(1, "George", "Franklin");

		this.pet = new Pet();
		this.pet.setId(7);
		this.pet.setName("Samantha");
		this.pet.setBirthDate(LocalDate.of(2020, 9, 4));

		Visit visit = new Visit();
		visit.setId(1);
		visit.setDate(LocalDate.of(2026, 5, 10));
		visit.setDescription("Ежегодная вакцинация");
		this.pet.addVisit(visit);

		this.sourceOwner.getPets().add(this.pet);
	}

	private Owner createOwner(int id, String firstName, String lastName) {
		Owner owner = new Owner();
		owner.setId(id);
		owner.setFirstName(firstName);
		owner.setLastName(lastName);
		owner.setAddress("105 N. Lake St.");
		owner.setCity("Monona");
		owner.setTelephone("6085552654");
		return owner;
	}

	@Test
	void tc01_transferPet_validData_reassignsOwnerAndSavesHistory() {
		when(this.ownerRepository.findById(6)).thenReturn(Optional.of(this.sourceOwner));
		when(this.ownerRepository.findById(1)).thenReturn(Optional.of(this.targetOwner));
		when(this.transferRepository.reassignPetOwner(7, 6, 1)).thenReturn(1);
		when(this.transferRepository.save(any(PetTransfer.class))).thenAnswer(inv -> inv.getArgument(0));

		PetTransfer result = this.transferService.transferPet(6, 7, 1, "  Передача родственнику  ");

		assertEquals(7, result.getPetId());
		assertEquals(6, result.getFromOwnerId());
		assertEquals("Jean Coleman", result.getFromOwnerName());
		assertEquals(1, result.getToOwnerId());
		assertEquals("George Franklin", result.getToOwnerName());
		assertEquals("Передача родственнику", result.getReason());
		assertNotNull(result.getTransferredAt());
		verify(this.transferRepository).reassignPetOwner(7, 6, 1);
		verify(this.transferRepository).save(any(PetTransfer.class));
	}

	@Test
	void tc02_transferPet_sameOwner_throwsExceptionAndDoesNotModify() {
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> this.transferService.transferPet(6, 7, 6, "Ошибочный перенос"));
		assertEquals("Новый владелец должен отличаться от текущего владельца питомца.", ex.getMessage());
		verify(this.transferRepository, never()).reassignPetOwner(any(), any(), any());
		verify(this.transferRepository, never()).save(any());
	}

	@Test
	void tc03_transferPet_blankOrNullReason_throwsException() {
		assertThrows(IllegalArgumentException.class, () -> this.transferService.transferPet(6, 7, 1, ""));
		assertThrows(IllegalArgumentException.class, () -> this.transferService.transferPet(6, 7, 1, "   "));
		assertThrows(IllegalArgumentException.class, () -> this.transferService.transferPet(6, 7, 1, null));
		verify(this.transferRepository, never()).reassignPetOwner(any(), any(), any());
	}

	@Test
	void tc04_transferPet_reasonExceedsMaxLength_throwsException() {
		String tooLong = "а".repeat(PetTransferService.MAX_REASON_LENGTH + 1);
		assertThrows(IllegalArgumentException.class, () -> this.transferService.transferPet(6, 7, 1, tooLong));
		verify(this.transferRepository, never()).reassignPetOwner(any(), any(), any());
	}

	@Test
	void tc05_transferPet_missingSourceOwner_throwsException() {
		when(this.ownerRepository.findById(99)).thenReturn(Optional.empty());
		assertThrows(IllegalArgumentException.class, () -> this.transferService.transferPet(99, 7, 1, "Переезд"));
		verify(this.transferRepository, never()).reassignPetOwner(any(), any(), any());
	}

	@Test
	void tc06_transferPet_missingTargetOwner_throwsException() {
		when(this.ownerRepository.findById(6)).thenReturn(Optional.of(this.sourceOwner));
		when(this.ownerRepository.findById(99)).thenReturn(Optional.empty());
		assertThrows(IllegalArgumentException.class, () -> this.transferService.transferPet(6, 7, 99, "Переезд"));
		verify(this.transferRepository, never()).reassignPetOwner(any(), any(), any());
	}

	@Test
	void tc07_transferPet_petDoesNotBelongToSourceOwner_throwsException() {
		when(this.ownerRepository.findById(6)).thenReturn(Optional.of(this.sourceOwner));
		assertThrows(IllegalArgumentException.class, () -> this.transferService.transferPet(6, 999, 1, "Переезд"));
		verify(this.transferRepository, never()).reassignPetOwner(any(), any(), any());
	}

	@Test
	void tc08_transferPet_preservesExistingVisitsOnPet() {
		when(this.ownerRepository.findById(6)).thenReturn(Optional.of(this.sourceOwner));
		when(this.ownerRepository.findById(1)).thenReturn(Optional.of(this.targetOwner));
		when(this.transferRepository.reassignPetOwner(7, 6, 1)).thenReturn(1);
		when(this.transferRepository.save(any(PetTransfer.class))).thenAnswer(inv -> inv.getArgument(0));

		this.transferService.transferPet(6, 7, 1, "Передача новому хозяину");

		assertEquals(1, this.pet.getVisits().size());
		assertEquals("Ежегодная вакцинация", this.pet.getVisits().iterator().next().getDescription());
	}

	@Test
	void tc09_getAvailableTargetOwners_excludesCurrentOwnerAndSorts() {
		Owner betty = createOwner(2, "Betty", "Davis");
		Owner eduardo = createOwner(3, "Eduardo", "Rodriquez");
		when(this.ownerRepository.findAll()).thenReturn(List.of(eduardo, this.sourceOwner, this.targetOwner, betty));

		List<Owner> candidates = this.transferService.getAvailableTargetOwners(6);

		assertEquals(3, candidates.size());
		assertEquals(List.of(2, 1, 3), candidates.stream().map(Owner::getId).toList());
	}

	@Test
	void tc10_getHistoryForPet_returnsOrderedHistoryAndValidatesId() {
		PetTransfer recent = new PetTransfer();
		recent.setId(2);
		recent.setPetId(7);
		recent.setTransferredAt(LocalDateTime.of(2026, 12, 18, 12, 0));
		recent.setReason("Вторая передача");

		PetTransfer earlier = new PetTransfer();
		earlier.setId(1);
		earlier.setPetId(7);
		earlier.setTransferredAt(LocalDateTime.of(2026, 12, 15, 10, 0));
		earlier.setReason("Первая передача");

		when(this.transferRepository.findByPetIdOrderByTransferredAtDescIdDesc(7)).thenReturn(List.of(recent, earlier));

		List<PetTransfer> history = this.transferService.getHistoryForPet(7);
		assertEquals(2, history.size());
		assertEquals(2, history.get(0).getId());
		assertThrows(IllegalArgumentException.class, () -> this.transferService.getHistoryForPet(0));
	}

}
