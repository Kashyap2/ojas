package models

import play.api.libs.json._
import java.time.LocalDateTime

case class Doctor(
                   id: Option[Long] = None,
                   name: String,
                   email: String,
                   specialization: String,
                   yearsOfExperience: Int,
                   location: String,
                   availableSlots: List[String],
                   consultationFee: Double,
                   rating: Double = 0.0,
                   isAvailable: Boolean = true,
                   createdAt: Option[LocalDateTime] = None,
                   updatedAt: Option[LocalDateTime] = None
                 )

object Doctor {
  implicit val doctorFormat: Format[Doctor] = Json.format[Doctor]
}