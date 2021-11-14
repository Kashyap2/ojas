package repositories

import models.{Match, MatchWithDetails}
import javax.inject.{Inject, Singleton}
import scala.concurrent.{Future, ExecutionContext}
import scala.collection.mutable

@Singleton
class MatchRepository @Inject()(
                                 doctorRepository: DoctorRepository,
                                 patientRepository: PatientRepository
                               )(implicit ec: ExecutionContext) {

  private val matches = mutable.Map[Long, Match]()
  private var nextId = 1L

  def create(matchData: Match): Future[Match] = {
    val id = nextId
    nextId += 1
    val newMatch = matchData.copy(id = Some(id))
    matches(id) = newMatch
    Future.successful(newMatch)
  }

  def findByPatientId(patientId: Long): Future[List[MatchWithDetails]] = {
    val patientMatches = matches.values.filter(_.patientId == patientId).toList

    Future.traverse(patientMatches) { matchData =>
      for {
        doctor <- doctorRepository.findById(matchData.doctorId)
        patient <- patientRepository.findById(matchData.patientId)
      } yield MatchWithDetails(matchData, doctor.get, patient.get)
    }
  }

  def findByDoctorId(doctorId: Long): Future[List[MatchWithDetails]] = {
    val doctorMatches = matches.values.filter(_.doctorId == doctorId).toList

    Future.traverse(doctorMatches) { matchData =>
      for {
        doctor <- doctorRepository.findById(matchData.doctorId)
        patient <- patientRepository.findById(matchData.patientId)
      } yield MatchWithDetails(matchData, doctor.get, patient.get)
    }
  }

  def updateStatus(matchId: Long, status: String): Future[Option[Match]] = {
    matches.get(matchId) match {
      case Some(matchData) =>
        val updatedMatch = matchData.copy(status = status)
        matches(matchId) = updatedMatch
        Future.successful(Some(updatedMatch))
      case None => Future.successful(None)
    }
  }
}

