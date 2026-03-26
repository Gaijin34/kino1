package by.bsuir.coursework.common.dto;

import by.bsuir.coursework.common.UserRole;

import java.io.Serializable;

public class UserProfileDto implements Serializable {
    private static final long serialVersionUID = 1L;

    public long id;
    public String username;
    public String displayName;
    public UserRole role;
    public boolean banned;


    public String avatarBase64;
}
