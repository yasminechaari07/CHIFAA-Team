package tn.chifaa.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.chifaa.api.entity.Organisation;

public interface OrganisationRepository extends JpaRepository<Organisation, String> {

    /** Services avec leurs langues ; un filtre null est ignoré. */
    @Query("select distinct o from Organisation o left join fetch o.languages"
            + " where (:governorate is null or o.governorate = :governorate)"
            + " and (:serviceType is null or o.serviceType = :serviceType)"
            + " order by o.orgId")
    List<Organisation> search(@Param("governorate") String governorate,
                              @Param("serviceType") String serviceType);
}
