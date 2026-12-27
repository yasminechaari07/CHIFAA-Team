package tn.chifaa.api.security;

import java.util.Collection;
import java.util.List;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;

import tn.chifaa.api.entity.Staff;
import tn.chifaa.api.repository.StaffRepository;
import tn.chifaa.api.repository.UserRepository;

/**
 * Donne ses droits au porteur d'un jeton, à chaque requête.
 *
 * <p>Pour le personnel, le rôle est relu dans la base : un compte désactivé ou un rôle
 * modifié prend effet tout de suite, sans attendre l'expiration du jeton. De même, le jeton
 * d'une utilisatrice dont le compte est supprimé est refusé (401).</p>
 */
@Component
public class TokenRoles implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final StaffRepository staffRepository;
    private final UserRepository userRepository;

    public TokenRoles(StaffRepository staffRepository, UserRepository userRepository) {
        this.staffRepository = staffRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Collection<GrantedAuthority> convert(Jwt token) {
        String accountType = token.getClaimAsString(TokenFactory.ACCOUNT_TYPE);
        if (TokenFactory.USER.equals(accountType)) {
            if (!userRepository.existsById(token.getSubject())) {
                throw new InvalidBearerTokenException("Compte supprimé");
            }
            return List.of(new SimpleGrantedAuthority("ROLE_" + TokenFactory.USER));
        }
        if (TokenFactory.STAFF.equals(accountType)) {
            return staffRepository.findById(token.getSubject())
                    .filter(Staff::getActive)
                    .flatMap(staff -> StaffRole.fromDb(staff.getRole()))
                    .<Collection<GrantedAuthority>>map(role ->
                            List.of(new SimpleGrantedAuthority("ROLE_" + role.name())))
                    .orElse(List.of());
        }
        return List.of();
    }
}
