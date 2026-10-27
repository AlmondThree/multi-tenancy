package com.multitenancy.systems.dto.api.users;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsersCreateResponse  {
    private Boolean status;
    private String message;
    private String id;
}
