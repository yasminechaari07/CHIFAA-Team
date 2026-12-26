package tn.chifaa.api.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

/** Table organisations : annuaire des structures d'aide. */
@Entity
@Table(name = "organisations")
public class Organisation {

    /** Format 'ORG-001', attribué par l'application. */
    @Id
    @Column(name = "org_id")
    private String orgId;

    @Column(name = "org_name", nullable = false)
    private String orgName;

    /** 'oncologie', 'psychologique', 'juridique', 'fertilité', 'financier', 'pairs', ... */
    @Column(name = "service_type", nullable = false)
    private String serviceType;

    @Column(name = "governorate", nullable = false)
    private String governorate;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Column(name = "address")
    private String address;

    /** 'Free', 'Covered by CNAM', 'Paid', 'Unknown' */
    @Column(name = "cost")
    private String cost;

    @Column(name = "verified_date", nullable = false)
    private String verifiedDate;

    /** 'Phone call', 'Site visit', 'Partner confirmation' */
    @Column(name = "verification_method")
    private String verificationMethod;

    /** Table organisation_languages : 'Darija', 'French', 'MSA'. */
    @ElementCollection
    @CollectionTable(name = "organisation_languages", joinColumns = @JoinColumn(name = "org_id"))
    @Column(name = "language", nullable = false)
    private Set<String> languages = new HashSet<>();

    public String getOrgId() { return orgId; }
    public void setOrgId(String orgId) { this.orgId = orgId; }

    public String getOrgName() { return orgName; }
    public void setOrgName(String orgName) { this.orgName = orgName; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public String getGovernorate() { return governorate; }
    public void setGovernorate(String governorate) { this.governorate = governorate; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCost() { return cost; }
    public void setCost(String cost) { this.cost = cost; }

    public String getVerifiedDate() { return verifiedDate; }
    public void setVerifiedDate(String verifiedDate) { this.verifiedDate = verifiedDate; }

    public String getVerificationMethod() { return verificationMethod; }
    public void setVerificationMethod(String verificationMethod) { this.verificationMethod = verificationMethod; }

    public Set<String> getLanguages() { return languages; }
    public void setLanguages(Set<String> languages) { this.languages = languages; }
}
