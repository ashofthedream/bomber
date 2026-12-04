package ashes.of.bomber.example.users.tests;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.annotations.BeforeTestSuite;
import ashes.of.bomber.annotations.LoadTestCase;
import ashes.of.bomber.annotations.LoadTestSettings;
import ashes.of.bomber.annotations.LoadTestSuite;
import ashes.of.bomber.annotations.Throttle;
import ashes.of.bomber.example.dto.CreateUserRequest;
import ashes.of.bomber.example.users.client.UsersClient;
import ashes.of.bomber.tools.Tools;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Objects;
import java.util.Random;

@LoadTestSuite(name = "UserController")
@LoadTestSettings(time = 30, iterations = 5000)
@Throttle(threshold = 100, shared = true)
public class UserControllerLoadTest {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final Random random = new Random();
    private final UsersClient usersClient;

    public UserControllerLoadTest(UsersClient usersClient) {
        this.usersClient = usersClient;
    }

    @BeforeTestSuite(onlyOnce = true)
    public void beforeAll() {
        log.info("Create 1000 test users");
        for (int i = 0; i < 1000; i++) {
            int userId = i + 1;
            if (userId % 100 == 0) {
                log.debug("Created {} users", userId);
            }

            usersClient.createUser(new CreateUserRequest("username#" + userId))
                    .block();
        }
    }

    @LoadTestCase(async = true)
    public void createUser(Tools tools) {
        var stopwatch = tools.stopwatch();
        usersClient.createUser(new CreateUserRequest("username#" + random.nextLong()))
                .subscribe(user -> {
                    // todo add additional checks
                    stopwatch.success();
                }, stopwatch::fail);
    }

    @LoadTestCase(async = true)
    public void getUserById(Tools tools) {
        var stopwatch = tools.stopwatch();
        usersClient.getUser(random.nextInt(1000) + 1)
                .subscribe(user -> {
                    // todo add additional checks
                    stopwatch.success();
                }, stopwatch::fail);
    }

    @LoadTestCase
    public void getUserWithAccounts(Tools tools) {
        var stopwatch = tools.stopwatch();
        long userId = random.nextInt(1000) + 1;
        usersClient.getUserWithAccounts(userId)
                .subscribe(user -> {
                    if (!Objects.equals(userId, user.user().getId())) {
                        throw new RuntimeException("Invalid user returned, expected: " + userId + ", got: " + user.user().getId());
                    }

                    // todo add additional checks
                    stopwatch.success();
                }, stopwatch::fail);
    }

    @LoadTestCase
    public void getAllUsers(Tools tools) {
        var stopwatch = tools.stopwatch();
        usersClient.getUsers()
                .subscribe(users -> {
                    // todo add additional checks
                    stopwatch.success();
                }, stopwatch::fail);
    }

    @LoadTestCase
    public void getAllUsersSync() {
        var users = usersClient.getUsers()
                .block();
    }
}
