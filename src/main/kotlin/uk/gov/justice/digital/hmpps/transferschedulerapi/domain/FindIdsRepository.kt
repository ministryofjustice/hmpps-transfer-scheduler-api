package uk.gov.justice.digital.hmpps.transferschedulerapi.domain

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.data.jpa.domain.Specification
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import kotlin.jvm.java

interface FindIdsRepository {
  fun findIds(spec: Specification<Transfer>): List<UUID>
}

@Transactional(readOnly = true)
class FindIdsRepositoryImpl : FindIdsRepository {
  @PersistenceContext
  internal lateinit var entityManager: EntityManager

  override fun findIds(spec: Specification<Transfer>): List<UUID> {
    val cb = entityManager.criteriaBuilder
    val query = cb.createQuery(UUID::class.java)
    val root = query.from(Transfer::class.java)
    query.select(root.get(Transfer::id.name))
      .where(spec.toPredicate(root, query, cb))
    return entityManager.createQuery(query).resultList
  }
}
