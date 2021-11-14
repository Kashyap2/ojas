package services

import models.{Doctor, Patient, Match}
import repositories.{DoctorRepository, PatientRepository, MatchRepository}
import javax.inject.{Inject, Singleton}
import scala.concurrent.{Future, ExecutionContext}

@Singleton
class MatchmakingService @Inject()(
                                    doctorRepository: DoctorRepository,
                                    patientRepository: PatientRepository,
                                    matchRepository: MatchRepository
                                  )(implicit ec: ExecutionContext) {

  def findMatches(patientId: Long): Future[List[Match]] = {
    for {
      patientOpt <- patientRepository.findById(patientId)
      doctors <- doctorRepository.findAll()
    } yield {
      patientOpt match {
        case Some(patient) =>
          val matchedDoctors = doctors
            .filter(_.isAvailable)
            .filter(_.specialization.toLowerCase.contains(patient.preferredSpecialization.toLowerCase))
            .filter(_.consultationFee <= patient.maxBudget)
            .map { doctor =>
              val score = calculateMatchScore(patient, doctor)
              Match(
                patientId = patientId,
                doctorId = doctor.id.get,
                matchScore = score,
                status = "PENDING"
              )
            }
            .sortBy(-_.matchScore)
            .take(5) // Return top 5 matches

          matchedDoctors
        case None => List.empty
      }
    }
  }

  private def calculateMatchScore(patient: Patient, doctor: Doctor): Double = {
    var score = 0.0

    // Specialization match (40% weight)
    if (doctor.specialization.toLowerCase.contains(patient.preferredSpecialization.toLowerCase)) {
      score += 40.0
    }

    // Location proximity (20% weight)
    if (doctor.location.toLowerCase.contains(patient.location.toLowerCase)) {
      score += 20.0
    }

    // Budget compatibility (15% weight)
    if (doctor.consultationFee <= patient.maxBudget) {
      val budgetRatio = doctor.consultationFee / patient.maxBudget
      score += 15.0 * (1.0 - budgetRatio)
    }

    // Doctor rating (10% weight)
    score += doctor.rating

    // Experience (10% weight)
    score += Math.min(doctor.yearsOfExperience / 20.0 * 10, 10.0)

    // Urgency factor (5% weight)
    patient.urgencyLevel match {
      case "CRITICAL" => score += 5.0
      case "HIGH" => score += 3.0
      case "MEDIUM" => score += 1.0
      case _ => score += 0.0
    }

    Math.min(score, 100.0) // Cap at 100
  }

  def createMatch(patientId: Long, doctorId: Long): Future[Option[Match]] = {
    for {
      patient <- patientRepository.findById(patientId)
      doctor <- doctorRepository.findById(doctorId)
    } yield {
      (patient, doctor) match {
        case (Some(p), Some(d)) =>
          val score = calculateMatchScore(p, d)
          val matchData = Match(
            patientId = patientId,
            doctorId = doctorId,
            matchScore = score,
            status = "PENDING"
          )
          Some(matchData)
        case _ => None
      }
    }
  }
}