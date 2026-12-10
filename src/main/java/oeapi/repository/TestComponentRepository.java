package oeapi.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import oeapi.model.TestComponent;

@Repository
public interface TestComponentRepository extends oeapiUnitaRepositoryBase<TestComponent> {

    Page<TestComponent> findByCourse_CourseId(String courseId, Pageable pageable);

    List<TestComponent> findByCourse_CourseId(String courseId);

    Page<TestComponent> findByOrganisation_OrganisationId(String organisationId, Pageable pageable);

    List<TestComponent> findByParent_ComponentId(String parentId);
}
