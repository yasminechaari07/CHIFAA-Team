package tn.chifaa.api.service.serviceImpl;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.Organisation;
import tn.chifaa.api.repository.OrganisationRepository;
import tn.chifaa.api.service.StaffDirectoryService;
import tn.chifaa.api.service.dto.ServiceEditDTO;
import tn.chifaa.api.service.dto.StaffServiceDTO;

@Service
@Transactional
public class StaffDirectoryServiceImpl implements StaffDirectoryService {

    private static final int MONTHS_BEFORE_ALERT = 12;
    private static final ZoneId TUNIS = ZoneId.of("Africa/Tunis");

    private final OrganisationRepository organisationRepository;

    public StaffDirectoryServiceImpl(OrganisationRepository organisationRepository) {
        this.organisationRepository = organisationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffServiceDTO> findServices() {
        return organisationRepository.search(null, null).stream().map(StaffDirectoryServiceImpl::toDto)
                .sorted(Comparator.comparing((StaffServiceDTO service) -> !service.verificationOverdue()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StaffServiceDTO findService(String orgId) {
        return toDto(getService(orgId));
    }

    @Override
    public StaffServiceDTO create(ServiceEditDTO service) {
        if (service.verificationMethod() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indiquez comment le service a été vérifié");
        }
        String max = organisationRepository.findMaxRealOrgId();
        int number = max == null ? 1 : Integer.parseInt(max.substring(4)) + 1;
        Organisation organisation = new Organisation();
        organisation.setOrgId(String.format("ORG-%03d", number));
        copy(service, organisation);
        organisation.setVerifiedDate(today().toString());
        organisation.setVerificationMethod(service.verificationMethod());
        return toDto(organisationRepository.save(organisation));
    }

    @Override
    public StaffServiceDTO update(String orgId, ServiceEditDTO service) {
        Organisation organisation = getService(orgId);
        copy(service, organisation);
        return toDto(organisation);
    }

    @Override
    public StaffServiceDTO verify(String orgId, String verificationMethod) {
        Organisation organisation = getService(orgId);
        organisation.setVerifiedDate(today().toString());
        organisation.setVerificationMethod(verificationMethod);
        return toDto(organisation);
    }

    private static void copy(ServiceEditDTO service, Organisation organisation) {
        organisation.setOrgName(service.name().trim());
        organisation.setServiceType(service.serviceType());
        organisation.setGovernorate(service.governorate());
        organisation.setAddress(service.address());
        organisation.setContactPhone(service.phone());
        organisation.setCost(service.cost());
        organisation.setLanguages(new HashSet<>(service.languages()));
    }

    private Organisation getService(String orgId) {
        return organisationRepository.findById(orgId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service introuvable"));
    }

    private static LocalDate today() {
        return LocalDate.now(TUNIS);
    }

    private static StaffServiceDTO toDto(Organisation organisation) {
        boolean overdue = LocalDate.parse(organisation.getVerifiedDate())
                .isBefore(today().minusMonths(MONTHS_BEFORE_ALERT));
        return new StaffServiceDTO(organisation.getOrgId(), organisation.getOrgName(),
                organisation.getServiceType(), organisation.getGovernorate(), organisation.getAddress(),
                organisation.getContactPhone(), organisation.getLanguages().stream().sorted().toList(),
                organisation.getCost(), organisation.getVerifiedDate(), organisation.getVerificationMethod(),
                overdue);
    }
}
