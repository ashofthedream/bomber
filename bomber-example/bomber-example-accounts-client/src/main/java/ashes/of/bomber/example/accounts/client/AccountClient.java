package ashes.of.bomber.example.accounts.client;

import ashes.of.bomber.example.dto.CreateAccountRequest;
import ashes.of.bomber.example.dto.CreateAccountsResponse;
import ashes.of.bomber.example.dto.GetAccountsResponse;
import ashes.of.bomber.example.models.Account;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

public class AccountClient {

    private final WebClient webClient;

    public AccountClient(String url) {
        this.webClient = WebClient.builder()
                .baseUrl(url)
                .build();
    }

    public Mono<CreateAccountsResponse> createAccounts(CreateAccountRequest request) {
        return webClient.post()
                .uri("/accounts/create")
                .body(BodyInserters.fromValue(request))
                .exchangeToMono(response -> response.bodyToMono(CreateAccountsResponse.class));
//                .doOnNext(response -> {
//                    System.out.println(response);
//                })
//                .map(CreateAccountsResponse::getAccounts);
    }

    public Mono<List<Account>> getAccountsByUser(long userId) {
        return webClient.get()
                .uri("/accounts/user/{userId}", userId)
                .exchangeToMono(response -> response.bodyToMono(GetAccountsResponse.class))
                .map(GetAccountsResponse::accounts);
    }

    public Mono<Account> getAccount(long accountId) {
        return webClient.get()
                .uri("/accounts/{id}", accountId)
                .exchangeToMono(response -> response.bodyToMono(Account.class));
    }

    public Mono<List<Account>> getAllAccounts() {
        return webClient.get()
                .uri("/accounts")
                .exchangeToMono(response -> response.bodyToMono(GetAccountsResponse.class))
                .map(GetAccountsResponse::accounts);
    }
}
