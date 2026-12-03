# txlab (Lab 8: Spring transactions + Flyway)

    mvn test                      # Tasks A-E as tests (in-memory H2)
    mvn spring-boot:run           # file-based H2 in ./data, H2 console at /h2-console

Task E: run the app once (V1-V3 applied), stop, run again (nothing re-applied),
then copy docs/V4__add_index_owner_name.sql to src/main/resources/db/migration/ and run again.
JDBC URL for the console: jdbc:h2:file:./data/txlab (user sa, empty password).
