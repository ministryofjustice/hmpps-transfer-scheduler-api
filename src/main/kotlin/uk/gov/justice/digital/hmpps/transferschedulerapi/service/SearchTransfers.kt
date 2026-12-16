package uk.gov.justice.digital.hmpps.transferschedulerapi.service

import org.springframework.data.domain.Page
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.Transfer
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.TransferRepository
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.destinationCodeIn
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.logisticsCodeIn
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.matchesStage
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.priorityCodeIn
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.requestedOnBetween
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.startsBetween
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.transferMatchesPersonIdentifier
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.transferMatchesPersonName
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.transferMatchesPersonPrisonCode
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.transferMatchesPrisonCode
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.transferReasonCodeIn
import uk.gov.justice.digital.hmpps.transferschedulerapi.domain.transferStatusCodeIn
import uk.gov.justice.digital.hmpps.transferschedulerapi.integration.prisonersearch.Prisoner
import uk.gov.justice.digital.hmpps.transferschedulerapi.integration.prisonregister.PrisonRegisterClient
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.TransferStage
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.paged.PageMetadata
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.paged.PersonTransferSearchRequest
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.paged.PlanningSearchRequest
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.paged.PrisonTransferSearchRequest
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.paged.TransferSearchRequest
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.paged.TransferSearchResponse

@Service
class SearchTransfers(
  private val transferRepository: TransferRepository,
  private val prisonRegister: PrisonRegisterClient,
) {
  fun findForPrison(prisonCode: String, request: PrisonTransferSearchRequest): TransferSearchResponse = transferRepository.findAll(request.asSpecification(prisonCode), request.pageable()).asSearchResponse()

  fun findForPerson(personIdentifier: String, request: PersonTransferSearchRequest): TransferSearchResponse = transferRepository.findAll(request.asSpecification(personIdentifier), request.pageable()).asSearchResponse()

  private fun TransferSearchRequest.defaults(): List<Specification<Transfer>> = listOfNotNull(
    statusCodes.takeIf { it.isNotEmpty() }?.let { transferStatusCodeIn(it) },
    reasonCodes.takeIf { it.isNotEmpty() }?.let { transferReasonCodeIn(it) },
  )

  private fun PersonTransferSearchRequest.asSpecification(personIdentifier: String): Specification<Transfer> = (
    listOfNotNull(
      transferMatchesPersonIdentifier(personIdentifier, null),
      matchesStage(TransferStage.SCHEDULED),
    ) + defaults()
    ).reduce(Specification<Transfer>::and)

  private fun PrisonTransferSearchRequest.asSpecification(prisonCode: String): Specification<Transfer> = (
    listOfNotNull(
      transferMatchesPrisonCode(prisonCode),
      matchesStage(stage),
      if (this is PlanningSearchRequest && isRequestedOnSearch()) requestedOnBetween(start!!, end!!) else startsBetween(start, end),
      destinationCodes.takeIf { it.isNotEmpty() }?.let { destinationCodeIn(it) },
      logisticsCodes.takeIf { it.isNotEmpty() }?.let { logisticsCodeIn(it) },
      if (this is PlanningSearchRequest) priorityCodes.takeIf { it.isNotEmpty() }?.let { priorityCodeIn(it) } else null,
      query?.let {
        if (it.isPersonIdentifier()) {
          transferMatchesPersonIdentifier(it, prisonCode)
        } else {
          transferMatchesPersonName(it, prisonCode)
        }
      } ?: transferMatchesPersonPrisonCode(prisonCode),
    ) + defaults()
    ).reduce(Specification<Transfer>::and)

  private fun String.isPersonIdentifier(): Boolean = matches(Prisoner.PATTERN.toRegex())

  private fun Page<Transfer>.asSearchResponse(): TransferSearchResponse {
    val prisonCodes: Set<String> = map { listOfNotNull(it.prisonCode, it.destinationCode) }.flatten().toSet()
    val prisons = prisonRegister.prisonProvider(prisonCodes)
    return map { item -> item.asModel(prisons::get) }.asResponse()
  }

  private fun Page<uk.gov.justice.digital.hmpps.transferschedulerapi.model.Transfer>.asResponse() = TransferSearchResponse(content, PageMetadata(totalElements))
}
