package uk.gov.justice.digital.hmpps.transferschedulerapi.service.replication

import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.Transfer
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.TransferRepository
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.matchesStage
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.referencedata.TransferStatus.Code.COMPLETED
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.referencedata.TransferStatus.Code.IN_TRANSIT
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.referencedata.TransferStatus.Code.SCHEDULED
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.startsBetween
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.transferMatchesPersonIdentifier
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.transferMatchesPrisonCode
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.transferStatusCodeIn
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.TransferStage
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.replication.IdResponse
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.replication.IdSearchRequest
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.replication.IdSearchResponse

@Service
class FindIds(private val repository: TransferRepository) {
  fun matching(request: IdSearchRequest): IdSearchResponse {
    val ids = repository.findIds(request.asSpecification()).map { IdResponse(it) }
    return IdSearchResponse(ids)
  }

  private fun IdSearchRequest.asSpecification() = listOfNotNull(
    startsBetween(start, end),
    matchesStage(TransferStage.SCHEDULED),
    transferStatusCodeIn(setOf(SCHEDULED, IN_TRANSIT, COMPLETED)),
    personIdentifier?.let { transferMatchesPersonIdentifier(personIdentifier) },
    prisonCode?.let { transferMatchesPrisonCode(prisonCode) },
  ).reduce(Specification<Transfer>::and)
}
