package tn.chifaa.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/** Table identities : données identifiantes chiffrées, séparées de users. */
@Entity
@Table(name = "identities")
public class Identity {

    @Id
    @Column(name = "identity_record_id")
    private String identityRecordId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_pid", nullable = false, unique = true)
    private User user;

    /** Numéro de téléphone chiffré. */
    @Column(name = "phone_number_enc", nullable = false)
    private byte[] phoneNumberEnc;

    /** Empreinte SHA-256 du numéro (64 caractères hexadécimaux), pour la recherche. */
    @Column(name = "phone_hash", nullable = false, unique = true, length = 64)
    private String phoneHash;

    @Column(name = "display_name_enc")
    private byte[] displayNameEnc;

    @Column(name = "created_at", nullable = false)
    private String createdAt;

    public String getIdentityRecordId() { return identityRecordId; }
    public void setIdentityRecordId(String identityRecordId) { this.identityRecordId = identityRecordId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public byte[] getPhoneNumberEnc() { return phoneNumberEnc; }
    public void setPhoneNumberEnc(byte[] phoneNumberEnc) { this.phoneNumberEnc = phoneNumberEnc; }

    public String getPhoneHash() { return phoneHash; }
    public void setPhoneHash(String phoneHash) { this.phoneHash = phoneHash; }

    public byte[] getDisplayNameEnc() { return displayNameEnc; }
    public void setDisplayNameEnc(byte[] displayNameEnc) { this.displayNameEnc = displayNameEnc; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
