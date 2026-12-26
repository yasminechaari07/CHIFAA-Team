package tn.chifaa.api.service.serviceImpl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.Organisation;
import tn.chifaa.api.repository.OrganisationRepository;
import tn.chifaa.api.service.DirectoryService;
import tn.chifaa.api.service.dto.ServiceDTO;

@Service
@Transactional(readOnly = true)
public class DirectoryServiceImpl implements DirectoryService {

    private final OrganisationRepository organisationRepository;

    public DirectoryServiceImpl(OrganisationRepository organisationRepository) {
        this.organisationRepository = organisationRepository;
    }

    @Override
    public List<ServiceDTO> findServices(String governorate, String serviceType) {
        return organisationRepository.search(governorate, serviceType).stream()
                .map(DirectoryServiceImpl::toDto).toList();
    }

    @Override
    public ServiceDTO findService(String orgId) {
        return organisationRepository.findById(orgId).map(DirectoryServiceImpl::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service introuvable"));
    }

    private static ServiceDTO toDto(Organisation organisation) {
        return new ServiceDTO(organisation.getOrgId(), organisation.getOrgName(), organisation.getServiceType(),
                organisation.getGovernorate(), organisation.getAddress(), organisation.getContactPhone(),
                organisation.getLanguages().stream().sorted().toList(), organisation.getCost(),
                organisation.getVerifiedDate());
    }
}
