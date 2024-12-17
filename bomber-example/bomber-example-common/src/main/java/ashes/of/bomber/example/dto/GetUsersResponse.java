package ashes.of.bomber.example.dto;

import ashes.of.bomber.example.models.User;

import java.util.List;

public record GetUsersResponse(List<User> users) {

}
