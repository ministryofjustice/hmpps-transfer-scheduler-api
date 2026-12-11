package uk.gov.justice.digital.hmpps.transferschedulerapi.model.replication

import java.util.UUID

class IdSearchResponse(val content: List<IdResponse>)

data class IdResponse(val id: UUID)
