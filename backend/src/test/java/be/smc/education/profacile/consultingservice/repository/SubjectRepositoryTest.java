package be.smc.education.profacile.courseservice.repository;

import be.smc.education.profacile.courseservice.core.entity.Subject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("SubjectRepository Tests")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SubjectRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SubjectRepository subjectRepository;

    private Subject parentSubject;
    private Subject childSubject;
    private Subject independentSubject;
    private UUID createdBy;

    @BeforeEach
    void setUp() {
        subjectRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();

        createdBy = UUID.randomUUID();

        // Create parent subject (Sciences) - is a category
        parentSubject = Subject.builder()
                .name("Sciences")
                .code("SCI")
                .description("Sciences générales")
                .icon("fa-flask")
                .color("#FF5733")
                .displayOrder(1)
                .isActive(true)
                .level(0)
                .createdBy(createdBy)
                .build();

        // Create child subject (Mathematics) - not a category
        childSubject = Subject.builder()
                .name("Mathématiques")
                .code("MATH")
                .description("Mathématiques de base à avancées")
                .icon("fa-calculator")
                .color("#337AFF")
                .displayOrder(1)
                .isActive(true)
                .level(1)
                .parent(parentSubject)
                .createdBy(createdBy)
                .build();

        // Create independent subject - not a category
        independentSubject = Subject.builder()
                .name("Français")
                .code("FR")
                .description("Langue française et littérature")
                .icon("fa-book")
                .color("#33FF57")
                .displayOrder(2)
                .isActive(true)
                .level(0)
                .createdBy(createdBy)
                .build();
    }

    @Nested
    @DisplayName("Basic Repository Operations")
    class BasicOperationsTests {

        @Test
        @DisplayName("Should save and find subject by ID")
        void saveAndFindById() {
            // When
            Subject saved = subjectRepository.save(parentSubject);

            // Then
            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getName()).isEqualTo("Sciences");
            assertThat(saved.getCode()).isEqualTo("SCI");

            Optional<Subject> found = subjectRepository.findById(saved.getId());
            assertThat(found).isPresent();
            assertThat(found.get().getDescription()).isEqualTo("Sciences générales");
        }

        @Test
        @DisplayName("Should find subject by code")
        void findByCode() {
            // Given
            subjectRepository.save(parentSubject);

            // When
            Optional<Subject> found = subjectRepository.findByCode("SCI");

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getName()).isEqualTo("Sciences");
        }

        @Test
        @DisplayName("Should find subjects by name (ignore case)")
        void findByNameIgnoreCase() {
            // Given
            subjectRepository.save(parentSubject);
            subjectRepository.save(independentSubject);

            // When
            List<Subject> results = subjectRepository.findByNameIgnoreCase("sciences");

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getName()).isEqualTo("Sciences");
        }
    }

    @Nested
    @DisplayName("Hierarchy Tests")
    class HierarchyTests {

        @Test
        @DisplayName("Should find root subjects (no parent)")
        void findRootSubjects() {
            // Given
            Subject savedParent = subjectRepository.save(parentSubject);
            childSubject.setParent(savedParent);
            subjectRepository.save(childSubject);
            subjectRepository.save(independentSubject);

            // When
            List<Subject> roots = subjectRepository.findRootSubjects();

            // Then
            assertThat(roots).hasSize(2);
            assertThat(roots)
                    .extracting(Subject::getName)
                    .containsExactlyInAnyOrder("Sciences", "Français");
        }

        @Test
        @DisplayName("Should find children by parent ID")
        void findByParentId() {
            // Given
            Subject savedParent = subjectRepository.save(parentSubject);
            childSubject.setParent(savedParent);
            subjectRepository.save(childSubject);

            // When
            List<Subject> children = subjectRepository.findByParentId(savedParent.getId());

            // Then
            assertThat(children).hasSize(1);
            assertThat(children.get(0).getName()).isEqualTo("Mathématiques");
            assertThat(children.get(0).getParent().getId()).isEqualTo(savedParent.getId());
        }

        @Test
        @DisplayName("Should find subjects by level")
        void findByLevel() {
            // Given
            Subject savedParent = subjectRepository.save(parentSubject);
            childSubject.setParent(savedParent);
            subjectRepository.save(childSubject);
            subjectRepository.save(independentSubject);

            // When
            List<Subject> level0Subjects = subjectRepository.findByLevel(0);
            List<Subject> level1Subjects = subjectRepository.findByLevel(1);

            // Then
            assertThat(level0Subjects).hasSize(2);
            assertThat(level0Subjects)
                    .extracting(Subject::getName)
                    .containsExactlyInAnyOrder("Sciences", "Français");

            assertThat(level1Subjects).hasSize(1);
            assertThat(level1Subjects.get(0).getName()).isEqualTo("Mathématiques");
        }
    }

    @Nested
    @DisplayName("Active Subjects Tests")
    class ActiveSubjectsTests {

        @Test
        @DisplayName("Should find active subjects")
        void findActiveSubjects() {
            // Given
            Subject inactiveSubject = Subject.builder()
                    .name("Matière Inactive")
                    .code("INACT")
                    .isActive(false)
                    .createdBy(createdBy)
                    .build();

            subjectRepository.save(parentSubject);
            subjectRepository.save(independentSubject);
            subjectRepository.save(inactiveSubject);

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<Subject> activeSubjects = subjectRepository.findActiveSubjects(pageable);

            // Then
            assertThat(activeSubjects.getContent()).hasSize(2);
            assertThat(activeSubjects.getContent())
                    .extracting(Subject::getName)
                    .containsExactlyInAnyOrder("Sciences", "Français");
        }
    }

    @Nested
    @DisplayName("Popular and Featured Tests")
    class PopularFeaturedTests {

        @Test
        @DisplayName("Should find popular subjects")
        void findPopularSubjects() {
            // Given
            parentSubject.setIsPopular(true);
            independentSubject.setIsPopular(false);

            subjectRepository.save(parentSubject);
            subjectRepository.save(independentSubject);

            // When
            List<Subject> popularSubjects = subjectRepository.findPopularSubjects();

            // Then
            assertThat(popularSubjects).hasSize(1);
            assertThat(popularSubjects.get(0).getName()).isEqualTo("Sciences");
            assertThat(popularSubjects.get(0).getIsPopular()).isTrue();
        }

        @Test
        @DisplayName("Should find featured subjects")
        void findFeaturedSubjects() {
            // Given
            parentSubject.setIsFeatured(true);
            independentSubject.setIsFeatured(false);

            subjectRepository.save(parentSubject);
            subjectRepository.save(independentSubject);

            // When
            List<Subject> featuredSubjects = subjectRepository.findFeaturedSubjects();

            // Then
            assertThat(featuredSubjects).hasSize(1);
            assertThat(featuredSubjects.get(0).getName()).isEqualTo("Sciences");
            assertThat(featuredSubjects.get(0).getIsFeatured()).isTrue();
        }
    }

    @Nested
    @DisplayName("Statistics Tests")
    class StatisticsTests {

        @Test
        @DisplayName("Should count active subjects")
        void countActiveSubjects() {
            // Given
            Subject inactiveSubject = Subject.builder()
                    .name("Inactive")
                    .isActive(false)
                    .createdBy(createdBy)
                    .build();

            subjectRepository.save(parentSubject);
            subjectRepository.save(independentSubject);
            subjectRepository.save(inactiveSubject);

            // When
            long count = subjectRepository.countActiveSubjects();

            // Then
            assertThat(count).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Search Tests")
    class SearchTests {

        @Test
        @DisplayName("Should search subjects by keyword")
        void searchByKeyword() {
            // Given
            subjectRepository.save(parentSubject);
            subjectRepository.save(independentSubject);

            Subject mathSubject = Subject.builder()
                    .name("Mathématiques Avancées")
                    .code("MATH_ADV")
                    .description("Mathématiques de niveau supérieur")
                    .isActive(true)
                    .createdBy(createdBy)
                    .build();
            subjectRepository.save(mathSubject);

            // When
            List<Subject> results = subjectRepository.searchByKeyword("math");

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getName()).contains("Mathématiques");
        }

        @Test
        @DisplayName("Should find subjects by alias")
        void findByAlias() {
            // Given
            parentSubject.setAliases("science,sciences,sci");
            subjectRepository.save(parentSubject);

            // When
            List<Subject> results = subjectRepository.findByAlias("science");

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getName()).isEqualTo("Sciences");
        }
    }

    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("Should check if code exists")
        void existsByCode() {
            // Given
            subjectRepository.save(parentSubject);

            // When
            boolean exists = subjectRepository.existsByCode("SCI");
            boolean notExists = subjectRepository.existsByCode("NONEXISTENT");

            // Then
            assertThat(exists).isTrue();
            assertThat(notExists).isFalse();
        }

        @Test
        @DisplayName("Should check if name exists")
        void existsByNameIgnoreCase() {
            // Given
            subjectRepository.save(parentSubject);

            // When
            boolean exists = subjectRepository.existsByNameIgnoreCase("SCIENCES");
            boolean notExists = subjectRepository.existsByNameIgnoreCase("NonExistent");

            // Then
            assertThat(exists).isTrue();
            assertThat(notExists).isFalse();
        }

        @Test
        @DisplayName("Should check if code exists excluding ID")
        void existsByCodeExcludingId() {
            // Given
            Subject saved = subjectRepository.save(parentSubject);

            // When
            boolean existsExcludingSelf = subjectRepository.existsByCodeExcludingId("SCI", saved.getId());
            boolean existsExcludingOther = subjectRepository.existsByCodeExcludingId("SCI", UUID.randomUUID());

            // Then
            assertThat(existsExcludingSelf).isFalse();
            assertThat(existsExcludingOther).isTrue();
        }

        @Test
        @DisplayName("Should check if subject has children")
        void hasChildren() {
            // Given
            Subject savedParent = subjectRepository.save(parentSubject);
            childSubject.setParent(savedParent);
            subjectRepository.save(childSubject);

            Subject savedIndependent = subjectRepository.save(independentSubject);

            // When
            boolean parentHasChildren = subjectRepository.hasChildren(savedParent.getId());
            boolean independentHasChildren = subjectRepository.hasChildren(savedIndependent.getId());

            // Then
            assertThat(parentHasChildren).isTrue();
            assertThat(independentHasChildren).isFalse();
        }
    }

    @Nested
    @DisplayName("Update Operations Tests")
    class UpdateOperationsTests {

        @Test
        @DisplayName("Should update display order")
        void updateDisplayOrder() {
            // Given
            Subject saved = subjectRepository.save(parentSubject);
            assertThat(saved.getDisplayOrder()).isEqualTo(1);

            // When
            subjectRepository.updateDisplayOrder(saved.getId(), 5);
            subjectRepository.flush();
            entityManager.clear(); // Clear the persistence context

            // Then
            Subject updated = subjectRepository.findById(saved.getId()).orElseThrow();
            assertThat(updated.getDisplayOrder()).isEqualTo(5);
        }
    }

    @Nested
    @DisplayName("Complex Queries Tests")
    class ComplexQueriesTests {

        @Test
        @DisplayName("Should get subject hierarchy")
        void getSubjectHierarchy() {
            // Given
            Subject savedParent = subjectRepository.save(parentSubject);
            childSubject.setParent(savedParent);
            subjectRepository.save(childSubject);
            subjectRepository.save(independentSubject);

            // When
            List<SubjectRepository.SubjectHierarchyView> hierarchy =
                    subjectRepository.getSubjectHierarchy();

            // Then
            assertThat(hierarchy).hasSize(3);
            assertThat(hierarchy)
                    .extracting(SubjectRepository.SubjectHierarchyView::getName)
                    .containsExactlyInAnyOrder("Sciences", "Mathématiques", "Français");
        }

        @Test
        @DisplayName("Should find subjects for selector")
        void findSubjectsForSelector() {
            // Given
            Subject savedParent = subjectRepository.save(parentSubject);
            childSubject.setParent(savedParent);
            subjectRepository.save(childSubject);
            subjectRepository.save(independentSubject);

            // When
            List<SubjectRepository.SubjectSelectorView> subjects =
                    subjectRepository.getSubjectsForSelector();

            // Then
            assertThat(subjects).hasSize(3);
            assertThat(subjects)
                    .extracting(SubjectRepository.SubjectSelectorView::getName)
                    .containsExactlyInAnyOrder("Sciences", "Mathématiques", "Français");
        }
    }

    @Nested
    @DisplayName("Multilingual Tests")
    class MultilingualTests {

        @Test
        @DisplayName("Should find subjects by name in any language")
        void findByNameInAnyLanguage() {
            // Given
            parentSubject.setNameEn("Sciences");
            parentSubject.setNameNl("Wetenschappen");
            subjectRepository.save(parentSubject);

            // When
            List<Subject> resultsFr = subjectRepository.findByNameInAnyLanguage("Sciences");
            List<Subject> resultsEn = subjectRepository.findByNameInAnyLanguage("Sciences");
            List<Subject> resultsNl = subjectRepository.findByNameInAnyLanguage("Wetenschappen");

            // Then
            assertThat(resultsFr).hasSize(1);
            assertThat(resultsEn).hasSize(1);
            assertThat(resultsNl).hasSize(1);
        }

        @Test
        @DisplayName("Should get subjects with translations")
        void getSubjectsWithTranslations() {
            // Given
            parentSubject.setNameEn("Sciences");
            parentSubject.setNameNl("Wetenschappen");
            subjectRepository.save(parentSubject);

            independentSubject.setNameEn("French");
            independentSubject.setNameNl("Frans");
            subjectRepository.save(independentSubject);

            // When
            List<SubjectRepository.SubjectTranslationView> translations =
                    subjectRepository.getSubjectsWithTranslations();

            // Then
            assertThat(translations).hasSize(2);
            assertThat(translations)
                    .extracting(SubjectRepository.SubjectTranslationView::getNameFr)
                    .containsExactlyInAnyOrder("Sciences", "Français");
        }
    }

    @Nested
    @DisplayName("Leaf Subjects Tests")
    class LeafSubjectsTests {

        @Test
        @DisplayName("Should find leaf subjects (subjects without children)")
        void findLeafSubjects() {
            // Given
            Subject savedParent = subjectRepository.save(parentSubject);
            childSubject.setParent(savedParent);
            subjectRepository.save(childSubject);
            subjectRepository.save(independentSubject);

            // When
            List<Subject> leafSubjects = subjectRepository.findLeafSubjects();

            // Then
            assertThat(leafSubjects).hasSize(2);
            assertThat(leafSubjects)
                    .extracting(Subject::getName)
                    .containsExactlyInAnyOrder("Mathématiques", "Français");
        }
    }

    @Nested
    @DisplayName("Prerequisites Tests")
    class PrerequisitesTests {

        @Test
        @DisplayName("Should find subjects requiring certification")
        void findSubjectsRequiringCertification() {
            // Given
            parentSubject.setRequiresCertification(true);
            subjectRepository.save(parentSubject);
            subjectRepository.save(independentSubject);

            // When
            List<Subject> certificationRequired = subjectRepository.findSubjectsRequiringCertification();

            // Then
            assertThat(certificationRequired).hasSize(1);
            assertThat(certificationRequired.get(0).getName()).isEqualTo("Sciences");
        }
    }
}