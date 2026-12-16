package be.smc.education.profacile.courseservice.service;

import be.smc.education.profacile.courseservice.core.dto.records.*;
import be.smc.education.profacile.courseservice.core.entity.Subject;
import be.smc.education.profacile.courseservice.core.entity.enums.CourseLevel;
import be.smc.education.profacile.courseservice.core.exception.SubjectDependencyException;
import be.smc.education.profacile.courseservice.core.exception.SubjectHierarchyException;
import be.smc.education.profacile.courseservice.core.exception.SubjectNotFoundException;
import be.smc.education.profacile.courseservice.core.exception.SubjectValidationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SubjectServiceTest {

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private CourseOfferRepository offerRepository;

    @Mock
    private AuditRepository auditRepository;

    @InjectMocks
    private SubjectServiceImpl subjectService;

    private UUID createdBy;
    private Subject rootSubject;
    private Subject childSubject;
    private Subject grandChildSubject;

    @BeforeEach
    void setUp() {
        createdBy = UUID.randomUUID();

        // Create test hierarchy: Sciences > Mathématiques > Algèbre
        rootSubject = Subject.builder()
                .id(UUID.randomUUID())
                .name("Sciences")
                .code("SCI")
                .description("Sciences exactes et naturelles")
                .level(0)
                .path("/SCI")
                .isActive(true)
                .isPopular(true)
                .courseCount(25)
                .teacherCount(8)
                .averageHourlyRate(new BigDecimal("35.00"))
                .averageRating(new BigDecimal("4.3"))
                .displayOrder(1)
                .difficultyLevel("INTERMEDIATE")
                .build();

        childSubject = Subject.builder()
                .id(UUID.randomUUID())
                .name("Mathématiques")
                .code("MATH")
                .description("Mathématiques générales")
                .parent(rootSubject)
                .level(1)
                .path("/SCI/MATH")
                .isActive(true)
                .isPopular(true)
                .courseCount(15)
                .teacherCount(5)
                .averageHourlyRate(new BigDecimal("32.00"))
                .averageRating(new BigDecimal("4.5"))
                .displayOrder(1)
                .difficultyLevel("INTERMEDIATE")
                .build();

        grandChildSubject = Subject.builder()
                .id(UUID.randomUUID())
                .name("Algèbre")
                .code("ALG")
                .description("Algèbre linéaire et polynômes")
                .parent(childSubject)
                .level(2)
                .path("/SCI/MATH/ALG")
                .isActive(true)
                .isPopular(false)
                .courseCount(5)
                .teacherCount(2)
                .averageHourlyRate(new BigDecimal("38.00"))
                .averageRating(new BigDecimal("4.2"))
                .displayOrder(1)
                .difficultyLevel("ADVANCED")
                .build();
    }

    // ========================================
    // TESTS CRUD
    // ========================================

    @Test
    void createSubject_ShouldSucceed_WhenValidData() {
        Subject newSubject = Subject.builder()
                .name("Physique")
                .code("PHYS")
                .description("Physique générale")
                .build();

        when(subjectRepository.existsByCode("PHYS")).thenReturn(false);
        when(subjectRepository.save(any(Subject.class)))
                .thenReturn(newSubject)
                .thenReturn(newSubject);

        Subject result = subjectService.createSubject(newSubject, createdBy);

        assertNotNull(result);
        assertEquals("Physique", result.getName());
        verify(subjectRepository, times(2)).save(any(Subject.class)); // Vérifier 2 appels
    }

    @Test
    void createSubject_ShouldSetCorrectLevel_WhenHasParent() {
        Subject newSubject = Subject.builder()
                .name("Géométrie")
                .code("GEO")
                .parent(childSubject)
                .build();

        when(subjectRepository.findById(childSubject.getId())).thenReturn(Optional.of(childSubject));
        when(subjectRepository.existsById(childSubject.getId())).thenReturn(true); // Ajouter cette ligne
        when(subjectRepository.existsByCode("GEO")).thenReturn(false);
        when(subjectRepository.save(any(Subject.class))).thenReturn(newSubject);

        Subject result = subjectService.createSubject(newSubject, createdBy);

        assertEquals(2, result.getLevel());
        verify(subjectRepository, times(2)).save(any(Subject.class));
    }

    @Test
    void createSubject_ShouldThrowException_WhenCodeExists() {
        Subject newSubject = Subject.builder()
                .name("Mathématiques")
                .code("MATH")
                .build();

        when(subjectRepository.existsByCode("MATH")).thenReturn(true);

        assertThrows(SubjectValidationException.class,
                () -> subjectService.createSubject(newSubject, createdBy));
    }

    @Test
    void createSubject_ShouldThrowException_WhenMaxDepthExceeded() {
        Subject deepParent = Subject.builder()
                .id(UUID.randomUUID())
                .level(5)
                .build();

        Subject newSubject = Subject.builder()
                .name("Too Deep")
                .code("DEEP")
                .parent(deepParent)
                .build();

        when(subjectRepository.findById(deepParent.getId())).thenReturn(Optional.of(deepParent));
        when(subjectRepository.existsById(deepParent.getId())).thenReturn(true); // Ajouter cette ligne
        when(subjectRepository.existsByCode("DEEP")).thenReturn(false);

        assertThrows(SubjectHierarchyException.class,
                () -> subjectService.createSubject(newSubject, createdBy));
    }

    @Test
    void updateSubject_ShouldSucceed_WhenValidData() {
        UUID subjectId = childSubject.getId();
        Subject updatedData = Subject.builder()
                .name("Mathématiques Appliquées")
                .description("Mathématiques avec applications pratiques")
                .code("MATH")
                .build();

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(childSubject));
        when(subjectRepository.save(any(Subject.class))).thenReturn(childSubject);

        Subject result = subjectService.updateSubject(subjectId, updatedData, createdBy);

        assertNotNull(result);
        verify(subjectRepository, times(2)).save(any(Subject.class));
    }

    @Test
    void getSubjectById_ShouldReturnSubject_WhenExists() {
        UUID subjectId = childSubject.getId();
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(childSubject));

        Optional<Subject> result = subjectService.getSubjectById(subjectId);

        assertTrue(result.isPresent());
        assertEquals(subjectId, result.get().getId());
    }

    @Test
    void getSubjectByCode_ShouldReturnSubject_WhenExists() {
        when(subjectRepository.findByCode("MATH")).thenReturn(Optional.of(childSubject));

        Optional<Subject> result = subjectService.getSubjectByCode("MATH");

        assertTrue(result.isPresent());
        assertEquals("MATH", result.get().getCode());
    }

    @Test
    void deleteSubject_ShouldSucceed_WhenNoDependencies() {
        UUID subjectId = grandChildSubject.getId();

        // Configurer le subject pour n'avoir aucun cours
        grandChildSubject.setCourseCount(0);

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(grandChildSubject));
        when(subjectRepository.hasChildren(subjectId)).thenReturn(false);
        when(subjectRepository.findByParentId(subjectId)).thenReturn(Collections.emptyList());
        when(offerRepository.countCourseOffersBySubject(grandChildSubject.getCode())).thenReturn(0L);

        subjectService.deleteSubject(subjectId, createdBy);

        verify(subjectRepository).delete(grandChildSubject);
    }

    // ========================================
    // TESTS HIÉRARCHIE
    // ========================================

    @Test
    void getRootSubjects_ShouldReturnRootSubjects() {
        List<Subject> rootSubjects = Arrays.asList(rootSubject);
        when(subjectRepository.findRootSubjects()).thenReturn(rootSubjects);

        List<Subject> result = subjectService.getRootSubjects();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(0, result.get(0).getLevel());
    }

    @Test
    void getChildSubjects_ShouldReturnChildren() {
        UUID parentId = rootSubject.getId();
        List<Subject> children = Arrays.asList(childSubject);
        when(subjectRepository.findByParentId(parentId)).thenReturn(children);

        List<Subject> result = subjectService.getChildSubjects(parentId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getLevel());
    }

    @Test
    void getAllDescendants_ShouldReturnAllDescendants() {
        UUID parentId = rootSubject.getId();
        List<Subject> descendants = Arrays.asList(childSubject, grandChildSubject);
        when(subjectRepository.findById(parentId)).thenReturn(Optional.of(rootSubject));
        when(subjectRepository.findAllDescendants(parentId, rootSubject.getPath())).thenReturn(descendants);

        List<Subject> result = subjectService.getAllDescendants(parentId);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void moveSubject_ShouldSucceed_WhenValidMove() {
        UUID subjectId = grandChildSubject.getId();
        UUID newParentId = rootSubject.getId();

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(grandChildSubject));
        when(subjectRepository.findById(newParentId)).thenReturn(Optional.of(rootSubject));
        when(subjectRepository.save(any(Subject.class))).thenReturn(grandChildSubject);
        when(subjectRepository.findAllDescendants(any(), any())).thenReturn(Collections.emptyList());

        Subject result = subjectService.moveSubject(subjectId, newParentId, createdBy);

        assertNotNull(result);
        assertEquals(1, result.getLevel());
        verify(subjectRepository, atLeast(2)).save(any(Subject.class));
    }

    @Test
    void reorderSubjects_ShouldUpdateDisplayOrder() {
        UUID parentId = rootSubject.getId();
        List<UUID> orderedIds = Arrays.asList(childSubject.getId());
        List<Subject> subjects = Arrays.asList(childSubject);

        when(subjectRepository.findAllById(orderedIds)).thenReturn(subjects);

        subjectService.reorderSubjects(parentId, orderedIds, createdBy);

        verify(subjectRepository).updateDisplayOrder(childSubject.getId(), 1);
    }

    // ========================================
    // TESTS RECHERCHE ET FILTRAGE
    // ========================================

    @Test
    void getActiveSubjects_ShouldReturnPagedResults() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Subject> subjectPage = new PageImpl<>(Arrays.asList(rootSubject, childSubject));
        when(subjectRepository.findActiveSubjects(pageable)).thenReturn(subjectPage);

        Page<Subject> result = subjectService.getActiveSubjects(pageable);

        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
    }

    @Test
    void getPopularSubjects_ShouldReturnPopularSubjects() {
        List<Subject> popularSubjects = Arrays.asList(rootSubject, childSubject);
        when(subjectRepository.findPopularSubjects()).thenReturn(popularSubjects);

        List<Subject> result = subjectService.getPopularSubjects();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(Subject::getIsPopular));
    }

    @Test
    void searchByKeyword_ShouldReturnMatchingSubjects() {
        String keyword = "math";
        List<Subject> matchingSubjects = Arrays.asList(childSubject);
        when(subjectRepository.searchByKeyword(keyword)).thenReturn(matchingSubjects);

        List<Subject> result = subjectService.searchByKeyword(keyword);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getName().toLowerCase().contains("math"));
    }

    @Test
    void getSubjectsForLevel_ShouldReturnCompatibleSubjects() {
        CourseLevel level = CourseLevel.COLLEGE;
        Page<Subject> allSubjects = new PageImpl<>(Arrays.asList(rootSubject, childSubject));
        when(subjectRepository.findActiveSubjects(any(Pageable.class))).thenReturn(allSubjects);

        List<Subject> result = subjectService.getSubjectsForLevel(level);

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    // ========================================
    // TESTS STATISTIQUES AVEC VOS RECORDS
    // ========================================

    @Test
    void getAllSubjectStatistics_ShouldReturnAllStats() {
        List<SubjectStatistics> mockStats = Arrays.asList(
                new SubjectStatistics(rootSubject.getId(), "Sciences", 25, 8,
                        new BigDecimal("35.00"), new BigDecimal("4.3"), 500L),
                new SubjectStatistics(childSubject.getId(), "Mathématiques", 15, 5,
                        new BigDecimal("32.00"), new BigDecimal("4.5"), 300L)
        );
        when(subjectRepository.getSubjectStatistics()).thenReturn(mockStats);

        List<SubjectStatistics> result = subjectService.getAllSubjectStatistics();

        assertNotNull(result);
        assertEquals(2, result.size());
        SubjectStatistics stats = result.get(0);
        assertEquals(rootSubject.getId(), stats.id());
        assertEquals("Sciences", stats.name());
        assertEquals(25, stats.courseCount());
        assertEquals(8, stats.teacherCount());
        assertTrue(stats.isPopularSubject());
        assertTrue(stats.hasGoodRating());
        assertTrue(stats.isHighDemand());
    }

    @Test
    void getSubjectDistributionByLevel_ShouldReturnDistribution() {
        List<SubjectDistributionByLevel> mockDistribution = Arrays.asList(
                new SubjectDistributionByLevel(0, 5L),
                new SubjectDistributionByLevel(1, 15L),
                new SubjectDistributionByLevel(2, 8L)
        );
        when(subjectRepository.getSubjectDistributionByLevel()).thenReturn(mockDistribution);

        Map<Integer, Long> result = subjectService.getSubjectDistributionByLevel();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(5L, result.get(0));
        assertEquals(15L, result.get(1));
        assertEquals(8L, result.get(2));
    }

    @Test
    void getTrendingSubjects_ShouldReturnTrendingSubjects() {
        List<TrendingSubject> mockTrending = Arrays.asList(
                new TrendingSubject("Sciences", 25, 8),
                new TrendingSubject("Mathématiques", 15, 5)
        );
        when(subjectRepository.getTrendingSubjects(10)).thenReturn(mockTrending);
        when(subjectRepository.findByCode("Sciences")).thenReturn(Optional.of(rootSubject));
        when(subjectRepository.findByCode("Mathématiques")).thenReturn(Optional.of(childSubject));

        List<Subject> result = subjectService.getTrendingSubjects(10);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Sciences", result.get(0).getName());
        assertEquals(25, result.get(0).getCourseCount());
    }

    @Test
    void analyzeDemand_ShouldReturnDemandAnalysis() {
        List<DemandAnalysis> mockDemand = Arrays.asList(
                new DemandAnalysis("Mathématiques", 15, 5, 3.0),
                new DemandAnalysis("Physique", 8, 4, 2.0)
        );
        when(subjectRepository.getDemandAnalysis()).thenReturn(mockDemand);

        List<SubjectDemandAnalysis> result = subjectService.analyzeDemand();

        assertNotNull(result);
        assertEquals(2, result.size());
        SubjectDemandAnalysis mathAnalysis = result.get(0);
        assertEquals("Mathématiques", mathAnalysis.subject());
        // Utilisez la valeur réelle retournée par votre méthode getDemandLevel()
        assertTrue(Arrays.asList("HIGH", "Pénurie d'enseignants", "Forte demande").contains(mathAnalysis.demandLevel()));
    }

    @Test
    void exportConfiguration_ShouldReturnConfiguration() {
        // Mock la méthode repository utilisée par exportConfiguration
        List<SubjectExportData> mockExportData = Arrays.asList(
                new SubjectExportData("SCI", "Sciences", "Sciences", "Wetenschappen", 0, null, 1, true, true, false, "description", "desc_en", "desc_nl", false, null, null, "INTERMEDIATE"),
                new SubjectExportData("MATH", "Mathématiques", "Mathematics", "Wiskunde", 1, "SCI", 1, true, true, false, "description", "desc_en", "desc_nl", false, null, null, "INTERMEDIATE")
        );
        when(subjectRepository.exportSubjectConfiguration()).thenReturn(mockExportData);

        SubjectConfiguration result = subjectService.exportConfiguration();

        assertNotNull(result);
        assertNotNull(result.subjects());
        assertEquals(2, result.subjects().size());
    }

    // ========================================
    // TESTS STATISTIQUES ET POPULARITÉ
    // ========================================

    @Test
    void updateSubjectStatistics_ShouldUpdateCorrectly() {
        UUID subjectId = childSubject.getId();
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(childSubject));
        when(offerRepository.countCourseOffersBySubject(childSubject.getCode())).thenReturn(15L);
        when(subjectRepository.save(any(Subject.class))).thenReturn(childSubject);

        Subject result = subjectService.updateSubjectStatistics(subjectId);

        assertNotNull(result);
        verify(subjectRepository).save(any(Subject.class));
    }

    @Test
    void updateAllSubjectStatistics_ShouldProcessAllSubjects() {
        List<Subject> allSubjects = Arrays.asList(rootSubject, childSubject);
        when(subjectRepository.findAll()).thenReturn(allSubjects);

        // Mock findById pour chaque sujet
        when(subjectRepository.findById(rootSubject.getId())).thenReturn(Optional.of(rootSubject));
        when(subjectRepository.findById(childSubject.getId())).thenReturn(Optional.of(childSubject));

        when(offerRepository.countCourseOffersBySubject(anyString())).thenReturn(10L);
        when(subjectRepository.save(any(Subject.class))).thenReturn(rootSubject, childSubject);

        int result = subjectService.updateAllSubjectStatistics();

        assertEquals(2, result);
        verify(subjectRepository, times(2)).save(any(Subject.class));
    }

    @Test
    void updatePopularityStatus_ShouldUpdateBasedOnThreshold() {
        int threshold = 10;
        List<Subject> popularSubjects = Arrays.asList(rootSubject);
        when(subjectRepository.findPopularSubjects()).thenReturn(popularSubjects);

        int result = subjectService.updatePopularityStatus(threshold);

        assertEquals(1, result);
        verify(subjectRepository).updatePopularityStatus(threshold);
    }

    @Test
    void setActiveStatus_ShouldDeactivateChildren_WhenDeactivatingParent() {
        UUID subjectId = rootSubject.getId();
        List<Subject> children = Arrays.asList(childSubject);

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(rootSubject));
        when(subjectRepository.findByParentId(subjectId)).thenReturn(children);
        when(subjectRepository.findById(childSubject.getId())).thenReturn(Optional.of(childSubject));
        when(subjectRepository.findByParentId(childSubject.getId())).thenReturn(Collections.emptyList());
        when(subjectRepository.save(any(Subject.class))).thenReturn(rootSubject, childSubject);

        subjectService.setActiveStatus(subjectId, false, createdBy);

        verify(subjectRepository, atLeast(2)).save(any(Subject.class));
    }

    // ========================================
    // TESTS CONFIGURATION ET TRADUCTIONS
    // ========================================

    @Test
    void updateTranslations_ShouldUpdateCorrectly() {
        UUID subjectId = childSubject.getId();
        SubjectTranslation enTranslation = new SubjectTranslation("Mathematics", "General mathematics");
        SubjectTranslation nlTranslation = new SubjectTranslation("Wiskunde", "Algemene wiskunde");

        Map<String, SubjectTranslation> translations = Map.of("en", enTranslation, "nl", nlTranslation);

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(childSubject));
        when(subjectRepository.save(any(Subject.class))).thenReturn(childSubject);

        Subject result = subjectService.updateTranslations(subjectId, translations, createdBy);

        assertNotNull(result);
        verify(subjectRepository).save(any(Subject.class));
    }

    @Test
    void getLocalizedSubject_ShouldReturnLocalizedVersion() {
        UUID subjectId = childSubject.getId();
        childSubject.setNameEn("Mathematics");
        childSubject.setDescriptionEn("General mathematics");

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(childSubject));

        LocalizedSubject result = subjectService.getLocalizedSubject(subjectId, "en");

        assertNotNull(result);
        assertEquals("Mathematics", result.name());
        assertEquals("General mathematics", result.description());
    }

    @Test
    void configurePrerequisites_ShouldSetPrerequisites() {
        UUID subjectId = grandChildSubject.getId();
        List<UUID> prerequisiteIds = Arrays.asList(childSubject.getId());

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(grandChildSubject));
        when(subjectRepository.existsById(childSubject.getId())).thenReturn(true);
        when(subjectRepository.save(any(Subject.class))).thenReturn(grandChildSubject);

        Subject result = subjectService.configurePrerequisites(subjectId, prerequisiteIds, createdBy);

        assertNotNull(result);
        assertNotNull(result.getPrerequisites());
        verify(subjectRepository).save(any(Subject.class));
    }

    @Test
    void configureMaterials_ShouldSetMaterialsJson() {
        UUID subjectId = childSubject.getId();
        List<String> materials = Arrays.asList("Calculatrice", "Règle", "Compas");

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(childSubject));
        when(subjectRepository.save(any(Subject.class))).thenReturn(childSubject);

        Subject result = subjectService.configureMaterials(subjectId, materials, createdBy);

        assertNotNull(result);
        assertNotNull(result.getMaterialsRequired());
        assertTrue(result.getMaterialsRequired().contains("Calculatrice"));
        verify(subjectRepository).save(any(Subject.class));
    }

    // ========================================
    // TESTS RECOMMANDATIONS
    // ========================================

    @Test
    void getSimilarSubjects_ShouldReturnSimilarSubjects() {
        UUID subjectId = childSubject.getId();
        int limit = 5;
        List<Subject> similarSubjects = Arrays.asList(grandChildSubject);

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(childSubject));
        when(subjectRepository.findSimilarSubjects(rootSubject.getId(), subjectId, Pageable.ofSize(limit)))
                .thenReturn(similarSubjects);

        List<Subject> result = subjectService.getSimilarSubjects(subjectId, limit);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getComplementarySubjects_ShouldReturnComplementarySubjects() {
        String subjectCode = "MATH";
        int limit = 5;
        List<Subject> complementarySubjects = Arrays.asList(rootSubject);

        when(subjectRepository.findComplementarySubjects(subjectCode, Pageable.ofSize(limit)))
                .thenReturn(complementarySubjects);

        List<Subject> result = subjectService.getComplementarySubjects(subjectCode, limit);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void getRecommendedSubjectsForStudent_ShouldReturnRecommendations() {
        UUID studentId = UUID.randomUUID();
        int limit = 5;
        List<Subject> popularSubjects = Arrays.asList(rootSubject, childSubject);

        when(subjectRepository.findPopularSubjects()).thenReturn(popularSubjects);

        List<Subject> result = subjectService.getRecommendedSubjectsForStudent(studentId, limit);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void getEmergingSubjects_ShouldReturnEmergingSubjects() {
        int limit = 10;
        List<Subject> emergingSubjects = Arrays.asList(grandChildSubject);
        when(subjectRepository.getEmergingSubjects(Pageable.ofSize(limit))).thenReturn(emergingSubjects);

        List<Subject> result = subjectService.getEmergingSubjects(limit);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ========================================
    // TESTS VALIDATION
    // ========================================

    @Test
    void validateSubjectCreation_ShouldPass_WhenValidSubject() {
        Subject validSubject = Subject.builder()
                .name("Physique")
                .code("PHYS")
                .description("Physique générale")
                .minSessionDuration(60)
                .maxSessionDuration(120)
                .build();

        assertDoesNotThrow(() -> subjectService.validateSubjectCreation(validSubject));
    }

    @Test
    void validateSubjectCreation_ShouldFail_WhenInvalidName() {
        Subject invalidSubject = Subject.builder()
                .name("")
                .code("PHYS")
                .build();

        assertThrows(SubjectValidationException.class,
                () -> subjectService.validateSubjectCreation(invalidSubject));
    }

    @Test
    void validateSubjectCreation_ShouldFail_WhenInvalidCode() {
        Subject invalidSubject = Subject.builder()
                .name("Physique")
                .code("phys123!")
                .build();

        assertThrows(SubjectValidationException.class,
                () -> subjectService.validateSubjectCreation(invalidSubject));
    }

    @Test
    void existsByCode_ShouldReturnTrue_WhenCodeExists() {
        when(subjectRepository.existsByCode("MATH")).thenReturn(true);

        boolean exists = subjectService.existsByCode("MATH");

        assertTrue(exists);
    }

    @Test
    void checkDependencies_ShouldReturnDependencies() {
        UUID subjectId = rootSubject.getId();

        // Utiliser les valeurs du subject au lieu de mocker séparément
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(rootSubject));
        when(subjectRepository.hasChildren(subjectId)).thenReturn(true);
        when(subjectRepository.findByParentId(subjectId)).thenReturn(Arrays.asList(childSubject));
        when(offerRepository.countCourseOffersBySubject(rootSubject.getCode())).thenReturn(25L);

        SubjectDependencies result = subjectService.checkDependencies(subjectId);

        assertNotNull(result);
        assertTrue(result.hasChildren());
        assertTrue(result.hasActiveOffers());
        assertFalse(result.canBeDeleted());
        assertEquals(1, result.childCount());
        assertEquals(25L, result.offerCount());
        assertFalse(result.blockingReasons().isEmpty());
    }

    // ========================================
    // TESTS ANALYSE ET RAPPORTS
    // ========================================

    @Test
    void analyzeTrends_ShouldReturnTrendAnalysis() {
        int months = 6;
        List<Subject> popularSubjects = Arrays.asList(rootSubject, childSubject);
        List<Subject> emergingSubjects = Arrays.asList(grandChildSubject);

        when(subjectRepository.findPopularSubjects()).thenReturn(popularSubjects);
        when(subjectRepository.getEmergingSubjects(any(Pageable.class))).thenReturn(emergingSubjects);

        SubjectTrendsAnalysis result = subjectService.analyzeTrends(months);

        assertNotNull(result);
        assertNotNull(result.trendingSubjects());
        assertNotNull(result.decliningSubjects());
        assertNotNull(result.emergingSubjects());
        assertNotNull(result.growthRates());
        assertFalse(result.trendingSubjects().isEmpty());
    }

    @Test
    void compareSubjectPerformance_ShouldReturnComparison() {
        List<SubjectStatistics> mockStats = Arrays.asList(
                new SubjectStatistics(rootSubject.getId(), "Sciences", 25, 8,
                        new BigDecimal("35.00"), new BigDecimal("4.3"), 500L),
                new SubjectStatistics(childSubject.getId(), "Mathématiques", 15, 5,
                        new BigDecimal("32.00"), new BigDecimal("4.5"), 300L)
        );
        when(subjectRepository.getSubjectStatistics()).thenReturn(mockStats);

        List<SubjectPerformanceComparison> result = subjectService.compareSubjectPerformance();

        assertNotNull(result);
        assertEquals(2, result.size());
        SubjectPerformanceComparison firstSubject = result.get(0);
        assertEquals("Sciences", firstSubject.subject());
        assertEquals(25, firstSubject.courseCount());
        assertEquals(1, firstSubject.rank());
    }

    // ========================================
    // TESTS MAINTENANCE ET NETTOYAGE
    // ========================================

    @Test
    void updateAllPaths_ShouldUpdateAllSubjectPaths() {
        List<Subject> allSubjects = Arrays.asList(rootSubject, childSubject);
        when(subjectRepository.findAll()).thenReturn(allSubjects);

        int result = subjectService.updateAllPaths();

        assertEquals(2, result);
        verify(subjectRepository).updateAllPaths();
    }

    @Test
    void deleteOrphanSubjects_ShouldDeleteOrphans() {
        when(subjectRepository.deleteOrphanSubjects()).thenReturn(3);

        int result = subjectService.deleteOrphanSubjects();

        assertEquals(3, result);
        verify(subjectRepository).deleteOrphanSubjects();
    }

    @Test
    void cleanupObsoleteSubjects_ShouldCleanupUnusedSubjects() {
        int olderThanMonths = 6;
        Subject unusedSubject = Subject.builder()
                .id(UUID.randomUUID())
                .courseCount(0)
                .build();
        List<Subject> unusedSubjects = Arrays.asList(unusedSubject);

        when(subjectRepository.findInactiveUnusedSubjects()).thenReturn(unusedSubjects);
        when(subjectRepository.hasChildren(unusedSubject.getId())).thenReturn(false);

        int result = subjectService.cleanupObsoleteSubjects(olderThanMonths);

        assertEquals(1, result);
        verify(subjectRepository).delete(unusedSubject);
    }

    @Test
    void findUnusedSubjects_ShouldReturnUnusedSubjects() {
        List<Subject> unusedSubjects = Arrays.asList(grandChildSubject);
        when(subjectRepository.findInactiveUnusedSubjects()).thenReturn(unusedSubjects);

        List<Subject> result = subjectService.findUnusedSubjects();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(subjectRepository).findInactiveUnusedSubjects();
    }

    // ========================================
    // TESTS IMPORT/EXPORT
    // ========================================

    @Test
    void importConfiguration_ShouldImportSuccessfully() {
        SubjectConfigItem item1 = new SubjectConfigItem("PHYS", "Physique", "Physics", "Fysica",
                "Sciences physiques", null, 1, true, false, Collections.emptyList(),
                Collections.emptyList(), "INTERMEDIATE");
        SubjectConfigItem item2 = new SubjectConfigItem("CHEM", "Chimie", "Chemistry", "Scheikunde",
                "Sciences chimiques", null, 2, true, false, Collections.emptyList(),
                Collections.emptyList(), "ADVANCED");

        SubjectConfiguration config = new SubjectConfiguration(
                Arrays.asList(item1, item2),
                Collections.emptyMap(),
                Collections.emptyMap()
        );

        when(subjectRepository.existsByCode(anyString())).thenReturn(false);
        when(subjectRepository.save(any(Subject.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ImportReport result = subjectService.importConfiguration(config, createdBy);

        assertNotNull(result);
        assertEquals(2, result.totalItems());
        assertEquals(2, result.successfulImports());
        assertEquals(0, result.skippedItems());
        assertEquals(0, result.failedImports());
        assertTrue(result.errors().isEmpty());
        verify(subjectRepository, times(4)).save(any(Subject.class));
    }

    @Test
    void initializeDefaultSubjects_ShouldCreateDefaultSubjects() {
        when(subjectRepository.existsByCode(anyString())).thenReturn(false);
        // Chaque createSubject fait 2 saves, donc 5 sujets = 10 saves
        when(subjectRepository.save(any(Subject.class))).thenAnswer(invocation -> invocation.getArgument(0));

        int result = subjectService.initializeDefaultSubjects(createdBy);

        assertEquals(5, result);
        verify(subjectRepository, times(10)).save(any(Subject.class)); // 5 sujets × 2 saves chacun
    }

    // ========================================
    // TESTS HIÉRARCHIE COMPLÈTE
    // ========================================

    @Test
    void getCompleteHierarchy_ShouldBuildCorrectHierarchy() {
        List<Subject> allSubjects = Arrays.asList(rootSubject, childSubject, grandChildSubject);
        when(subjectRepository.findAll()).thenReturn(allSubjects);

        SubjectHierarchy result = subjectService.getCompleteHierarchy();

        assertNotNull(result);
        assertFalse(result.roots().isEmpty());
        assertEquals(3, result.totalSubjects());
        assertEquals(2, result.maxDepth());
    }

    @Test
    void getCompleteHierarchyCached_ShouldReturnCachedResult() {
        List<Subject> allSubjects = Arrays.asList(rootSubject);
        when(subjectRepository.findAll()).thenReturn(allSubjects);

        SubjectHierarchy result = subjectService.getCompleteHierarchyCached();

        assertNotNull(result);
    }

    // ========================================
    // TESTS MÉTHODES AVANCÉES
    // ========================================

    @Test
    void getTopSubjectsByCourseCount_ShouldReturnTopSubjects() {
        int limit = 5;
        List<Subject> topSubjects = Arrays.asList(rootSubject, childSubject);
        Page<Subject> topSubjectsPage = new PageImpl<>(topSubjects);
        when(subjectRepository.getTopSubjectsByCourseCount(Pageable.ofSize(limit))).thenReturn(topSubjectsPage);

        List<Subject> result = subjectService.getTopSubjectsByCourseCount(limit);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void getTopSubjectsByRate_ShouldReturnTopByRate() {
        int limit = 5;
        List<Subject> topSubjects = Arrays.asList(grandChildSubject, rootSubject);
        Page<Subject> topSubjectsPage = new PageImpl<>(topSubjects);
        when(subjectRepository.getTopSubjectsByRate(Pageable.ofSize(limit))).thenReturn(topSubjectsPage);

        List<Subject> result = subjectService.getTopSubjectsByRate(limit);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void setFeaturedStatus_ShouldUpdateFeaturedStatus() {
        UUID subjectId = childSubject.getId();
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(childSubject));
        when(subjectRepository.save(any(Subject.class))).thenReturn(childSubject);

        subjectService.setFeaturedStatus(subjectId, true, createdBy);

        assertTrue(childSubject.getIsFeatured());
        verify(subjectRepository).save(childSubject);
    }

    // ========================================
    // TESTS CAS D'ERREUR
    // ========================================

    @Test
    void getSubjectById_ShouldReturnEmpty_WhenNotExists() {
        UUID subjectId = UUID.randomUUID();
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.empty());

        Optional<Subject> result = subjectService.getSubjectById(subjectId);

        assertFalse(result.isPresent());
    }

    @Test
    void updateSubject_ShouldThrowException_WhenSubjectNotFound() {
        UUID subjectId = UUID.randomUUID();
        Subject updatedData = Subject.builder().name("Updated").build();

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.empty());

        assertThrows(SubjectNotFoundException.class,
                () -> subjectService.updateSubject(subjectId, updatedData, createdBy));
    }

    @Test
    void deleteSubject_ShouldThrowException_WhenHasDependencies() {
        UUID subjectId = rootSubject.getId();

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(rootSubject));
        when(subjectRepository.hasChildren(subjectId)).thenReturn(true);
        when(subjectRepository.findByParentId(subjectId)).thenReturn(Arrays.asList(childSubject));

        assertThrows(SubjectDependencyException.class,
                () -> subjectService.deleteSubject(subjectId, createdBy));
    }

    @Test
    void getAllDescendants_ShouldThrowException_WhenParentNotFound() {
        UUID parentId = UUID.randomUUID();
        when(subjectRepository.findById(parentId)).thenReturn(Optional.empty());

        assertThrows(SubjectNotFoundException.class,
                () -> subjectService.getAllDescendants(parentId));
    }

    @Test
    void moveSubject_ShouldThrowException_WhenCircularReference() {
        UUID subjectId = rootSubject.getId();
        UUID newParentId = grandChildSubject.getId();

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(rootSubject));
        when(subjectRepository.findById(newParentId)).thenReturn(Optional.of(grandChildSubject));

        assertThrows(SubjectHierarchyException.class,
                () -> subjectService.moveSubject(subjectId, newParentId, createdBy));
    }

    // ========================================
    // TESTS EDGE CASES ET ROBUSTESSE
    // ========================================

    @Test
    void updateSubjectStatistics_ShouldHandleException_WhenStatsUnavailable() {
        UUID subjectId = childSubject.getId();
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(childSubject));
        when(offerRepository.countCourseOffersBySubject(childSubject.getCode())).thenThrow(new RuntimeException("Database error"));
        when(subjectRepository.save(any(Subject.class))).thenReturn(childSubject);

        Subject result = subjectService.updateSubjectStatistics(subjectId);

        assertNotNull(result);
        verify(subjectRepository).save(any(Subject.class));
    }

    @Test
    void createSubject_ShouldGenerateCode_WhenCodeNotProvided() {
        Subject newSubject = Subject.builder()
                .name("Chimie")
                .build();

        when(subjectRepository.existsByCode(anyString())).thenReturn(false);
        when(subjectRepository.save(any(Subject.class))).thenReturn(newSubject);

        Subject result = subjectService.createSubject(newSubject, createdBy);

        assertNotNull(result);
        assertNotNull(result.getCode());
        assertFalse(result.getCode().isEmpty());
    }

    @Test
    void getSimilarSubjects_ShouldReturnEmpty_WhenNoParent() {
        UUID subjectId = rootSubject.getId();
        int limit = 5;

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(rootSubject));

        List<Subject> result = subjectService.getSimilarSubjects(subjectId, limit);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void configurePrerequisites_ShouldThrowException_WhenPrerequisiteNotFound() {
        UUID subjectId = grandChildSubject.getId();
        UUID nonExistentPrerequisite = UUID.randomUUID();
        List<UUID> prerequisiteIds = Arrays.asList(nonExistentPrerequisite);

        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(grandChildSubject));
        when(subjectRepository.existsById(nonExistentPrerequisite)).thenReturn(false);

        assertThrows(SubjectNotFoundException.class,
                () -> subjectService.configurePrerequisites(subjectId, prerequisiteIds, createdBy));
    }

    // ========================================
    // TESTS PERFORMANCE ET OPTIMISATION
    // ========================================

    @Test
    void updateAllSubjectStatistics_ShouldHandlePartialFailures() {
        Subject failingSubject = Subject.builder()
                .id(UUID.randomUUID())
                .name("Failing Subject")
                .code("FAIL")
                .build();

        List<Subject> allSubjects = Arrays.asList(rootSubject, failingSubject);

        when(subjectRepository.findAll()).thenReturn(allSubjects);

        // Mock findById pour chaque sujet
        when(subjectRepository.findById(rootSubject.getId())).thenReturn(Optional.of(rootSubject));
        when(subjectRepository.findById(failingSubject.getId())).thenReturn(Optional.of(failingSubject));

        when(offerRepository.countCourseOffersBySubject(rootSubject.getCode())).thenReturn(25L);
        when(offerRepository.countCourseOffersBySubject(failingSubject.getCode())).thenThrow(new RuntimeException("DB Error"));
        when(subjectRepository.save(any(Subject.class))).thenReturn(rootSubject).thenReturn(failingSubject);

        int result = subjectService.updateAllSubjectStatistics();

        assertEquals(2, result); // Both subjects processed
        verify(subjectRepository, times(2)).save(any(Subject.class));
    }

    // ========================================
    // TESTS WORKFLOW COMPLET
    // ========================================

    @Test
    void completeSubjectLifecycle_ShouldWorkEndToEnd() {
        Subject newSubject = Subject.builder()
                .id(UUID.randomUUID())
                .name("Biologie")
                .code("BIO")
                .description("Sciences de la vie")
                .build();

        when(subjectRepository.existsByCode("BIO")).thenReturn(false);
        when(subjectRepository.save(any(Subject.class))).thenReturn(newSubject);
        when(subjectRepository.findById(any(UUID.class))).thenReturn(Optional.of(newSubject));
        when(offerRepository.countCourseOffersBySubject("BIO")).thenReturn(10L);

        // Create
        Subject created = subjectService.createSubject(newSubject, createdBy);
        assertNotNull(created);

        // Update
        Subject updatedData = Subject.builder()
                .name("Biologie Moderne")
                .code("BIO")
                .description("Sciences de la vie moderne")
                .build();
        Subject updated = subjectService.updateSubject(created.getId(), updatedData, createdBy);
        assertNotNull(updated);

        // Update statistics
        Subject withStats = subjectService.updateSubjectStatistics(created.getId());
        assertNotNull(withStats);

        // Set featured
        subjectService.setFeaturedStatus(created.getId(), true, createdBy);

        verify(subjectRepository, atLeast(4)).save(any(Subject.class));
    }

    // ========================================
    // TESTS TRADUCTIONS AVANCÉES
    // ========================================

    @Test
    void getAllLocalizedSubjects_ShouldReturnLocalizedList() {
        String language = "en";
        Page<Subject> allSubjects = new PageImpl<>(Arrays.asList(rootSubject, childSubject));
        rootSubject.setNameEn("Sciences");
        childSubject.setNameEn("Mathematics");

        when(subjectRepository.findActiveSubjects(any(Pageable.class))).thenReturn(allSubjects);
        // Mock les findById pour chaque subject
        when(subjectRepository.findById(rootSubject.getId())).thenReturn(Optional.of(rootSubject));
        when(subjectRepository.findById(childSubject.getId())).thenReturn(Optional.of(childSubject));

        List<LocalizedSubject> result = subjectService.getAllLocalizedSubjects(language);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Sciences", result.get(0).name());
        assertEquals("Mathematics", result.get(1).name());
    }

    // ========================================
    // TESTS MÉTADONNÉES ET VALIDATION
    // ========================================

    @Test
    void validateSubjectCreation_ShouldFail_WhenInvalidSessionDurations() {
        Subject invalidSubject = Subject.builder()
                .name("Physique")
                .code("PHYS")
                .minSessionDuration(120)
                .maxSessionDuration(60)
                .build();

        assertThrows(SubjectValidationException.class,
                () -> subjectService.validateSubjectCreation(invalidSubject));
    }

    @Test
    void existsByName_ShouldReturnTrue_WhenNameExists() {
        when(subjectRepository.existsByNameIgnoreCase("Mathématiques")).thenReturn(true);

        boolean exists = subjectService.existsByName("Mathématiques");

        assertTrue(exists);
    }

    @Test
    void hasChildren_ShouldReturnTrue_WhenHasChildren() {
        UUID subjectId = rootSubject.getId();
        when(subjectRepository.hasChildren(subjectId)).thenReturn(true);

        boolean hasChildren = subjectService.hasChildren(subjectId);

        assertTrue(hasChildren);
    }

    @Test
    void canBeDeleted_ShouldReturnFalse_WhenHasDependencies() {
        UUID subjectId = rootSubject.getId();
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(rootSubject));
        when(subjectRepository.hasChildren(subjectId)).thenReturn(true);
        when(subjectRepository.findByParentId(subjectId)).thenReturn(Arrays.asList(childSubject));

        boolean canDelete = subjectService.canBeDeleted(subjectId);

        assertFalse(canDelete);
    }

    // ========================================
    // TESTS RECHERCHE AVANCÉE
    // ========================================

    @Test
    void searchByName_ShouldReturnMatchingSubjects() {
        String name = "Mathématiques";
        List<Subject> matchingSubjects = Arrays.asList(childSubject);
        when(subjectRepository.findByNameInAnyLanguage(name)).thenReturn(matchingSubjects);

        List<Subject> result = subjectService.searchByName(name);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Mathématiques", result.get(0).getName());
    }

    @Test
    void getFeaturedSubjects_ShouldReturnFeaturedSubjects() {
        rootSubject.setIsFeatured(true);
        List<Subject> featuredSubjects = Arrays.asList(rootSubject);
        when(subjectRepository.findFeaturedSubjects()).thenReturn(featuredSubjects);

        List<Subject> result = subjectService.getFeaturedSubjects();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getIsFeatured());
    }

    @Test
    void getSubjectsByLevel_ShouldReturnSubjectsAtLevel() {
        int level = 1;
        List<Subject> levelSubjects = Arrays.asList(childSubject);
        when(subjectRepository.findByLevel(level)).thenReturn(levelSubjects);

        List<Subject> result = subjectService.getSubjectsByLevel(level);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(level, result.get(0).getLevel());
    }

    @Test
    void getLeafSubjects_ShouldReturnLeafSubjects() {
        List<Subject> leafSubjects = Arrays.asList(grandChildSubject);
        when(subjectRepository.findLeafSubjects()).thenReturn(leafSubjects);

        List<Subject> result = subjectService.getLeafSubjects();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ========================================
    // TESTS VALIDATION SUPPLÉMENTAIRES
    // ========================================

    @Test
    void reorderSubjects_ShouldThrowException_WhenSubjectNotBelongToParent() {
        UUID parentId = rootSubject.getId();
        UUID wrongChildId = UUID.randomUUID();
        List<UUID> orderedIds = Arrays.asList(wrongChildId);

        Subject wrongChild = Subject.builder()
                .id(wrongChildId)
                .parent(childSubject) // Different parent
                .build();

        when(subjectRepository.findAllById(orderedIds)).thenReturn(Arrays.asList(wrongChild));

        assertThrows(SubjectValidationException.class,
                () -> subjectService.reorderSubjects(parentId, orderedIds, createdBy));
    }

    // ========================================
    // TESTS AVEC RECORDS ADDITIONNELS
    // ========================================

    @Test
    void getAncestors_ShouldReturnAncestorsList() {
        UUID subjectId = grandChildSubject.getId();
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(grandChildSubject));

        List<Subject> result = subjectService.getAncestors(subjectId);

        assertNotNull(result);
        // La méthode getAncestors() est appelée sur l'entité Subject
        verify(subjectRepository).findById(subjectId);
    }
}