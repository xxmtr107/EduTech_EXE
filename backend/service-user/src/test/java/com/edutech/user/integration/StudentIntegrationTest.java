package com.edutech.user.integration;

import com.edutech.shared.domain.pagination.PageRequest;
import com.edutech.user.UserApplication;
import com.edutech.user.application.command.UpdateStudentProfileCommand;
import com.edutech.user.application.command.handler.UpdateStudentProfileCommandHandler;
import com.edutech.user.application.query.SearchStudentsQuery;
import com.edutech.user.application.query.handler.GetStudentProfileQueryHandler;
import com.edutech.user.application.query.handler.SearchStudentsQueryHandler;
import com.edutech.user.domain.model.Student;
import com.edutech.user.domain.model.enums.Semester;
import com.edutech.user.domain.model.vo.StudentCode;
import com.edutech.user.domain.model.vo.StudentId;
import com.edutech.user.domain.model.vo.UserId;
import com.edutech.user.domain.port.out.AuthUserLookupPort;
import com.edutech.user.domain.port.out.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = UserApplication.class)
@Testcontainers
@ActiveProfiles("test")
@EnabledIf("isDockerAvailable")
class StudentIntegrationTest {

    static boolean isDockerAvailable() {
        return DockerClientFactory.instance().isDockerAvailable();
    }

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("pgvector/pgvector:pg16").asCompatibleSubstituteFor("postgres")
    )
            .withDatabaseName("edutech_user_test")
            .withUsername("edutech")
            .withPassword("edutech");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.rabbitmq.host", () -> "localhost");
        registry.add("spring.autoconfigure.exclude",
                () -> "org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration,"
                        + "org.springframework.cloud.openfeign.FeignAutoConfiguration");
    }

    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private GetStudentProfileQueryHandler getStudentProfileQueryHandler;
    @Autowired
    private UpdateStudentProfileCommandHandler updateStudentProfileCommandHandler;
    @Autowired
    private SearchStudentsQueryHandler searchStudentsQueryHandler;

    @MockBean
    private AuthUserLookupPort authUserLookupPort;

    @MockBean
    private S3Presigner s3Presigner;

    private UUID authUserId;
    private StudentId studentId;

    @BeforeEach
    void setUp() {
        when(authUserLookupPort.userExists(any())).thenReturn(true);
        authUserId = UUID.randomUUID();
        Student student = new Student(
                StudentId.generate(),
                UserId.of(authUserId),
                "Integration Student",
                StudentCode.of("SE999999"),
                "Software Engineering",
                "Computing",
                Semester.SPRING,
                2026
        );
        student.updateDenormalizedStats(3, 18, 20);
        student = studentRepository.save(student);
        studentId = student.getStudentId();
    }

    @Test
    void shouldCompleteStudentProfileLifecycle() {
        var profile = getStudentProfileQueryHandler.getByStudentId(studentId.value(), authUserId, false);
        assertThat(profile.fullName()).isEqualTo("Integration Student");
        assertThat(profile.enrollmentCount()).isEqualTo(3);

        updateStudentProfileCommandHandler.handle(new UpdateStudentProfileCommand(
                authUserId,
                "0909000111",
                "https://cdn.test/avatar.png"
        ));

        var updated = getStudentProfileQueryHandler.getByAuthUserId(authUserId);
        assertThat(updated.phone()).isEqualTo("0909000111");
        assertThat(updated.avatarUrl()).isEqualTo("https://cdn.test/avatar.png");

        var search = searchStudentsQueryHandler.search(new SearchStudentsQuery(
                "Integration",
                null,
                "Software Engineering",
                null,
                null,
                PageRequest.of(0, 10)
        ));
        assertThat(search.content()).isNotEmpty();
        assertThat(search.content().getFirst().studentCode()).isEqualTo("SE999999");
    }
}
