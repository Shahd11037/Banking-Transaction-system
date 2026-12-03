package com.bank.config;

import com.bank.dao.AccountDAO;
import com.bank.dao.AuditLogDAO;
import com.bank.dao.ClaimCodeDAO;
import com.bank.dao.CustomerDAO;
import com.bank.dao.DBConnection;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UserDAO;
import com.bank.exception.BankException;
import com.bank.service.AuditService;
import com.bank.service.AuthService;
import com.bank.service.BankService;
import com.bank.service.ExportService;
import com.bank.service.FraudDetectionService;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.math.BigDecimal;

/**
 * Spring Boot configuration class wiring plain-Java DAOs and services as Spring beans
 * without introducing Spring dependencies into the core layers.
 */
@Configuration
public class BeanConfig implements WebMvcConfigurer {

    private static final Logger LOGGER = LoggerFactory.getLogger(BeanConfig.class);

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("forward:/login.html");
    }

    /** @return singleton {@link DBConnection} */
    @Bean
    public DBConnection dbConnection() {
        return DBConnection.getInstance();
    }

    /** @return {@link CustomerDAO} bean */
    @Bean
    public CustomerDAO customerDAO(DBConnection dbConnection) {
        return new CustomerDAO(dbConnection);
    }

    /** @return {@link AccountDAO} bean */
    @Bean
    public AccountDAO accountDAO(DBConnection dbConnection) {
        return new AccountDAO(dbConnection);
    }

    /** @return {@link TransactionDAO} bean */
    @Bean
    public TransactionDAO transactionDAO(DBConnection dbConnection) {
        return new TransactionDAO(dbConnection);
    }

    /** @return {@link UserDAO} bean */
    @Bean
    public UserDAO userDAO(DBConnection dbConnection) {
        return new UserDAO(dbConnection);
    }

    /** @return {@link ClaimCodeDAO} bean */
    @Bean
    public ClaimCodeDAO claimCodeDAO() {
        return new ClaimCodeDAO();
    }

    /** @return {@link AuditLogDAO} bean */
    @Bean
    public AuditLogDAO auditLogDAO(DBConnection dbConnection) {
        return new AuditLogDAO(dbConnection);
    }

    /** @return {@link AuditService} bean */
    @Bean
    public AuditService auditService(AuditLogDAO auditLogDAO) {
        return new AuditService(auditLogDAO);
    }

    /** @return {@link FraudDetectionService} bean */
    @Bean
    public FraudDetectionService fraudDetectionService(
            AuditService auditService,
            @Value("${bank.fraud.threshold:10000.00}") BigDecimal threshold,
            @Value("${bank.fraud.multiplier:5.0}") BigDecimal multiplier,
            @Value("${bank.fraud.max-ops-per-minute:5}") int maxOpsPerMinute) {
        return new FraudDetectionService(auditService, threshold, multiplier, maxOpsPerMinute);
    }

    /** @return {@link BankService} bean */
    @Bean
    public BankService bankService(
            DBConnection dbConnection,
            CustomerDAO customerDAO,
            AccountDAO accountDAO,
            TransactionDAO transactionDAO,
            UserDAO userDAO,
            AuditService auditService,
            FraudDetectionService fraudDetectionService,
            @Value("${bank.daily.limit:5000.00}") BigDecimal dailyLimit) {
        return new BankService(
                dbConnection, customerDAO, accountDAO, transactionDAO, userDAO,
                auditService, fraudDetectionService, dailyLimit);
    }

    /** @return {@link AuthService} bean */
    @Bean
    public AuthService authService(DBConnection dbConnection,
                                   UserDAO userDAO,
                                   CustomerDAO customerDAO,
                                   ClaimCodeDAO claimCodeDAO,
                                   AuditService auditService) {
        return new AuthService(dbConnection, userDAO, customerDAO, claimCodeDAO, auditService);
    }

    /** @return {@link ExportService} bean */
    @Bean
    public ExportService exportService(BankService bankService) {
        return new ExportService(bankService);
    }

    /**
     * Loads the initial in-memory cache from SQL Server when the web server starts.
     *
     * @param bankService core banking service
     * @return startup runner
     */
    @Bean
    public ApplicationRunner cacheWarmupRunner(BankService bankService) {
        return args -> {
            try {
                bankService.loadCache();
            } catch (BankException ex) {
                LOGGER.warn("Initial cache warmup skipped (database unavailable at startup): {}", ex.getMessage());
            }
        };
    }

    /**
     * Configures Swagger / OpenAPI 3 documentation with Bearer token authentication.
     *
     * @return OpenAPI descriptor
     */
    @Bean
    public OpenAPI bankOpenAPI() {
        String schemeName = "BearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("Banking System REST API")
                        .version("1.0.0")
                        .description("Production-quality Banking System REST API backed by SQL Server JDBC"))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components()
                        .addSecuritySchemes(schemeName, new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("UUID")));
    }
}
