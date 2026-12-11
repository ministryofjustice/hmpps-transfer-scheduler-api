package uk.gov.justice.digital.hmpps.transferschedulerapi.model.replication

import io.swagger.v3.oas.annotations.Parameter
import jakarta.validation.constraints.Pattern
import uk.gov.justice.digital.hmpps.transferschedulerapi.integration.prisonersearch.Prisoner
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.Prison
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.StartAndEnd
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.ValidDateRange
import uk.gov.justice.digital.hmpps.transferschedulerapi.model.ValidStartAndEnd
import java.time.LocalDate

@ValidStartAndEnd
@ValidDateRange(92)
data class IdSearchRequest(
  @Parameter(description = "Start date (inclusive) of the window to retrieve ids for.", required = true)
  override val start: LocalDate,
  @Parameter(description = "End date (inclusive) of the window to retrieve ids for.", required = true)
  override val end: LocalDate,
  @Parameter(description = "Optional filter to restrict response to a given prison", example = "MDI")
  @Pattern(regexp = Prison.PATTERN, message = "Prison code should match `${Prison.PATTERN}`.")
  val prisonCode: String?,
  @Parameter(description = "Optional filter to restrict response to a given person in prison", example = "A1234BC")
  @Pattern(regexp = Prisoner.PATTERN, message = "Person identifier should match `${Prisoner.PATTERN}`.")
  val personIdentifier: String?,
) : StartAndEnd<LocalDate>
