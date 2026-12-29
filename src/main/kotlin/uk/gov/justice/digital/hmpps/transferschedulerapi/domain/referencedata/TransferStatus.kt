package uk.gov.justice.digital.hmpps.transferschedulerapi.domain.referencedata

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.persistence.Cacheable
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Cache
import org.hibernate.annotations.CacheConcurrencyStrategy
import org.hibernate.annotations.Immutable
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.referencedata.TransferStatus.Code.PLANNING
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.referencedata.TransferStatus.Code.READY_TO_SCHEDULE
import java.util.UUID

val PRE_SCHEDULED_STATUSES: Set<TransferStatus.Code> = setOf(PLANNING, READY_TO_SCHEDULE)

@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
@Immutable
@Entity
@Table(name = "transfer_status")
class TransferStatus(
  code: String,
  description: String,
  sequenceNumber: Int,
  active: Boolean,
  id: UUID,
) : ReferenceData(code, description, sequenceNumber, active, id) {
  @Schema(name = "TransferStatusCode", enumAsRef = true)
  enum class Code {
    PLANNING,
    READY_TO_SCHEDULE,
    SCHEDULED,
    CANCELLED,
    EXPIRED,
    IN_TRANSIT,
    COMPLETED,
  }
}
