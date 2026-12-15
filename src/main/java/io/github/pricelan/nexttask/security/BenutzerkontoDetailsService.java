package io.github.pricelan.nexttask.security;

import io.github.pricelan.nexttask.domain.Benutzerkonto;
import io.github.pricelan.nexttask.repository.BenutzerkontoRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class BenutzerkontoDetailsService implements UserDetailsService {

    private final BenutzerkontoRepository benutzerkontoRepository;

    public BenutzerkontoDetailsService(BenutzerkontoRepository benutzerkontoRepository) {
        this.benutzerkontoRepository = benutzerkontoRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Benutzerkonto konto = benutzerkontoRepository.findByEmailIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Kein Konto für " + username));

        return User.withUsername(konto.getEmail())
                .password(konto.getPasswortHash())
                .roles(konto.getSystemrolle().name())
                .build();
    }
}








