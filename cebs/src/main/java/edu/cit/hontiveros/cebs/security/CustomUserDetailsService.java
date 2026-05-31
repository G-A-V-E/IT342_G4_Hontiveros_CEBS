package edu.cit.hontiveros.cebs.security;

import edu.cit.hontiveros.cebs.model.User;
import edu.cit.hontiveros.cebs.repository.UserRepository;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                user.isEnabled(),
                true,
                true,
                !user.isAccountLocked(),
                authorities(user)
        );
    }

    private Collection<? extends GrantedAuthority> authorities(User user) {
        String role = user.getRole() == null ? "user" : user.getRole().trim().toLowerCase();
        String normalized = role.startsWith("role_") ? role.toUpperCase() : "ROLE_" + role.toUpperCase();
        return List.of(new SimpleGrantedAuthority(normalized));
    }
}