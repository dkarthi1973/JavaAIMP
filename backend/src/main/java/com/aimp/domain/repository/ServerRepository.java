package com.aimp.domain.repository;

import com.aimp.domain.model.Server;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for Server entity
 */
@Repository
public interface ServerRepository extends JpaRepository<Server, Long> {

    Optional<Server> findByHostname(String hostname);

    List<Server> findByStatus(Server.ServerStatus status);

    List<Server> findByPlatform(Server.Platform platform);

    List<Server> findByEnvironment(Server.Environment environment);

    @Query("SELECT s FROM Server s WHERE s.status = :status AND s.environment = :environment")
    List<Server> findByStatusAndEnvironment(
        @Param("status") Server.ServerStatus status,
        @Param("environment") Server.Environment environment
    );

    @Query("SELECT s FROM Server s WHERE s.tags LIKE %:tag%")
    List<Server> findByTagsContaining(@Param("tag") String tag);

    @Query("SELECT COUNT(s) FROM Server s WHERE s.status = :status")
    long countByStatus(@Param("status") Server.ServerStatus status);
}
