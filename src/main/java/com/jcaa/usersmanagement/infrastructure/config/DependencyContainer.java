package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CreateMunicipalityUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateProvinceUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteMunicipalityUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteProvinceUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllMunicipalitiesUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllProvincesUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetMunicipalityByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.GetProvinceByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.NotifyReportGeneratedUseCase;
import com.jcaa.usersmanagement.application.port.in.RunCensusQueryUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateMunicipalityUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateProvinceUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.service.CreateMunicipalityService;
import com.jcaa.usersmanagement.application.service.CreateProvinceService;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.DeleteMunicipalityService;
import com.jcaa.usersmanagement.application.service.DeleteProvinceService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.ExportReportService;
import com.jcaa.usersmanagement.application.service.GetAllMunicipalitiesService;
import com.jcaa.usersmanagement.application.service.GetAllProvincesService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetMunicipalityByIdService;
import com.jcaa.usersmanagement.application.service.GetProvinceByIdService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.NotifyReportGeneratedService;
import com.jcaa.usersmanagement.application.service.RunCensusQueryService;
import com.jcaa.usersmanagement.application.service.UpdateMunicipalityService;
import com.jcaa.usersmanagement.application.service.UpdateProvinceService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.ConnectionProvider;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.CensusQueryRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.MunicipalityRepositoryInMemory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ProvinceRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.MunicipalityController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ProvinceController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;

import java.nio.file.Path;
import java.sql.Connection;
import java.time.Clock;
import java.util.List;
import jakarta.validation.Validator;

public final class DependencyContainer {

  private static final String DB_HOST = "db.host";
  private static final String DB_PORT = "db.port";
  private static final String DB_NAME = "db.name";
  private static final String DB_USER = "db.username";
  private static final String DB_PASSWORD = "db.password";
  private static final String DB_SSL_MODE = "db.ssl.mode";

  private static final String REPORTS_OUTPUT_DIR = "reports.output.dir";
  private static final String REPORTS_NOTIFY_TO = "reports.notify.to";
  private static final String DEFAULT_REPORTS_DIR = "reports";

  private static final String SMTP_HOST = "smtp.host";
  private static final String SMTP_PORT = "smtp.port";
  private static final String SMTP_USER = "smtp.username";
  private static final String SMTP_PASSWORD = "smtp.password";
  private static final String SMTP_FROM = "smtp.from.address";
  private static final String SMTP_FROM_NAME = "smtp.from.name";

  private final UserController userController;
  private final MunicipalityController municipalityController;
  private final ProvinceController provinceController;
  private final ReportController reportController;

  public DependencyContainer() {
    final AppProperties properties = AppProperties.withExternalOverrides();

    final Connection connection = buildDatabaseConnection(properties);
    final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);

    final JavaMailEmailSenderAdapter emailSender =
        new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));
    final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

    // Construir Validator para las validaciones en la capa de aplicación
    final Validator validator = ValidatorProvider.buildValidator();

    final CreateUserUseCase createUserUseCase =
        new CreateUserService(userRepository, userRepository, emailNotification, validator);
    final UpdateUserUseCase updateUserUseCase =
        new UpdateUserService(userRepository, userRepository, userRepository, emailNotification, validator);
    final DeleteUserUseCase deleteUserUseCase =
        new DeleteUserService(userRepository, userRepository, validator);
    final GetUserByIdUseCase getUserByIdUseCase = new GetUserByIdService(userRepository, validator);
    final GetAllUsersUseCase getAllUsersUseCase = new GetAllUsersService(userRepository);
    final LoginUseCase loginUseCase = new LoginService(userRepository, validator);

    this.userController =
        new UserController(
            createUserUseCase,
            updateUserUseCase,
            deleteUserUseCase,
            getUserByIdUseCase,
            getAllUsersUseCase,
            loginUseCase);

    // Municipality (CEA: Censo de población) — adaptador de memoria
    final MunicipalityRepositoryInMemory municipalityRepository = new MunicipalityRepositoryInMemory();

    final CreateMunicipalityUseCase createMunicipalityUseCase =
        new CreateMunicipalityService(municipalityRepository, municipalityRepository, validator);
    final UpdateMunicipalityUseCase updateMunicipalityUseCase =
        new UpdateMunicipalityService(municipalityRepository, municipalityRepository, validator);
    final DeleteMunicipalityUseCase deleteMunicipalityUseCase =
        new DeleteMunicipalityService(municipalityRepository, municipalityRepository, validator);
    final GetMunicipalityByIdUseCase getMunicipalityByIdUseCase =
        new GetMunicipalityByIdService(municipalityRepository, validator);
    final GetAllMunicipalitiesUseCase getAllMunicipalitiesUseCase =
        new GetAllMunicipalitiesService(municipalityRepository);

    this.municipalityController =
        new MunicipalityController(
            createMunicipalityUseCase,
            updateMunicipalityUseCase,
            deleteMunicipalityUseCase,
            getMunicipalityByIdUseCase,
            getAllMunicipalitiesUseCase);

    // Province (CEA: Censo de población) — adaptador MySQL (JDBC, sin ORM) sobre la tabla provincias
    final ProvinceRepositoryMySQL provinceRepository = new ProvinceRepositoryMySQL(connection);

    final CreateProvinceUseCase createProvinceUseCase =
        new CreateProvinceService(provinceRepository, provinceRepository, validator);
    final UpdateProvinceUseCase updateProvinceUseCase =
        new UpdateProvinceService(provinceRepository, provinceRepository, validator);
    final DeleteProvinceUseCase deleteProvinceUseCase =
        new DeleteProvinceService(provinceRepository, provinceRepository, validator);
    final GetProvinceByIdUseCase getProvinceByIdUseCase =
        new GetProvinceByIdService(provinceRepository, validator);
    final GetAllProvincesUseCase getAllProvincesUseCase =
        new GetAllProvincesService(provinceRepository);

    this.provinceController =
        new ProvinceController(
            createProvinceUseCase,
            updateProvinceUseCase,
            deleteProvinceUseCase,
            getProvinceByIdUseCase,
            getAllProvincesUseCase);

    // Consultas del CEA (examen final): base de datos remota (JDBC), Strategy de exportación y SMTP.
    // El adaptador de consultas abre una conexión nueva por consulta: si la base remota no responde,
    // solo falla esa consulta y la consola vuelve al menú.
    final DatabaseConfig databaseConfig = buildDatabaseConfig(properties);
    final ConnectionProvider reportsConnectionProvider =
        () -> DatabaseConnectionFactory.createConnection(databaseConfig);
    final Clock clock = Clock.systemDefaultZone();

    final RunCensusQueryUseCase runCensusQueryUseCase =
        new RunCensusQueryService(
            new CensusQueryRepositoryMySQL(reportsConnectionProvider, clock), validator, clock);
    final ExportReportUseCase exportReportUseCase =
        new ExportReportService(
            List.of(new JsonReportExporter(), new ExcelReportExporter(), new PdfReportExporter()),
            Path.of(properties.getOrDefault(REPORTS_OUTPUT_DIR, DEFAULT_REPORTS_DIR)),
            validator,
            clock);
    final NotifyReportGeneratedUseCase notifyReportGeneratedUseCase =
        new NotifyReportGeneratedService(emailSender, validator);

    this.reportController =
        new ReportController(
            runCensusQueryUseCase,
            exportReportUseCase,
            notifyReportGeneratedUseCase,
            properties.getOrDefault(REPORTS_NOTIFY_TO, ""));
  }

  public UserController userController() {
    return userController;
  }

  public MunicipalityController municipalityController() {
    return municipalityController;
  }

  public ProvinceController provinceController() {
    return provinceController;
  }

  public ReportController reportController() {
    return reportController;
  }

  private static Connection buildDatabaseConnection(final AppProperties properties) {
    return DatabaseConnectionFactory.createConnection(buildDatabaseConfig(properties));
  }

  private static DatabaseConfig buildDatabaseConfig(final AppProperties properties) {
    return new DatabaseConfig(
        properties.get(DB_HOST),
        properties.getInt(DB_PORT),
        properties.get(DB_NAME),
        properties.get(DB_USER),
        properties.get(DB_PASSWORD),
        properties.getOrDefault(DB_SSL_MODE, DatabaseConfig.SSL_DISABLED));
  }

  private static SmtpConfig buildSmtpConfig(final AppProperties properties) {
    return new SmtpConfig(
        properties.get(SMTP_HOST),
        properties.getInt(SMTP_PORT),
        properties.get(SMTP_USER),
        properties.get(SMTP_PASSWORD),
        properties.get(SMTP_FROM),
        properties.get(SMTP_FROM_NAME));
  }
}
