package com.example.application.infrastructure.persistence;

import com.example.application.domain.model.UserAccount;
import com.example.application.domain.repository.UserAccountRepository;
import com.example.application.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.example.application.infrastructure.persistence.repository.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserAccountRepositoryImpl implements UserAccountRepository {

    private final UserRepository userRepository;

    public UserAccountRepositoryImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return userRepository.findByUsername(username).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public Optional<UserAccount> findByEmail(String email) {
        return userRepository.findByEmail(email).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public UserAccount save(UserAccount userAccount) {
        return UserPersistenceMapper.toDomain(userRepository.save(UserPersistenceMapper.toEntity(userAccount)));
    }
}
