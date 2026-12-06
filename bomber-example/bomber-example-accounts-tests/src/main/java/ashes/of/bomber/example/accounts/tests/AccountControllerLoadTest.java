package ashes.of.bomber.example.accounts.tests;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.builders.TestSuiteBuilder;
import ashes.of.bomber.example.accounts.client.AccountClient;
import ashes.of.bomber.example.dto.CreateAccountRequest;
import ashes.of.bomber.example.dto.CreateAccountsResponse;
import ashes.of.bomber.tools.Tools;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Random;


public class AccountControllerLoadTest {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    public record Context(Random random, AccountClient accountClient) {
        long randomId() {
            return random.nextInt(1000) + 1;
        }
    }

    public static void create(TestSuiteBuilder<Context> builder, AccountClient accountClient) {
        builder.name("AccountControllerLoadTest")
                .withSharedContext(() -> new Context(new Random(), accountClient))
                .beforeSuite(true, AccountControllerLoadTest::beforeSuite)
                .testCase(testCase -> testCase
                        .name("createAccountAndThenGetIt")
                        .async(true)
                        .test(AccountControllerLoadTest::createAccountAndThenGetIt)
                )
                .testCase(testCase -> testCase
                        .name("getAccountsByUser")
                        .async(true)
                        .test(AccountControllerLoadTest::getAccountsByUser)
                )
                .testCase(testCase -> testCase
                        .name("getAccounts")
                        .async(true)
                        .test(AccountControllerLoadTest::getAccounts)
                );
    }

    private static void beforeSuite(Context context) {
        log.info("Create 1000 accounts for test");
        for (long i = 0; i < 1000; i++) {
            if (i > 0 && i % 100 == 0) {
                log.debug("Created {} accounts", i);
            }

            context.accountClient()
                    .createAccounts(new CreateAccountRequest(i + 1, "TEST"))
                    .block();
        }
    }

    private static void createAccountAndThenGetIt(Context context, Tools tools) {
        var overall = tools.stopwatch();
        var create = tools.stopwatch("create");
        var client = context.accountClient();
        client.createAccounts(new CreateAccountRequest(context.randomId(), "TEST"))
                .map(CreateAccountsResponse::accounts)
                .subscribe(accounts -> {
                    create.success();

                    accounts.stream()
                            .findFirst()
                            .ifPresent(createdAccount -> {
                                tools.measure("get", sw -> {
                                    client.getAccount(createdAccount.getId())
                                            .subscribe(account -> {

                                                // todo check that get returned same account

                                                sw.success();
                                                overall.success();
                                            }, th -> {
                                                sw.fail(th);
                                                overall.fail(th);
                                            });
                                });
                            });

                }, th -> {
                    create.fail(th);
                    overall.fail(th);
                });
    }

    private static void getAccountsByUser(Context context, Tools tools) {
        var stopwatch = tools.stopwatch();
        context.accountClient()
                .getAccountsByUser(context.randomId())
                .subscribe(account -> stopwatch.success(), stopwatch::fail);
    }

    private static void getAccounts(Context context, Tools tools) {
        var stopwatch = tools.stopwatch();
        context.accountClient()
                .getAllAccounts()
                .subscribe(account -> stopwatch.success(), stopwatch::fail);
    }
}
