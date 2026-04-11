package com.example.application.application.mapper;

import com.example.application.application.dto.UserResult;
import com.example.application.domain.model.UserAccount;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResult toUserResult(UserAccount user);
}
