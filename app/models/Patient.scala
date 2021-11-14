package models

import play.api.libs.json._
import java.time.LocalDateTime

case class Patient(
                    id: Option[Long] = None,
                    name: String,
                    email: String,
                    age: Int,
                    gender: String,
                    location: String,
                    medicalCondition: String,
                    urgencyLevel: String, // LOW, MEDIUM, HIGH, CRITICAL
                    preferredSpecialization: String,
                    maxBudget: Double,
                    preferredTimeSlots: List[String],
                    createdAt: Option[LocalDateTime] = None,
                    updatedAt: Option[LocalDateTime] = None
                  )

object Patient {
  implicit val patientFormat: Format[Patient] = Json.format[Patient]
}