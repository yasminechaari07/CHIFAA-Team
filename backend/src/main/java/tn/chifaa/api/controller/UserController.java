package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.UserService;
import tn.chifaa.api.service.dto.UserDTO;

/** Endpoints REST des utilisatrices : aucune logique métier, tout est délégué au service. */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserDTO> findAll() {
        return userService.findAll();
    }

    @GetMapping("/{userPid}")
    public UserDTO findById(@PathVariable String userPid) {
        return userService.findById(userPid);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO create(@Valid @RequestBody UserDTO dto) {
        return userService.create(dto);
    }

    @PutMapping("/{userPid}")
    public UserDTO update(@PathVariable String userPid, @Valid @RequestBody UserDTO dto) {
        return userService.update(userPid, dto);
    }

    @DeleteMapping("/{userPid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String userPid) {
        userService.delete(userPid);
    }
}
