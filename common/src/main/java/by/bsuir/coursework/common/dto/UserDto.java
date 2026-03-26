package by.bsuir.coursework.common.dto;

import by.bsuir.coursework.common.UserRole;

import java.io.Serializable;

public class UserDto implements Serializable {
    private static final long serialVersionUID = 1L;

    public long id;
    public String username;
    public UserRole role;
    public boolean banned;

    public String contact;
    public String firstName;
    public String lastName;
    public String city;
    public boolean active;
    public String displayName;
}
