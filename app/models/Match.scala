package models

import play.api.libs.json._
import java.time.LocalDateTime

case class Match(
                  id: Option[Long] = None,
                  patientId: Long,
                  doctorId: Long,
                  matchScore: Double,
                  status: String, // PENDING, ACCEPTED, REJECTED, COMPLETED
                  scheduledTime: Option[String] = None,
                  createdAt: Option[LocalDateTime] = None,
                  updatedAt: Option[LocalDateTime] = None
                )

object Match {
  implicit val matchFormat: Format[Match] = Json.format[Match]
}

case class MatchWithDetails(
                             matchInfo: Match,
                             doctor: Doctor,
                             patient: Patient
                           )

object MatchWithDetails {
  implicit val matchWithDetailsFormat: Format[MatchWithDetails] = Json.format[MatchWithDetails]
}
