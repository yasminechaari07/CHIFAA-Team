package tn.chifaa.api.service.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import tn.chifaa.api.entity.User;
import tn.chifaa.api.service.dto.RegisterRequestDTO;
import tn.chifaa.api.service.dto.UserDTO;

/** Conversion User <-> UserDTO. L'implémentation est générée par MapStruct à la compilation. */
@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDTO toDto(User user);

    List<UserDTO> toDtoList(List<User> users);

    @Mapping(target = "userPid", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    User toEntity(UserDTO dto);

    /** Partie « users » de l'inscription ; le téléphone et les consentements vont dans d'autres tables. */
    @Mapping(target = "userPid", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    @Mapping(target = "accessChannel", ignore = true)
    @Mapping(target = "lastActiveDate", ignore = true)
    User toEntity(RegisterRequestDTO dto);

    /** Copie les champs du DTO dans une entité existante (mise à jour). */
    @Mapping(target = "userPid", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    void updateEntity(UserDTO dto, @MappingTarget User user);
}
