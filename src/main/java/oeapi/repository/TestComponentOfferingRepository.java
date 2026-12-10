package oeapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import oeapi.model.TestComponentOffering;

/**
 * Queries on test component offerings, whose relations live on the subtype
 * rather than on Offering.
 */
public interface TestComponentOfferingRepository extends JpaRepository<TestComponentOffering, String> {

    List<TestComponentOffering> findByTestComponent_ComponentId(String componentId);

    List<TestComponentOffering> findByTestComponent_Course_CourseId(String courseId);

    List<TestComponentOffering> findByTestCourseOffering_OfferingId(String courseOfferingId);
}
