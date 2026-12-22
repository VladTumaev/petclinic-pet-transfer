package org.springframework.samples.petclinic.transfer;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис бизнес-логики смены владельца питомца и ведения истории передач (Вариант 18).
 */
@Service
public class PetTransferService {

	public static final int MAX_REASON_LENGTH = 500;

	private final OwnerRepository ownerRepository;

	private final PetTransferRepository transferRepository;

	public PetTransferService(OwnerRepository ownerRepository, PetTransferRepository transferRepository) {
		this.ownerRepository = ownerRepository;
		this.transferRepository = transferRepository;
	}

	@Transactional(readOnly = true)
	public List<PetTransfer> getHistoryForPet(Integer petId) {
		validatePositiveId(petId, "Некорректный идентификатор питомца.");
		return this.transferRepository.findByPetIdOrderByTransferredAtDescIdDesc(petId);
	}

	@Transactional(readOnly = true)
	public List<Owner> getAvailableTargetOwners(Integer currentOwnerId) {
		validatePositiveId(currentOwnerId, "Некорректный идентификатор текущего владельца.");
		return this.ownerRepository.findAll()
			.stream()
			.filter(owner -> owner.getId() != null && !owner.getId().equals(currentOwnerId))
			.sorted(Comparator.comparing((Owner o) -> safeText(o.getLastName()), String.CASE_INSENSITIVE_ORDER)
				.thenComparing(o -> safeText(o.getFirstName()), String.CASE_INSENSITIVE_ORDER)
				.thenComparing(Owner::getId))
			.toList();
	}

	@Transactional
	public PetTransfer transferPet(Integer currentOwnerId, Integer petId, Integer targetOwnerId, String rawReason) {
		validatePositiveId(currentOwnerId, "Некорректный идентификатор текущего владельца.");
		validatePositiveId(petId, "Некорректный идентификатор питомца.");
		validatePositiveId(targetOwnerId, "Выберите нового владельца из списка.");

		if (currentOwnerId.equals(targetOwnerId)) {
			throw new IllegalArgumentException("Новый владелец должен отличаться от текущего владельца питомца.");
		}

		String reason = validateReason(rawReason);

		Owner fromOwner = this.ownerRepository.findById(currentOwnerId)
			.orElseThrow(() -> new IllegalArgumentException("Текущий владелец с id=" + currentOwnerId + " не найден."));

		Pet pet = fromOwner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException(
					"Питомец с id=" + petId + " не принадлежит владельцу id=" + currentOwnerId + ".");
		}

		Owner toOwner = this.ownerRepository.findById(targetOwnerId)
			.orElseThrow(() -> new IllegalArgumentException("Новый владелец с id=" + targetOwnerId + " не найден."));

		int updatedRows = this.transferRepository.reassignPetOwner(petId, currentOwnerId, targetOwnerId);
		if (updatedRows != 1) {
			throw new IllegalStateException(
					"Не удалось перенести питомца id=" + petId + ": запись не обновлена в базе данных.");
		}

		PetTransfer record = new PetTransfer();
		record.setPetId(petId);
		record.setFromOwnerId(fromOwner.getId());
		record.setFromOwnerName(formatOwnerName(fromOwner));
		record.setToOwnerId(toOwner.getId());
		record.setToOwnerName(formatOwnerName(toOwner));
		record.setTransferredAt(LocalDateTime.now());
		record.setReason(reason);

		return this.transferRepository.save(record);
	}

	private void validatePositiveId(Integer id, String message) {
		if (id == null || id <= 0) {
			throw new IllegalArgumentException(message);
		}
	}

	private String validateReason(String rawReason) {
		if (rawReason == null || rawReason.trim().isEmpty()) {
			throw new IllegalArgumentException("Укажите причину передачи питомца.");
		}
		String trimmed = rawReason.trim();
		if (trimmed.length() > MAX_REASON_LENGTH) {
			throw new IllegalArgumentException(
					"Причина передачи не должна превышать " + MAX_REASON_LENGTH + " символов.");
		}
		return trimmed;
	}

	private String formatOwnerName(Owner owner) {
		String first = safeText(owner.getFirstName()).trim();
		String last = safeText(owner.getLastName()).trim();
		return (first + " " + last).trim();
	}

	private String safeText(String value) {
		return value == null ? "" : value;
	}

}
