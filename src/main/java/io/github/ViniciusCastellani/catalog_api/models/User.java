package io.github.ViniciusCastellani.catalog_api.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "users")
@Data
@NoArgsConstructor
public class User {
	@Id
	private String id;

	private String name;
	private String email;
	private String passwordHash;

	@CreatedDate
	private LocalDateTime createdAt;

	@LastModifiedDate
	private LocalDateTime updatedAt;

	private String profilePictureUrl;
	private String authProvider;
	private boolean isEmailVerified = false;
	private boolean active = true;
	private String passwordResetToken;
	private LocalDateTime passwordResetExpiresAt;

	public boolean changePassword(String newPasswordHash) {
		if  (newPasswordHash != null && !newPasswordHash.isEmpty()) {
			this.passwordHash = newPasswordHash;
			this.passwordResetToken = null;
			this.passwordResetExpiresAt = null;
			return true;
		}
		return false;
	}

	public void verifyEmail() {
		this.isEmailVerified = true;
	}

	public boolean deleteAccount()
	{
		this.active = false;
		return true;
	}

}