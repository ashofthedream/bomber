package ashes.of.bomber.example.models;

import java.util.List;

public record UserWithAccounts(User user, List<Account> accounts) {
}
