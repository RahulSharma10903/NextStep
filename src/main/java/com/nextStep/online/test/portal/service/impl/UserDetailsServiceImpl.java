package com.nextStep.online.test.portal.service.impl;

import com.nextStep.online.test.portal.constant.ErrorMessage;
import com.nextStep.online.test.portal.entity.Candidate;
import com.nextStep.online.test.portal.enums.UserRole;
import com.nextStep.online.test.portal.exception.CandidateNotFoundException;
import com.nextStep.online.test.portal.repository.CandidateRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private final CandidateRepository candidateRepository;

    public UserDetailsServiceImpl(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    /**
     * Loads user details by email (used as username) for Spring Security authentication
     *
     * @param username the email of the user trying to authenticate
     * @return UserDetails containing username and assigned roles
     * @throws UsernameNotFoundException if the user is not found in the database
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("loadUserByUsername method invoked for {}",username);
        Candidate candidate = candidateRepository.findByEmail(username).orElseThrow(() ->{
            log.error("Candidate Not Found With username {}",username);
           return  new CandidateNotFoundException(HttpStatus.NOT_FOUND, ErrorMessage.CANDIDATE_NOT_FOUND + username);
        });
        return User.builder()
                .username(candidate.getEmail())
                .password("")
                .roles(UserRole.CANDIDATE.name())
                .build();
    }
}
