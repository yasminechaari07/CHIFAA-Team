package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.UserDTO;

public interface UserService {

    List<UserDTO> findAll();

    UserDTO findById(String userPid);

    UserDTO create(UserDTO dto);

    UserDTO update(String userPid, UserDTO dto);

    void delete(String userPid);
}
