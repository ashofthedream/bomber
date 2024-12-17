package ashes.of.bomber.example.dto;

import ashes.of.bomber.example.models.Account;

import java.util.List;

public record GetAccountsResponse(Long userId, List<Account> accounts) {

}
