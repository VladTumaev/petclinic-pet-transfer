package org.springframework.samples.petclinic.transfer;

import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Веб-контроллер формы передачи питомца другому владельцу и просмотра истории передач.
 */
@Controller
public class PetTransferController {

	private final OwnerRepository ownerRepository;

	private final PetTransferService transferService;

	public PetTransferController(OwnerRepository ownerRepository, PetTransferService transferService) {
		this.ownerRepository = ownerRepository;
		this.transferService = transferService;
	}

	@GetMapping("/owners/{ownerId}/pets/{petId}/transfer")
	public String showTransferForm(@PathVariable("ownerId") int ownerId, @PathVariable("petId") int petId, Model model,
			RedirectAttributes redirectAttributes) {
		Owner owner = this.ownerRepository.findById(ownerId).orElse(null);
		if (owner == null) {
			redirectAttributes.addFlashAttribute("transferError", "Владелец с id=" + ownerId + " не найден.");
			return "redirect:/owners/find";
		}
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			redirectAttributes.addFlashAttribute("transferError",
					"Питомец с id=" + petId + " не найден в карточке данного владельца.");
			return "redirect:/owners/" + ownerId;
		}

		model.addAttribute("owner", owner);
		model.addAttribute("pet", pet);
		model.addAttribute("targetOwners", this.transferService.getAvailableTargetOwners(ownerId));
		model.addAttribute("transferHistory", this.transferService.getHistoryForPet(petId));
		return "transfer/petTransferForm";
	}

	@PostMapping("/owners/{ownerId}/pets/{petId}/transfer")
	public String processTransfer(@PathVariable("ownerId") int ownerId, @PathVariable("petId") int petId,
			@RequestParam(name = "targetOwnerId", required = false) Integer targetOwnerId,
			@RequestParam(name = "reason", defaultValue = "") String reason, RedirectAttributes redirectAttributes) {
		try {
			PetTransfer saved = this.transferService.transferPet(ownerId, petId, targetOwnerId, reason);
			redirectAttributes.addFlashAttribute("transferMessage",
					"Питомец успешно передан от владельца " + saved.getFromOwnerName() + " к владельцу "
							+ saved.getToOwnerName() + ". История посещений сохранена.");
			return "redirect:/owners/" + saved.getToOwnerId();
		}
		catch (IllegalArgumentException | IllegalStateException ex) {
			redirectAttributes.addFlashAttribute("transferError", ex.getMessage());
			redirectAttributes.addFlashAttribute("submittedTargetOwnerId", targetOwnerId);
			redirectAttributes.addFlashAttribute("submittedReason", reason);
			return "redirect:/owners/" + ownerId + "/pets/" + petId + "/transfer";
		}
	}

}
