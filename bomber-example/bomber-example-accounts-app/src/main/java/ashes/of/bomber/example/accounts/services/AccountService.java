package ashes.of.bomber.example.accounts.services;

import ashes.of.bomber.example.models.Account;
import ashes.of.bomber.example.models.User;
import org.springframework.stereotype.Service;

import javax.annotation.Nullable;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class AccountService {
    private final AtomicLong idSeq = new AtomicLong();
    private final Map<Long, Account> accounts = new ConcurrentHashMap<>();

    public Account createAccount(Long userId, String type) {
        getAccountByUser(userId)
                .stream()
                .filter(account -> Objects.equals(account.getType(), type))
                .findFirst()
                .ifPresent(exists -> {
                    throw new RuntimeException("Account with given type: %s is already exists".formatted(type));
                });


        var account = new Account()
                .setId(idSeq.incrementAndGet())
                .setUserId(userId)
                .setType(type)
                .setAmount(BigDecimal.valueOf(1000));

        accounts.put(account.getId(), account);
        return account;
    }

    @Nullable
    public Account getAccount(long accountId) {
        return accounts.get(accountId);
    }

    public List<Account> getAccountByUser(long userId) {
        // linear search
        return accounts.values()
                .stream()
                .filter(account -> account.getUserId() == userId)
                .toList();
    }

    public Collection<Account> getAllAccounts() {
        return accounts.values();
    }
}
