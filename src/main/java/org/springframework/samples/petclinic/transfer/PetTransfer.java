package org.springframework.samples.petclinic.transfer;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-сущность записи истории смены владельца питомца (Вариант 18).
 */
@Entity
@Table(name = "pet_transfers")
public class PetTransfer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "pet_id", nullable = false)
	private Integer petId;

	@Column(name = "from_owner_id", nullable = false)
	private Integer fromOwnerId;

	@Column(name = "from_owner_name", nullable = false, length = 120)
	private String fromOwnerName;

	@Column(name = "to_owner_id", nullable = false)
	private Integer toOwnerId;

	@Column(name = "to_owner_name", nullable = false, length = 120)
	private String toOwnerName;

	@Column(name = "transferred_at", nullable = false)
	private LocalDateTime transferredAt;

	@Column(name = "reason", nullable = false, length = 500)
	private String reason;

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getPetId() {
		return this.petId;
	}

	public void setPetId(Integer petId) {
		this.petId = petId;
	}

	public Integer getFromOwnerId() {
		return this.fromOwnerId;
	}

	public void setFromOwnerId(Integer fromOwnerId) {
		this.fromOwnerId = fromOwnerId;
	}

	public String getFromOwnerName() {
		return this.fromOwnerName;
	}

	public void setFromOwnerName(String fromOwnerName) {
		this.fromOwnerName = fromOwnerName;
	}

	public Integer getToOwnerId() {
		return this.toOwnerId;
	}

	public void setToOwnerId(Integer toOwnerId) {
		this.toOwnerId = toOwnerId;
	}

	public String getToOwnerName() {
		return this.toOwnerName;
	}

	public void setToOwnerName(String toOwnerName) {
		this.toOwnerName = toOwnerName;
	}

	public LocalDateTime getTransferredAt() {
		return this.transferredAt;
	}

	public void setTransferredAt(LocalDateTime transferredAt) {
		this.transferredAt = transferredAt;
	}

	public String getReason() {
		return this.reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

}
