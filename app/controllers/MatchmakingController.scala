package controllers

import repositories.MatchRepository
import services.MatchmakingService
import play.api.libs.json._
import play.api.mvc._
import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class MatchmakingController @Inject()(
                                       cc: ControllerComponents,
                                       matchmakingService: MatchmakingService,
                                       matchRepository: MatchRepository
                                     )(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def index = Action {
    Ok(Json.obj(
      "message" -> "Doctor-Patient Matchmaking Service",
      "version" -> "1.0",
      "endpoints" -> Json.obj(
        "doctors" -> "/api/doctors",
        "patients" -> "/api/patients",
        "matches" -> "/api/matches"
      )
    ))
  }

  def health = Action {
    Ok(Json.obj("status" -> "healthy", "timestamp" -> System.currentTimeMillis()))
  }

  def findMatches = Action.async(parse.json) { request =>
    (request.body \ "patientId").asOpt[Long] match {
      case Some(patientId) =>
        matchmakingService.findMatches(patientId).map { matches =>
          Ok(Json.toJson(matches))
        }
      case None =>
        Future.successful(BadRequest(Json.obj("error" -> "Patient ID is required")))
    }
  }

  def createMatch = Action.async(parse.json) { request =>
    val patientIdOpt = (request.body \ "patientId").asOpt[Long]
    val doctorIdOpt = (request.body \ "doctorId").asOpt[Long]

    (patientIdOpt, doctorIdOpt) match {
      case (Some(patientId), Some(doctorId)) =>
        matchmakingService.createMatch(patientId, doctorId).flatMap {
          case Some(matchData) =>
            matchRepository.create(matchData).map { createdMatch =>
              Created(Json.toJson(createdMatch))
            }
          case None =>
            Future.successful(BadRequest(Json.obj("error" -> "Invalid patient or doctor ID")))
        }
      case _ =>
        Future.successful(BadRequest(Json.obj("error" -> "Patient ID and Doctor ID are required")))
    }
  }

  def getPatientMatches(patientId: Long) = Action.async {
    matchRepository.findByPatientId(patientId).map { matches =>
      Ok(Json.toJson(matches))
    }
  }

  def getDoctorMatches(doctorId: Long) = Action.async {
    matchRepository.findByDoctorId(doctorId).map { matches =>
      Ok(Json.toJson(matches))
    }
  }
}