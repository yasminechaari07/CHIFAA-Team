package tn.chifaa.api.service.serviceImpl;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.User;
import tn.chifaa.api.repository.UserRepository;
import tn.chifaa.api.service.UserService;
import tn.chifaa.api.service.dto.UserDTO;
import tn.chifaa.api.service.mapper.UserMapper;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> findAll() {
        return userMapper.toDtoList(userRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findById(String userPid) {
        return userMapper.toDto(getUser(userPid));
    }

    @Override
    public UserDTO create(UserDTO dto) {
        checkAdult(dto);
        User user = userMapper.toEntity(dto);
        user.setUserPid(UUID.randomUUID().toString());
        user.setRegistrationDate(LocalDate.now(ZoneOffset.UTC).toString());
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public UserDTO update(String userPid, UserDTO dto) {
        checkAdult(dto);
        User user = getUser(userPid);
        userMapper.updateEntity(dto, user);
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public void delete(String userPid) {
        userRepository.delete(getUser(userPid));
    }

    private User getUser(String userPid) {
        return userRepository.findById(userPid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisatrice introuvable : " + userPid));
    }

    /** Règle métier : l'application est réservée aux personnes majeures. */
    private void checkAdult(UserDTO dto) {
        if (!Boolean.TRUE.equals(dto.ageConfirmed18plus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'utilisatrice doit confirmer avoir 18 ans ou plus");
        }
    }
}
